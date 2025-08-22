package logisticspipes.inventory

interface SlotAccess {

  fun compactFirst(size: Int) {
    for (firstSlot in 0 until size) {
      for (secondSlot in firstSlot + 1 until size) {
        if (!isSlotEmpty(secondSlot) && (isSlotEmpty(firstSlot) || canMerge(firstSlot, secondSlot))) {
          mergeSlots(firstSlot, secondSlot)
        }
      }
    }
  }

  fun mergeSlots(intoSlot: Int, fromSlot: Int)

  fun canMerge(intoSlot: Int, fromSlot: Int): Boolean

  fun isSlotEmpty(idx: Int): Boolean
}
