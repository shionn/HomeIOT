package home.iot.deprecated;

import java.util.regex.Pattern;

import home.iot.captor.Captor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LmSensor {
	CPU(111, "k10temp-pci-00c3", Pattern.compile("Tctl:[^+]*\\+(\\d+\\.\\d+)°C")),
	GPU_EDGE(110, "amdgpu-pci-2d00", Pattern.compile("edge:[^+]*\\+(\\d+\\.\\d+)°C")),
	GPU_JUNCTION(114, "amdgpu-pci-2d00", Pattern.compile("junction:[^+]*\\+(\\d+\\.\\d+)°C")),
	NVME(112, "nvme-pci-0100", Pattern.compile("Composite:[^+]*\\+(\\d+\\.\\d+)°C"));

	private final int captor;
	private final String element;
	private final Pattern pattern;

	public Captor toCaptor() {
		return Captor.builder().command("sensors " + element).id(captor).sensor(pattern).build();
	}

}
