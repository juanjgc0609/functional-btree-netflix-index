package keygen

import java.text.Normalizer


object KeyGenerator:

  val MULT = 2654435769L
  val MOD  = 1000000007L

  val BASE = 31L
  val MODP = 1000000007L

  def extractShowNum(showId: String): Int =
    showId.drop(1).toInt
  
  def knuthHash(showId: String): Long =
    val x = extractShowNum(showId).toLong
    ((x * MULT) % MOD + MOD) % MOD


  def normalize(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD)
      .replaceAll("\\p{M}", "")
      .toLowerCase.trim
  
  def polyHash(title: String): Long =
    normalize(title).foldLeft(0L) { (h, c) =>
      ((h * BASE) + c.toInt) % MODP
    }


  def combinedKey(title: String, showId: String, maxShowNum: Int): BigInt =
    val h = BigInt(polyHash(title))
    val s = BigInt(showId.drop(1).toInt)
    h * (BigInt(maxShowNum) + 1) + s


  def validateUniqueness(keys: Seq[Long]): Boolean =
    keys.distinct.length == keys.length


  def findCollisions(keys: Seq[Long]): Map[Long, Int] =
    keys.groupBy(identity).view.mapValues(_.length).filter(_._2 > 1).toMap


  def keyStatistics(keys: Seq[Long]): (Int, Int, Double) =
    val total = keys.length
    val unique = keys.distinct.length
    val collisionRate = if (total > 0) (total - unique).toDouble / total else 0.0
    (total, unique, collisionRate)
