package dataset

import btree._
import keygen.KeyGenerator
import scala.math.Ordering

object BTreeIndexer:

  case class IndexStats(
                         totalShows: Int,
                         uniqueKeys: Int,
                         collisions: Int,
                         treeSize: Int,
                         treeHeight: Int,
                         insertionTimeMs: Double
                       ):

    def collisionRate: Double =
      if totalShows > 0 then collisions.toDouble / totalShows * 100 else 0.0

  case class IndexResult[K](
                             tree: IBTree[K, NetflixShow],
                             stats: IndexStats,
                             keyMap: Map[K, NetflixShow]
                           )(implicit ord: Ordering[K])

  def buildNumericIndex(
                         shows: List[NetflixShow],
                         minDegree: Int = 2
                       ): IndexResult[Long] =
    val startTime = System.nanoTime()
    val entries = shows.map(s => (KeyGenerator.knuthHash(s.showId), s))
    val keyMap = entries.toMap
    implicit val longOrdering: Ordering[Long] = Ordering.Long
    val uniqueKeys = keyMap.keys.toList.sorted // Ordenar claves para inserción eficiente
    val emptyTree = new BTreeEmpty[Long, NetflixShow](minDegree)
    val finalTree = uniqueKeys.foldLeft(emptyTree.asInstanceOf[IBTree[Long, NetflixShow]]) {
      (tree, key) => tree.insert(key, keyMap(key))
    }
    val elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0
    val stats = IndexStats(
      totalShows = shows.length,
      uniqueKeys = uniqueKeys.length,
      collisions = shows.length - uniqueKeys.length,
      treeSize = finalTree.size,
      treeHeight = finalTree.height,
      insertionTimeMs = elapsedMs
    )
    IndexResult(finalTree, stats, keyMap)

  def buildTextualIndex(
                         shows: List[NetflixShow],
                         minDegree: Int = 2
                       ): IndexResult[Long] =
    val startTime = System.nanoTime()
    val entries = shows.map(s => (KeyGenerator.polyHash(s.title), s))
    val keyMap = entries.toMap
    implicit val longOrdering: Ordering[Long] = Ordering.Long
    val uniqueKeys = keyMap.keys.toList.sorted // Ordenar claves para inserción eficiente
    val emptyTree = new BTreeEmpty[Long, NetflixShow](minDegree)
    val finalTree = uniqueKeys.foldLeft(emptyTree.asInstanceOf[IBTree[Long, NetflixShow]]) {
      (tree, key) => tree.insert(key, keyMap(key))
    }
    val elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0
    val stats = IndexStats(
      totalShows = shows.length,
      uniqueKeys = uniqueKeys.length,
      collisions = shows.length - uniqueKeys.length,
      treeSize = finalTree.size,
      treeHeight = finalTree.height,
      insertionTimeMs = elapsedMs
    )
    IndexResult(finalTree, stats, keyMap)

  def buildCombinedIndex(
                          shows: List[NetflixShow],
                          minDegree: Int = 2
                        ): IndexResult[Long] =
    val startTime = System.nanoTime()
    val maxShowNum = shows.map(s => KeyGenerator.extractShowNum(s.showId)).maxOption.getOrElse(0)
    val entries: List[(Long, NetflixShow)] = shows.map { s =>
      val combinedKey: Long = KeyGenerator.combinedKey(s.title, s.showId, maxShowNum).toLong
      (combinedKey, s)
    }
    val keyMap: Map[Long, NetflixShow] = entries.toMap
    implicit val longOrdering: Ordering[Long] = Ordering.Long
    val uniqueKeys: List[Long] = keyMap.keys.toList.sorted
    val emptyTree = new BTreeEmpty[Long, NetflixShow](minDegree)
    val finalTree = uniqueKeys.foldLeft(emptyTree.asInstanceOf[IBTree[Long, NetflixShow]]) {
      (tree, key) => tree.insert(key, keyMap(key))
    }
    val elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0
    val stats = IndexStats(
      totalShows = shows.length,
      uniqueKeys = uniqueKeys.length,
      collisions = shows.length - uniqueKeys.length,
      treeSize = finalTree.size,
      treeHeight = finalTree.height,
      insertionTimeMs = elapsedMs
    )
    IndexResult(finalTree, stats, keyMap)

  def analyzeKeyDistribution[K](keyMap: Map[K, NetflixShow])(implicit ord: Ordering[K]): (K, K, String) =
    if keyMap.isEmpty then
      throw new IllegalArgumentException("Cannot analyze empty key map")
    val keys = keyMap.keys.toList
    val minKey = keys.min
    val maxKey = keys.max
    (minKey, maxKey, s"Range: $minKey to $maxKey")

  def validateIndex[K](result: IndexResult[K]): Boolean =
    if result == null then false
    else
      val treeOk = result.tree != null && result.tree.size > 0
      val statsOk = result.stats != null && result.stats.totalShows >= 0
      val keyMapOk = result.keyMap != null
      treeOk && statsOk && keyMapOk