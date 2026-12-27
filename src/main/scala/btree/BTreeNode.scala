package btree

import scala.math.Ordering

class BTreeNode[K, V](
                       val keys: Vector[K],
                       val values: Vector[V],
                       val children: Vector[IBTree[K, V]],
                       val minDegree: Int = 2
                     )(implicit val ord: Ordering[K]) extends IBTree[K, V]:

  require(minDegree >= 2, s"minDegree must be >= 2, got $minDegree")
  require(keys.length == values.length, s"keys.length=${keys.length} != values.length=${values.length}")
  require(
    children.length == keys.length + 1,
    s"children.length=${children.length} != keys.length+1=${keys.length + 1}"
  )
  require(keys.length <= 2 * minDegree - 1, s"Node has too many keys: ${keys.length} > ${2 * minDegree - 1}")

  def t: Int = minDegree
  def isEmpty: Boolean = false
  def size: Int = keys.length + children.map(_.size).sum
  def height: Int = 1 + children.head.height

  def allKeys: Vector[K] =
    children.indices.foldLeft(Vector.empty[K]) { (acc, i) =>
      val accWithChild = acc ++ children(i).allKeys
      if i < keys.length then accWithChild :+ keys(i) else accWithChild
    }

  def contains(key: K): Boolean = search(key).isDefined

  def search(key: K): Option[V] =
    if keys.isEmpty then
      children.head.search(key)
    else
      val idx = BTreeUtils.binarySearchForKey(key, keys)
      if idx < keys.length && ord.equiv(keys(idx), key) then
        Some(values(idx))
      else
        children(idx).search(key)

  def insert(key: K, value: V): IBTree[K, V] =
    if isFull then
      val newRoot = new BTreeNode(
        Vector.empty[K],
        Vector.empty[V],
        Vector(this),
        minDegree
      )
      val afterSplit = newRoot.splitChild(0)
      afterSplit.insertNonFull(key, value)
    else
      insertNonFull(key, value)

  private def insertNonFull(key: K, value: V): IBTree[K, V] =
    if keys.nonEmpty then
      val idx0 = BTreeUtils.binarySearchForKey(key, keys)
      if idx0 < keys.length && ord.equiv(keys(idx0), key) then
        return new BTreeNode(keys, values.updated(idx0, value), children, minDegree)

    val childIdx = findChildIndex(key)
    val child = children(childIdx)

    if child.isFull then
      // The split moves the child's median up to this node, and it may be the key being inserted:
      // insert again from this level so that case updates the value instead of adding a duplicate.
      splitChild(childIdx).insertNonFull(key, value)
    else
      insertIntoChild(childIdx, key, value)

  private def insertIntoChild(childIdx: Int, key: K, value: V): IBTree[K, V] =
    val newChild = children(childIdx).insert(key, value)
    new BTreeNode(keys, values, children.updated(childIdx, newChild), minDegree)

  private def splitChild(childIdx: Int): BTreeNode[K, V] =
    children(childIdx) match
      case leaf: BTreeLeaf[K, V] => splitLeaf(childIdx, leaf)
      case internal: BTreeNode[K, V] => splitInternal(childIdx, internal)
      case empty: BTreeEmpty[K, V] =>
        throw new IllegalStateException("Cannot split an empty child")

  private def splitLeaf(childIdx: Int, child: BTreeLeaf[K, V]): BTreeNode[K, V] =
    require(child.isFull, s"Attempting to split non-full leaf with ${child.keys.length} keys")

    val medianIdx = minDegree - 1
    val medianKey = child.keys(medianIdx)
    val medianValue = child.values(medianIdx)

    val leftChild = new BTreeLeaf(
      child.keys.take(medianIdx),
      child.values.take(medianIdx),
      minDegree
    )

    val rightChild = new BTreeLeaf(
      child.keys.drop(medianIdx + 1),
      child.values.drop(medianIdx + 1),
      minDegree
    )

    rebuildAfterSplit(childIdx, medianKey, medianValue, leftChild, rightChild)

  private def splitInternal(childIdx: Int, child: BTreeNode[K, V]): BTreeNode[K, V] =
    require(child.isFull, s"Attempting to split non-full node with ${child.keys.length} keys")

    val medianIdx = minDegree - 1
    val medianKey = child.keys(medianIdx)
    val medianValue = child.values(medianIdx)

    val leftChild = new BTreeNode(
      child.keys.take(medianIdx),
      child.values.take(medianIdx),
      child.children.take(minDegree),
      minDegree
    )

    val rightChild = new BTreeNode(
      child.keys.drop(medianIdx + 1),
      child.values.drop(medianIdx + 1),
      child.children.drop(minDegree),
      minDegree
    )

    rebuildAfterSplit(childIdx, medianKey, medianValue, leftChild, rightChild)

  private def rebuildAfterSplit(
                                 childIdx: Int,
                                 medianKey: K,
                                 medianValue: V,
                                 leftChild: IBTree[K, V],
                                 rightChild: IBTree[K, V]
                               ): BTreeNode[K, V] =
    val newKeys = keys.patch(childIdx, Vector(medianKey), 0)
    val newValues = values.patch(childIdx, Vector(medianValue), 0)
    val newChildren = children.patch(childIdx, Vector(leftChild, rightChild), 1)
    new BTreeNode(newKeys, newValues, newChildren, minDegree)

  private def findChildIndex(key: K): Int =
    BTreeUtils.binarySearchForKey(key, keys)

  override def toString: String =
    val keysStr = keys.zip(values).map((k, v) => s"$k->$v").mkString(", ")
    val childrenStr = children.map(_.toString("  ")).mkString("\n")
    s"Internal[$keysStr]\n$childrenStr"

  def toString(indent: String): String =
    val keysStr = keys.zip(values).map((k, v) => s"$k->$v").mkString(", ")
    val childrenStr = children.map(_.toString(indent + "  ")).mkString("\n")
    s"${indent}Internal[$keysStr]\n$childrenStr"

  def validateInvariants: Boolean =
    def checkBaseInvariants(n: Int, kvOk: Boolean, isRoot: Boolean, keysVec: Vector[K]): Boolean =
      val minOk = if isRoot then n >= 0 else n >= (minDegree - 1)
      val maxOk = n <= 2 * minDegree - 1
      val sorted = BTreeUtils.isSorted(keysVec)
      (minDegree >= 2) && kvOk && minOk && maxOk && sorted

    def validateNode(node: IBTree[K, V], isRoot: Boolean): Boolean =
      node match
        case e: BTreeEmpty[K, V] =>
          e.minDegree >= 2

        case leaf: BTreeLeaf[K, V] =>
          val n = leaf.keys.length
          val minOk = if isRoot then n >= 1 else n >= (minDegree - 1)
          val maxOk = n <= 2 * minDegree - 1
          val kvOk = leaf.keys.length == leaf.values.length
          val sorted = BTreeUtils.isSorted(leaf.keys)
          (minDegree >= 2) && kvOk && minOk && maxOk && sorted

        case node: BTreeNode[K, V] =>
          val n = node.keys.length
          val kvOk = node.keys.length == node.values.length
          val childrenCountOk = node.children.length == n + 1

          val heights = node.children.map(_.height)
          val sameHeight = if heights.isEmpty then true else heights.distinct.length == 1

          val childrenValid = node.children.forall(c => validateNode(c, false))

          // Every key of child i lies strictly between the separators keys(i - 1) and keys(i)
          val separatorsOk = node.children.indices.forall { i =>
            val childKeys = node.children(i).allKeys
            childKeys.forall { k =>
              (i == 0 || ord.gt(k, node.keys(i - 1))) && (i == n || ord.lt(k, node.keys(i)))
            }
          }

          childrenCountOk && sameHeight && childrenValid && separatorsOk &&
            checkBaseInvariants(n, kvOk, isRoot, node.keys)

    validateNode(this, true)

  def isFull: Boolean = keys.length == 2 * minDegree - 1
  def isLeaf: Boolean = false