#include <Arduino.h>
#include <ESP8266WiFi.h>
#include <ESP8266HTTPClient.h>

#include <DHT.h>
// #include <TaskScheduler.h>

#include "config.h"
#define __DEBUG__

#define HOST_HOMEIOT_TEMPERATURE "http://homeiot/captor/102"
#define HOST_HOMEIOT_HUMIDITY "http://homeiot/captor/103"
#define DHT_PIN D2

DHT dht(DHT_PIN, DHT22);
HTTPClient http;
WiFiClient client;



void initWifi() {
	WiFi.disconnect(true);
	// il faut faire le setHostName avant le mode sinon ce n'est pas pris en compte. 
	WiFi.setHostname(HOST_NAME);
	// mode client
	WiFi.mode(WIFI_STA);
	WiFi.setAutoConnect(true);
	WiFi.setAutoReconnect(true);
	WiFi.begin(SSID_NAME, SSID_PASS);

	while (!WiFi.isConnected()) {
	#ifdef __DEBUG__
		Serial.print(".");
	#endif
		digitalWrite(LED_BUILTIN, LOW);
		delay(50);
		digitalWrite(LED_BUILTIN, HIGH);
		delay(50);
	}
#ifdef __DEBUG__
	Serial.println();
	Serial.print("Connected. Ip: ");
	Serial.println(WiFi.localIP().toString());

	Serial.print("Connected. Mac: ");
	Serial.println(WiFi.macAddress());
#endif
}

void sendToSerial(float temp, float humidity) {
#ifdef __DEBUG__
	Serial.print("Temp:");
	Serial.print(temp);
	Serial.print(":Humidity:");
	Serial.println(humidity);
#endif
}


void readTemperature() {
	float temp = dht.readTemperature();
	float humidity = dht.readHumidity();
	sendToSerial(temp,humidity);
	if (http.begin(client, HOST_HOMEIOT_TEMPERATURE)) {
		int status = http.PUT(String(temp));
		if (status != 202) {
		#ifdef __DEBUG__
			Serial.print("Error on PUT ");
			Serial.println(HOST_HOMEIOT_TEMPERATURE);
			Serial.println(String(status) + " :: " + http.errorToString(status));
		#endif
		} 
		http.end();
	} else {
		Serial.println("Error on Http.Begin");
	}
	if (http.begin(client, HOST_HOMEIOT_HUMIDITY)) {
		int status = http.PUT(String(humidity));
		if (status != 202) {
		#ifdef __DEBUG__
			Serial.print("Error on PUT ");
			Serial.println(HOST_HOMEIOT_HUMIDITY);
			Serial.println(String(status) + " :: " + http.errorToString(status));
		#endif
		}
		http.end();
	} else {
	#ifdef __DEBUG__
		Serial.println("Error on Http.Begin");
	#endif
	}


}

void setup() {
	Serial.begin(115200);
	dht.begin();
	initWifi();
}


void loop() {
	readTemperature();
	ESP.deepSleep(600e6);
}


