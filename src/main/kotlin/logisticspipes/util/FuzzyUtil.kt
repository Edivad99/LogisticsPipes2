package logisticspipes.util

import logisticspipes.property.IBitSet
import logisticspipes.utils.item.ItemIdentifier
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.common.Tags
import java.util.BitSet

enum class FuzzyFlag(val bit: Int, val tagName: String) {
    IGNORE_DAMAGE(1, "ignore_damage"),
    IGNORE_NBT(2, "ignore_nbt"),
    USE_ORE_DICT(0, "use_od"),
    USE_ORE_CATEGORY(3, "use_category")
}

typealias FuzzyFlagger = (flag: FuzzyFlag) -> Boolean


object FuzzyUtil {

  fun set(fuzzyBitSet: IBitSet, flag: FuzzyFlag, value: Boolean) = fuzzyBitSet.set(flag.bit, value)
  fun set(fuzzyBitSet: BitSet, flag: FuzzyFlag, value: Boolean) = fuzzyBitSet.set(flag.bit, value)
  fun get(fuzzyBitSet: IBitSet, flag: FuzzyFlag): Boolean = fuzzyBitSet[flag.bit]
  fun get(fuzzyBitSet: BitSet, flag: FuzzyFlag): Boolean = fuzzyBitSet[flag.bit]
  fun getter(fuzzyBitSet: IBitSet): FuzzyFlagger = { get(fuzzyBitSet, it) }
  fun getter(fuzzyBitSet: BitSet): FuzzyFlagger = { get(fuzzyBitSet, it) }

  /*fun fuzzyMatches(
    fuzzyFlagger: FuzzyFlagger,
    firstItem: ItemIdentifier,
    secondItem: ItemIdentifier,
  ): Boolean {
    val useOreCategory = fuzzyFlagger(FuzzyFlag.USE_ORE_CATEGORY)
    if (fuzzyFlagger(FuzzyFlag.USE_ORE_DICT) || useOreCategory) {
      firstItem.makeNormalStack(1).tags
      val firstDictIdent = firstItem.dictIdentifiers
      val secondDictIdent = secondItem.dictIdentifiers
      if (firstDictIdent != null && secondDictIdent != null) {
        if (firstDictIdent.canMatch(secondDictIdent, true, useOreCategory)) {
          return true
        }
      }
    }
    val firstStack: ItemStack = firstItem.makeNormalStack(1)
    val secondStack: ItemStack = secondItem.makeNormalStack(1)
    if (firstStack.item !== secondStack.item) {
      return false
    }
    if (firstStack.damageValue != secondStack.damageValue) {
      if (!fuzzyFlagger(FuzzyFlag.IGNORE_DAMAGE)) {
        return false
      }
    }
    if (fuzzyFlagger(FuzzyFlag.IGNORE_NBT)) {
      return true
    }
    return ItemStack.isSameItemSameComponents(firstStack, secondStack)
  }*/
}
