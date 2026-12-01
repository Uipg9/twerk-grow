package dev.brian.twerkgrow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SneakTrackerTest {
	private static final int CD = SneakTracker.COOLDOWN_TICKS;
	private final UUID player = UUID.randomUUID();

	@Test
	void firesOnRisingEdgeOnly() {
		var t = new SneakTracker();
		assertFalse(t.update(player, false, 0));
		assertTrue(t.update(player, true, 1));
		assertFalse(t.update(player, true, 2), "holding must not re-trigger");
		assertFalse(t.update(player, false, 3));
		assertTrue(t.update(player, true, 1 + CD), "each new press after the cooldown triggers");
	}

	@Test
	void holdingSneakTriggersOnce() {
		var t = new SneakTracker();
		int fired = 0;
		for (int tick = 0; tick < CD * 5; tick++) {
			if (t.update(player, true, tick)) fired++;
		}
		assertEquals(1, fired);
	}

	@Test
	void rapidTogglesWithinCooldownTriggerOnce() {
		var t = new SneakTracker();
		int fired = 0;
		for (int tick = 0; tick < CD; tick++) {
			if (t.update(player, tick % 2 == 0, tick)) fired++;
		}
		assertEquals(1, fired, "toggling every other tick must not bypass the cooldown");
	}

	@Test
	void toggleAfterCooldownTriggersAgain() {
		var t = new SneakTracker();
		assertTrue(t.update(player, true, 100));
		assertFalse(t.update(player, false, 101));
		assertFalse(t.update(player, true, 100 + CD - 1), "still cooling down");
		assertFalse(t.update(player, false, 100 + CD));
		assertTrue(t.update(player, true, 100 + CD + 1));
	}

	@Test
	void cooldownIsAtLeastHalfASecond() {
		assertTrue(CD >= 10, "a full growth pass is expensive; keep it at most 2 per second");
	}

	@Test
	void sneakingAtFirstSightCountsAsPress() {
		assertTrue(new SneakTracker().update(player, true, 0));
	}

	@Test
	void removeForgetsPlayer() {
		var t = new SneakTracker();
		t.update(player, true, 0);
		t.remove(player);
		assertTrue(t.update(player, true, 1));
		assertTrue(t.size() == 1);
		t.remove(player);
		assertTrue(t.size() == 0);
	}

	@Test
	void playersAreIndependent() {
		var t = new SneakTracker();
		var other = UUID.randomUUID();
		t.update(player, true, 0);
		assertTrue(t.update(other, true, 0));
	}
}
