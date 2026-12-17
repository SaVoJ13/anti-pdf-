package com.savoj.volumpdf.ui.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateLogicTest {
    private val day = UpdateLogic.CHECK_INTERVAL_MS

    @Test fun firstLaunchChecks() = assertTrue(UpdateLogic.shouldCheck(1_000L, 0L))
    @Test fun within24hSkips() = assertFalse(UpdateLogic.shouldCheck(1_000L + day - 1, 1_000L))
    @Test fun after24hChecks() = assertTrue(UpdateLogic.shouldCheck(1_000L + day, 1_000L))
    @Test fun clockWentBackChecks() = assertTrue(UpdateLogic.shouldCheck(500L, 1_000L))

    @Test fun offersWhenAvailable() = assertTrue(UpdateLogic.shouldOffer(true, true, 7, 0))
    @Test fun noOfferWhenNoUpdate() = assertFalse(UpdateLogic.shouldOffer(false, true, 7, 0))
    @Test fun noOfferWhenFlexibleNotAllowed() = assertFalse(UpdateLogic.shouldOffer(true, false, 7, 0))
    @Test fun noOfferForDeclinedVersion() = assertFalse(UpdateLogic.shouldOffer(true, true, 7, 7))
    @Test fun offersNewerThanDeclined() = assertTrue(UpdateLogic.shouldOffer(true, true, 8, 7))
}
