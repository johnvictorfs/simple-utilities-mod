package net.johnvictorfs.simple_utilities.hud;

import net.johnvictorfs.simple_utilities.helpers.Colors;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudValuesTest {
    @Test void clockHandlesNoonMidnightAndDayRollover() {
        assertEquals("6:00 AM", HudValues.parseTime(0));
        assertEquals("12:00 PM", HudValues.parseTime(6000));
        assertEquals("12:00 AM", HudValues.parseTime(18000));
        assertEquals("5:59 AM", HudValues.parseTime(23999));
        assertEquals("6:00 AM", HudValues.parseTime(24000));
        assertEquals("5:59 AM", HudValues.parseTime(-1));
    }
    @Test void coordinatesUseBlockFloorsOnBothSidesOfZero() {
        assertEquals("-1, 64, -9", HudValues.coordinates(-0.1, 64.9, -8.1));
        assertEquals("X: -1, Z: 1", HudValues.convertedCoordinates(-0.1, 8, 1.0 / 8));
        assertEquals("X: -8, Z: 16", HudValues.convertedCoordinates(-1, 2, 8));
    }
    @Test void cardinalOffsetsMatchAxes() {
        assertEquals("+X", HudValues.directionOffset(1, 0));
        assertEquals("-X", HudValues.directionOffset(-1, 0));
        assertEquals("+Z", HudValues.directionOffset(0, 1));
        assertEquals("-Z", HudValues.directionOffset(0, -1));
    }
    @Test void speedUsesHorizontalDistanceAtTwentyTicksPerSecond() {
        assertEquals(0, HudValues.speed(0, 0));
        assertEquals(5, HudValues.speed(0.15, 0.2), 0.00001);
    }
    @Test void durabilityThresholdsAndRgbColorsRemainVisible() {
        assertEquals(0xFFFFFFFF, HudValues.opaque(0xFFFFFF));
        assertEquals(0xFFFFFFFF, HudValues.durabilityColor(100, 100, 0xFFFFFF));
        assertEquals(HudValues.opaque(Colors.lightGreen), HudValues.durabilityColor(99, 100, 0));
        assertEquals(HudValues.opaque(Colors.lightYellow), HudValues.durabilityColor(66, 100, 0));
        assertEquals(HudValues.opaque(Colors.lightOrange), HudValues.durabilityColor(40, 100, 0));
        assertEquals(HudValues.opaque(Colors.lightRed), HudValues.durabilityColor(25, 100, 0));
    }
}
