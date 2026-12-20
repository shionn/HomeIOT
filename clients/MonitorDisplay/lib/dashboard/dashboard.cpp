#include "dashboard.h"

Dashboard::Dashboard(Display* display, HomeIot* iot) {
	this->display = display;
	this->iot = iot;
}

void Dashboard::draw() {
	// this->display->drawCenterText(160, 30, "Temperature O11dw", RGB565_BLACK);
	// this->drawTempBar(50, "Cpu", this->cpu, 0, 90);
	// this->drawTempBar(72, "Gpu", this->gpu, 0, 90);
	// this->drawTempBar(94, "Nvme", this->nvme, 0, 90);
	this->display->drawCenterText(240, 30, "Temperature", RGB565_BLACK);
	this->drawTempBar(50, "Exterieur", this->exterior, 0, 50);
	this->drawTempBar(72, "Serre", this->garden, this->gardenMin, this->gardenMax, 0, 50);
	this->drawTempBar(94, "Bureau", this->office, 0, 50);
	this->drawTempBar(116, "Morgan", this->bedroom, 0, 50);
	this->display->drawCenterText(240, 150, "Electricite", RGB565_BLACK);
	this->drawElecBar(170, "Consso.", this->elec_consso, 0, 6);
	this->drawElecBar(192, "Prod.", this->elec_prod, 0, 6);
}

void Dashboard::drawTempBar(uint16_t y, String text, float_t value, uint16_t min, uint16_t max) {
	uint16_t color = RGB565_ORANGE;
	if (value - min <= (max - min) / 2) {
		color = RGB565_DARKGREEN;
	}
	if (value - min >= 3 * (max - min) / 4) {
		color = RGB565_RED;
	}
	this->display->fillRoundRect(10, y, 460, 20, 3, RGB565_LIGHTGREY);
	this->display->fillRoundRect(10, y, map(value, min, max, 0, 460), 20, 3, color);
	this->display->drawText(13, y + 3, text, RGB565_BLACK);
	this->display->drawRightText(467, y + 3, String(value, 1) + "c", RGB565_BLACK);
	this->display->drawRoundRect(10, y, 460, 20, 3, RGB565_BLACK);
}

void Dashboard::drawTempBar(uint16_t y, String text, float_t value, float_t value_min, float_t value_max, uint16_t min, uint16_t max) {
	uint16_t color = RGB565_ORANGE;
	if (value - min <= (max - min) / 2) {
		color = RGB565_DARKGREEN;
	}
	if (value - min >= 3 * (max - min) / 4) {
		color = RGB565_RED;
	}
	this->display->fillRoundRect(10, y, 460, 20, 3, RGB565_LIGHTGREY);
	this->display->fillRoundRect(10, y, map(value, min, max, 0, 460), 20, 3, color);
	this->display->drawText(13, y + 3, text, RGB565_BLACK);
	this->display->drawRightText(467, y + 3, String(value_min, 1) + "|" + String(value, 1) + "|" + String(value_max, 1) + "c", RGB565_BLACK);
	this->display->drawRoundRect(10, y, 460, 20, 3, RGB565_BLACK);
}


void Dashboard::drawElecBar(uint16_t y, String text, float_t value, float_t min, float_t max) {
	uint16_t color = RGB565_ORANGE;
	if (value - min <= (max - min) / 2) {
		color = RGB565_DARKGREEN;
	}
	if (value - min >= 3 * (max - min) / 4) {
		color = RGB565_RED;
	}
	this->display->fillRoundRect(10, y, 460, 20, 3, RGB565_LIGHTGREY);
	this->display->fillRoundRect(10, y, map(value * 1000, min * 1000, max * 1000, 0, 300), 20, 3, color);
	this->display->drawText(13, y + 3, text, RGB565_BLACK);
	this->display->drawRightText(467, y + 3, String(value, 3) + "kw", RGB565_BLACK);
	this->display->drawRoundRect(10, y, 460, 20, 3, RGB565_BLACK);
}


bool Dashboard::update() {
	if (!office || millis() > lastUpdated + 60 * 1000) {
		lastUpdated = millis();
		this->office = iot->getCaptorF(100);
		this->bedroom = iot->getCaptorF(101);
		this->garden = iot->getCaptorF(102);
		this->gardenMax = iot->getCaptorDayMaxF(102);
		this->gardenMin = iot->getCaptorDayMinF(102);
		this->elec_consso = iot->getHaF("sensor.envoy_122333059807_consommation_electrique_actuelle");
		this->elec_prod = iot->getHaF("sensor.envoy_122333059807_production_d_electricite_actuelle");
		this->exterior = iot->getHaF("weather.forecast_maison", "temperature");
		return true;
	}
	return false;
};

boolean Dashboard::pressed(uint16_t touchX, uint16_t touchY) { return false; }
boolean Dashboard::released(uint16_t touchX, uint16_t touchY) { return false; }
