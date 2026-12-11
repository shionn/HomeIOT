package home.iot.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;

import com.fazecast.jSerialComm.SerialPort;

import home.iot.captor.Captor;
import home.iot.captor.Captor.Mode;

public class ArduinoReader implements Runnable {

	private List<Captor> captors;
	private Map<Integer, String> values = new HashMap<>();

	public void initialise(List<Captor> captors) {
		this.captors = captors.stream().filter(c -> c.getMode() == Mode.Arduino).toList();
		if (!this.captors.isEmpty()) {
			new Thread(this).start();
		}
	}

	@Override
	public void run() {
		while (true) {
			SerialPort port = nextOpenPort(captors.get(0).getPort());
			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(port.getInputStream(), StandardCharsets.UTF_8))) {
				String line;
				while ((line = reader.readLine()) != null) {
					for (Captor captor : captors) {
						Matcher m = captor.getSensor().matcher(line);
						if (m.find()) {
							values.put(captor.getId(), m.group(1));
						}
					}
				}
			} catch (IOException e) {
				e.printStackTrace();
				port.closePort();
			}
			try {
				TimeUnit.SECONDS.sleep(1);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

	private SerialPort nextOpenPort(String port) {
		SerialPort p = SerialPort.getCommPort(port);
		p.setBaudRate(115200);
		p.setFlowControl(SerialPort.FLOW_CONTROL_DISABLED);
		p.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 3600, 0);
		p.openPort();
		return p;
	}

	public String read(Captor captor) {
		return values.get(captor.getId());
	}

}
