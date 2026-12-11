package home.iot.captor;

import java.util.regex.Pattern;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Captor {
	private int id;
	private String name;
	private Mode mode;
	private String command;
	private Pattern sensor;
	private String port;

	public static enum Mode {
		LmSensors,
		Arduino
	}
}
