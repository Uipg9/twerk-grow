package dev.brian.twerkgrow;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Detects the moment a player starts sneaking (rising edge), per player, with a cooldown. */
public final class SneakTracker {
	/** Minimum ticks between two growth passes per player (10 ticks = at most 2 passes per second). */
	public static final int COOLDOWN_TICKS = 10;

	private final Set<UUID> sneaking = new HashSet<>();
	private final Map<UUID, Long> lastTrigger = new HashMap<>();

	/**
	 * Returns true only on the tick the player begins sneaking, and only if their last trigger was
	 * at least {@link #COOLDOWN_TICKS} ago. Presses during the cooldown are dropped, not queued.
	 */
	public boolean update(UUID player, boolean isSneaking, long tick) {
		if (!isSneaking) {
			sneaking.remove(player);
			return false;
		}
		if (!sneaking.add(player)) return false;
		Long last = lastTrigger.get(player);
		if (last != null && tick - last < COOLDOWN_TICKS) return false;
		lastTrigger.put(player, tick);
		return true;
	}

	public void remove(UUID player) {
		sneaking.remove(player);
		lastTrigger.remove(player);
	}

	public int size() {
		return sneaking.size();
	}
}
