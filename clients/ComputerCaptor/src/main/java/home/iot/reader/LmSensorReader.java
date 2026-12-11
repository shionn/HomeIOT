package home.iot.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.regex.Matcher;

import home.iot.captor.Captor;
import home.iot.deprecated.LmSensor;

public class LmSensorReader {

	public String read(LmSensor sensor) {
		return read(sensor.toCaptor());
	}

	public String read(Captor captor) {
		try {
			Process process = new ProcessBuilder(captor.getCommand().split(" ")).start();
			try (InputStream is = process.getInputStream();
					BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
				String line = reader.readLine();
				while (line != null) {
					Matcher m = captor.getSensor().matcher(line);
					if (m.find()) {
						return m.group(1);
					}
					line = reader.readLine();
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

}
