package home.iot;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import home.iot.captor.Captor;
import home.iot.captor.Captor.CaptorBuilder;
import home.iot.captor.Captor.Mode;
import home.iot.deprecated.Consts;
import home.iot.reader.ArduinoReader;
import home.iot.reader.LmSensorReader;

public class RawCaptor {

	private LmSensorReader lmSensorReader = new LmSensorReader();
	private ArduinoReader arduinoReader = new ArduinoReader();
	private List<Captor> captors = new ArrayList<Captor>();

	public RawCaptor(Properties properties) {
		String computer = properties.getProperty("computer");
		for (String id : properties.getProperty("computer." + computer).split(",")) {
			Mode mode = Mode
					.valueOf(
							properties.getProperty("computer." + computer + "." + id + ".mode", Mode.LmSensors.name()));
			CaptorBuilder captor = Captor
					.builder()
					.id(Integer.parseInt(properties.getProperty("computer." + computer + "." + id + ".id")))
					.name(id)
					.mode(mode)
					.sensor(Pattern.compile(properties.getProperty("computer." + computer + "." + id + ".sensor")));
			if (mode == Mode.LmSensors) {
				captor.command(properties.getProperty("computer." + computer + "." + id + ".command"));
			} else {
				captor.port(properties.getProperty("computer." + computer + "." + id + ".port"));
			}
			captors.add(captor.build());
		}
		arduinoReader.initialise(captors);
	}

	public void submit(ScheduledExecutorService service) {
		service.scheduleAtFixedRate(new Runnable() {
			@Override
			public void run() {
				readAndSend();
			}
		}, 1, 1, TimeUnit.MINUTES);
	}

	private void readAndSend() {
		for (Captor captor : captors) {
			readAndSend(captor);
		}
	}

	private void readAndSend(Captor captor) {
		String value = switch (captor.getMode()) {
		case Arduino->arduinoReader.read(captor);
		case LmSensors->lmSensorReader.read(captor);
		default -> throw new IllegalArgumentException("Unknown Mode "+captor.getMode());
		};
		if (value != null) {
			try {
				send(captor, value);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	private void send(Captor captor, String value) throws MalformedURLException, IOException {
		HttpURLConnection connection = (HttpURLConnection) new URL(Consts.HOST + captor.getId()).openConnection();
		connection.setDoOutput(true);
		connection.setRequestMethod("PUT");
		try (OutputStream os = connection.getOutputStream(); OutputStreamWriter osw = new OutputStreamWriter(os)) {
			osw.write(value);
		}
		int code = connection.getResponseCode();
		System.out.println("send " + captor.getName() + " (" + captor.getId() + ") " + value + " response " + code);
	}

}
