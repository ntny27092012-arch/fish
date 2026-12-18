package com.dragonfish.autopro

import org.junit.Assert.assertEquals
import org.junit.Test

class FishingControllerTest {
    private val controller = FishingController()
    @Test fun greenMeansHold() = assertEquals(TouchAction.HOLD, controller.decide(FishingInput(GaugeColor.GREEN, .2f)).action)
    @Test fun yellowMeansPulse() = assertEquals(TouchAction.PULSE, controller.decide(FishingInput(GaugeColor.YELLOW, .2f)).action)
    @Test fun redMeansRelease() = assertEquals(TouchAction.RELEASE, controller.decide(FishingInput(GaugeColor.RED, .2f)).action)
    @Test fun highTensionOverridesGreen() = assertEquals(TouchAction.RELEASE, controller.decide(FishingInput(GaugeColor.GREEN, .95f)).action)
    @Test fun unknownFailsSafe() = assertEquals(TouchAction.NONE, controller.decide(FishingInput(GaugeColor.UNKNOWN, .2f)).action)
}
