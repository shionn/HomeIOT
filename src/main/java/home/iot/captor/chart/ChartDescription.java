package home.iot.captor.chart;

import java.util.Arrays;
import java.util.List;

import lombok.Getter;

@Getter
public enum ChartDescription {
	BureauDay("Bureau", 100, Arrays
			.asList(ChartLineDescription
							.builder()
							.title("Aujourd'hui")
							.source(dao -> dao.readCurrentDay(100))
							.color("#000000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Hier")
							.source(dao -> dao.readYesterday(100))
							.color("#AAAAAA")
							.build()),
			ChartAxeX.Hours),
	BureauMonth("Bureau (30J)", 100, Arrays
			.asList(ChartLineDescription
							.builder()
							.title("Max")
							.source(dao -> dao.readLastMonth(100, "max"))
							.color("#FF0000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Min")
							.source(dao -> dao.readLastMonth(100, "min"))
							.color("#0000FF")
							.build(),
					ChartLineDescription
							.builder()
							.title("Max")
							.source(dao -> dao.readLastYearMonth(100, "max"))
							.color("#AA0000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Min")
							.source(dao -> dao.readLastYearMonth(100, "min"))
							.color("#0000AA")
							.build()),
			ChartAxeX.Month),
	O11DW("O11DW", 111, Arrays
			.asList(ChartLineDescription
							.builder()
							.title("CPU")
							.source(dao -> dao.readCurrentDay(111))
							.color("#0000AA")
							.build(),
					ChartLineDescription
							.builder()
							.title("Water")
							.source(dao -> dao.readCurrentDay(115))
							.color("#00AAAA")
							.build(),
					ChartLineDescription
							.builder()
							.title("Case")
							.source(dao -> dao.readCurrentDay(116))
							.color("#AAAA00")
							.build(),
					ChartLineDescription
							.builder()
							.title("GPU Edge")
							.source(dao -> dao.readCurrentDay(110))
							.color("#AA00AA")
							.build(),
					ChartLineDescription
							.builder()
							.title("GPU Junction")
							.source(dao -> dao.readCurrentDay(114))
							.color("#AA0000")
							.build(),
					ChartLineDescription
							.builder()
							.title("SN850X 2To")
							.source(dao -> dao.readCurrentDay(112))
							.color("#00AA00")
							.build()),
			ChartAxeX.Hours),
	ChambreMorgan("Chambre Morgan", 101, Arrays
			.asList(ChartLineDescription
							.builder()
							.title("Aujourd'hui")
							.source(dao -> dao.readCurrentDay(101))
							.color("#000000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Hier")
							.source(dao -> dao.readYesterday(101))
							.color("#AAAAAA")
							.build()),
			ChartAxeX.Hours),
	ChambreMorganMonth("Chambre Morgan (30J)", 101, Arrays
			.asList(
					ChartLineDescription
							.builder()
							.title("Temperature")
							.source(dao -> dao.readCurrentDay(102))
							.color("#FF0000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Min")
							.source(dao -> dao.readLastMonth(101, "min"))
							.color("#0000FF")
							.build(),
					ChartLineDescription
							.builder()
							.title("Max")
							.source(dao -> dao.readLastYearMonth(101, "max"))
							.color("#AA0000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Min")
							.source(dao -> dao.readLastYearMonth(101, "min"))
							.color("#0000AA")
							.build()),
			ChartAxeX.Month),

	Serre_Temp("Température Serre", 102, Arrays
			.asList(
					ChartLineDescription
							.builder()
							.title("Temperature")
							.source(dao -> dao.readCurrentDay(102))
							.color("#FF0000")
							.build(),
					ChartLineDescription
							.builder()
							.title("Temp. Hier")
							.source(dao -> dao.readYesterday(102))
							.color("#AA0000")
							.build()),
			ChartAxeX.Hours),

	Serre_Humidity("Humidité Serre", 103, Arrays
			.asList(
					ChartLineDescription
							.builder()
							.title("Humidité")
							.source(dao -> dao.readCurrentDay(103))
							.color("#0000FF")
							.build(),
					ChartLineDescription
							.builder()
							.title("Hum. Hier")
							.source(dao -> dao.readYesterday(103))
							.color("#0000AA")
							.build()),
			ChartAxeX.Hours),

	;

	private String name;
	private int id;
	private List<ChartLineDescription> lines;
	private ChartAxeX axeX;

	private ChartDescription(String name, int id, List<ChartLineDescription> lines, ChartAxeX axeX) {
		this.name = name;
		this.id = id;
		this.lines = lines;
		this.axeX = axeX;
	}

}
