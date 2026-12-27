package btree

import scala.math.Ordering

class BTreeEmpty[K, V](val minDegree: Int = 2)(implicit val ord: Ordering[K])
  extends IBTree[K, V]:

  require(minDegree >= 2, s"minDegree must be >= 2, got $minDegree")

  def t: Int = minDegree
  def isEmpty: Boolean = true
  def size: Int = 0
  def height: Int = 0
  def contains(key: K): Boolean = false
  def search(key: K): Option[V] = None
  def allKeys: Vector[K] = Vector.empty

  def insert(key: K, value: V): IBTree[K, V] =
    new BTreeLeaf(Vector(key), Vector(value), minDegree)

  override def toString: String = s"Empty(t=$minDegree)"
  def toString(indent: String): String = s"${indent}Empty(t=$minDegree)"

  def validateInvariants: Boolean = minDegree >= 2
  def isFull: Boolean = false
  def isLeaf: Boolean = true