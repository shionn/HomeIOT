package home.iot;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import home.iot.deprecated.Consts;
import home.iot.deprecated.LmSensor;
import home.iot.reader.LmSensorReader;

public class AverageCaptor {
	private BigDecimal cpuTemp = BigDecimal.ZERO;
	private BigDecimal gpuJunctionTemp = BigDecimal.ZERO;
	private BigDecimal gpuEdgeTemp = BigDecimal.ZERO;
	private BigDecimal nvmeTemp = BigDecimal.ZERO;

	private int countTemp = 0;

	private LmSensorReader reader = new LmSensorReader();

	public void submit(ScheduledExecutorService service) {
		service.scheduleAtFixedRate(new Runnable() {
			@Override
			public void run() {
				read();
			}
		}, 1, 1, TimeUnit.MINUTES);
		service.scheduleAtFixedRate(new Runnable() {
			@Override
			public void run() {
				send();
			}
		}, 10, 10, TimeUnit.MINUTES);

	}

	private void read() {

		String value = reader.read(LmSensor.CPU);
		if (value != null) {
			cpuTemp = cpuTemp.add(new BigDecimal(value));
		}
		value = reader.read(LmSensor.GPU_JUNCTION);
		if (value != null) {
			gpuJunctionTemp = gpuJunctionTemp.add(new BigDecimal(value));
		}
		value = reader.read(LmSensor.GPU_EDGE);
		if (value != null) {
			gpuEdgeTemp = gpuEdgeTemp.add(new BigDecimal(value));
		}
		value = reader.read(LmSensor.NVME);
		if (value != null) {
			nvmeTemp = nvmeTemp.add(new BigDecimal(value));
		}
		System.out.println(
				countTemp + " cpu " + cpuTemp + " gpu " + gpuEdgeTemp + "/" + gpuJunctionTemp + " nvme " + nvmeTemp);
		countTemp++;
	}

	private void send() {
		if (countTemp > 0) {
			try {
				String cpu = cpuTemp.divide(BigDecimal.valueOf(countTemp), 1, RoundingMode.UP).toString();
				String gpuEdge = gpuEdgeTemp.divide(BigDecimal.valueOf(countTemp), 1, RoundingMode.UP).toString();
				String gpuJunction = gpuJunctionTemp.divide(BigDecimal.valueOf(countTemp), 1, RoundingMode.UP).toString();
				String nvme0 = nvmeTemp.divide(BigDecimal.valueOf(countTemp), 1, RoundingMode.UP).toString();
				send(LmSensor.CPU.getCaptor(), cpu);
				send(LmSensor.GPU_EDGE.getCaptor(), gpuEdge);
				send(LmSensor.GPU_JUNCTION.getCaptor(), gpuJunction);
				send(LmSensor.NVME.getCaptor(), nvme0);
				cpuTemp = BigDecimal.ZERO;
				gpuEdgeTemp = BigDecimal.ZERO;
				gpuJunctionTemp = BigDecimal.ZERO;
				nvmeTemp = BigDecimal.ZERO;
				countTemp = 0;
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else {
			System.out.println("Aucune lecture");
		}
	}

	private void send(int captor, String value) throws MalformedURLException, IOException {
		HttpURLConnection connection = (HttpURLConnection) new URL(Consts.HOST + captor).openConnection();
		connection.setDoOutput(true);
		connection.setRequestMethod("PUT");
		try (OutputStream os = connection.getOutputStream(); OutputStreamWriter osw = new OutputStreamWriter(os)) {
			osw.write(value);
		}
		int code = connection.getResponseCode();
		System.out.println("send " + value + " for " + captor + " response " + code);
	}

}
