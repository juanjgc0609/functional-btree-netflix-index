package btree

import scala.math.Ordering

trait IBTree[K, V]:
  implicit def ord: Ordering[K]

  def t: Int
  def isEmpty: Boolean
  def size: Int
  def height: Int
  def contains(key: K): Boolean
  def search(key: K): Option[V]
  def insert(key: K, value: V): IBTree[K, V]
  def isFull: Boolean
  def isLeaf: Boolean
  def validateInvariants: Boolean
  def toString(indent: String = ""): String
  def allKeys: Vector[K]