package btree

import scala.math.Ordering

class BTreeLeaf[K, V](
                       val keys: Vector[K],
                       val values: Vector[V],
                       val minDegree: Int = 2
                     )(implicit val ord: Ordering[K]) extends IBTree[K, V]:

  require(minDegree >= 2, s"minDegree must be >= 2, got $minDegree")
  require(keys.length == values.length, s"keys.length=${keys.length} != values.length=${values.length}")
  require(keys.nonEmpty, "Leaf must have at least one key (empty tree is BTreeEmpty)")
  require(keys.length <= 2 * minDegree - 1, s"Leaf has too many keys: ${keys.length} > ${2 * minDegree - 1}")

  def t: Int = minDegree
  def isEmpty: Boolean = false
  def size: Int = keys.length
  def height: Int = 1
  def allKeys: Vector[K] = keys

  def contains(key: K): Boolean = search(key).isDefined

  def search(key: K): Option[V] =
    val idx = BTreeUtils.binarySearchForKey(key, keys)
    if idx < keys.length && ord.equiv(keys(idx), key) then Some(values(idx)) else None

  def insert(key: K, value: V): IBTree[K, V] =
    val idx = BTreeUtils.binarySearchForKey(key, keys)
    if idx < keys.length && ord.equiv(keys(idx), key) then
      new BTreeLeaf(keys, values.updated(idx, value), minDegree)
    else
      if isFull then
        val medianIdx = minDegree - 1
        val medianKey = keys(medianIdx)
        val medianValue = values(medianIdx)

        val leftChild = new BTreeLeaf(
          keys.take(medianIdx),
          values.take(medianIdx),
          minDegree
        )

        val rightChild = new BTreeLeaf(
          keys.drop(medianIdx + 1),
          values.drop(medianIdx + 1),
          minDegree
        )

        val newRoot = new BTreeNode[K, V](
          Vector(medianKey),
          Vector(medianValue),
          Vector(leftChild, rightChild),
          minDegree
        )

        newRoot.insert(key, value)
      else
        val pos = idx
        new BTreeLeaf(
          keys.patch(pos, Vector(key), 0),
          values.patch(pos, Vector(value), 0),
          minDegree
        )

  override def toString: String =
    s"Leaf[${keys.zip(values).map((k, v) => s"$k->$v").mkString(", ")}]"

  def toString(indent: String): String =
    s"${indent}Leaf[${keys.zip(values).map((k, v) => s"$k->$v").mkString(", ")}]"

  def validateInvariants: Boolean =
    val n = keys.length
    val minOk = n >= 1
    val maxOk = n <= 2 * minDegree - 1
    val kvMatch = keys.length == values.length
    val sorted = BTreeUtils.isSorted(keys)
    (minDegree >= 2) && kvMatch && minOk && maxOk && sorted

  def isFull: Boolean = keys.length == 2 * minDegree - 1
  def isLeaf: Boolean = true