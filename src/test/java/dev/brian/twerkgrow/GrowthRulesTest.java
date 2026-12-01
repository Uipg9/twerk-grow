package dev.brian.twerkgrow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GrowthRulesTest {
	private static final String MC = "minecraft";

	@Test
	void excludesGrassAndGroundCover() {
		for (var id : new String[] {"grass_block", "short_grass", "tall_grass", "fern", "large_fern",
				"short_dry_grass", "tall_dry_grass", "bush",
				"moss_block", "moss_carpet", "pale_moss_block", "pale_moss_carpet", "pale_hanging_moss",
				"crimson_nylium", "warped_nylium", "rooted_dirt", "azalea", "flowering_azalea", "glow_lichen"}) {
			assertTrue(GrowthRules.isExcluded(MC, id), id);
		}
	}

	@Test
	void keepsCropsSaplingsAndSugarcane() {
		for (var id : new String[] {"wheat", "carrots", "potatoes", "beetroots", "oak_sapling",
				"melon_stem", "pumpkin_stem", "sweet_berry_bush", "cocoa", "sugar_cane", "bamboo_sapling",
				"mangrove_propagule"}) {
			assertFalse(GrowthRules.isExcluded(MC, id), id);
		}
	}

	@Test
	void exclusionsOnlyApplyToVanillaBlocks() {
		assertFalse(GrowthRules.isExcluded("somemod", "azalea"), "modded block sharing a vanilla path");
		assertFalse(GrowthRules.isExcluded("somemod", "grass_block"));
	}

	@Test
	void flowersAreSkippedButMangrovePropaguleIsNot() {
		// 26.3 puts minecraft:mangrove_propagule in #minecraft:flowers.
		assertTrue(GrowthRules.shouldSkip(MC, "poppy", true));
		assertTrue(GrowthRules.shouldSkip("somemod", "mangrove_propagule", true));
		assertFalse(GrowthRules.shouldSkip(MC, "mangrove_propagule", true));
		assertFalse(GrowthRules.shouldSkip(MC, "wheat", false));
		assertTrue(GrowthRules.shouldSkip(MC, "short_grass", false));
	}

	@Test
	void sugarCaneGrowsUnderHeightThree() {
		assertTrue(GrowthRules.canGrowSugarCane(1, true));
		assertTrue(GrowthRules.canGrowSugarCane(2, true));
		assertFalse(GrowthRules.canGrowSugarCane(3, true));
		assertFalse(GrowthRules.canGrowSugarCane(1, false), "needs air above");
	}

	@Test
	void defaultRadius() {
		assertEquals(5, GrowthRules.DEFAULT_RADIUS);
	}
}
