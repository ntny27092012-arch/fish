package com.dragonfish.autopro

enum class GaugeColor { GREEN, YELLOW, RED, UNKNOWN }
enum class TouchAction { HOLD, RELEASE, PULSE, NONE }
data class FishingInput(val gaugeColor: GaugeColor, val tension: Float, val releaseThreshold: Float = 0.88f)
data class FishingDecision(val action: TouchAction, val reason: String)

/** Reads the curved gauge above the round fish button, never the fishing line. */
class FishingController {
    fun decide(input: FishingInput): FishingDecision {
        val threshold = input.releaseThreshold.coerceIn(0.1f, 1f)
        val tension = input.tension.coerceIn(0f, 1f)
        if (tension >= threshold) return FishingDecision(TouchAction.RELEASE, "Tension safety threshold reached")
        return when (input.gaugeColor) {
            GaugeColor.GREEN -> FishingDecision(TouchAction.HOLD, "Green gauge: hold touch")
            GaugeColor.YELLOW -> FishingDecision(TouchAction.PULSE, "Yellow gauge: controlled short touch/release")
            GaugeColor.RED -> FishingDecision(TouchAction.RELEASE, "Red gauge: release touch")
            GaugeColor.UNKNOWN -> FishingDecision(TouchAction.NONE, "Unclear gauge: fail safe")
        }
    }
}
