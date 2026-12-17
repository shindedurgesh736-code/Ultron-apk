package com.example.data

data class SystemTelemetry(
  val coreFrequencyGhz: Double = 3.84,
  val coreTempCelsius: Double = 38.6,
  val powerOutputPercent: Int = 98,
  val neuralSyncStatus: String = "OPTIMAL",
  val protocolMode: String = "SENTIENT",
  val memoryAllocatedMb: Int = 412,
  val securityMatrix: String = "ARMED"
)
