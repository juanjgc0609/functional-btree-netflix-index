package btree

import scala.annotation.tailrec
import scala.math.Ordering

object BTreeUtils:

  def isSorted[K](keys: Vector[K])(implicit ord: Ordering[K]): Boolean =
    keys.length < 2 || keys.sliding(2).forall {
      case Vector(k1, k2) => ord.lt(k1, k2)
      case other => true
    }

  def binarySearchForKey[K](key: K, keys: Vector[K])(implicit ord: Ordering[K]): Int =
    @tailrec
    def search(start: Int, end: Int): Int =
      if start >= end then start
      else
        val mid = start + (end - start) / 2
        val cmp = ord.compare(key, keys(mid))
        if cmp < 0 then search(start, mid)
        else if cmp > 0 then search(mid + 1, end)
        else mid

    if keys.isEmpty then 0
    else search(0, keys.length)