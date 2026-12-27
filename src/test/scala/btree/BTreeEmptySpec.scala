package btree

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class BTreeEmptySpec extends AnyFunSuite with Matchers:

  test("BTreeEmpty should reject minDegree < 2") {
    assertThrows[IllegalArgumentException] {
      new BTreeEmpty[Int, String](1)
    }
  }

  test("BTreeEmpty should report empty properties") {
    val emptyTree = new BTreeEmpty[Int, String](3)

    assert(emptyTree.isEmpty)
    assert(emptyTree.size == 0)
    assert(emptyTree.height == 0)
    assert(!emptyTree.contains(10))
    assert(emptyTree.search(10).isEmpty)
  }

  test("BTreeEmpty insert should produce a non-empty leaf with one element") {
    val emptyTree = new BTreeEmpty[Int, String](3)
    val newTree = emptyTree.insert(10, "ten")

    assert(!newTree.isEmpty)
    assert(newTree.size == 1)
    assert(newTree.contains(10))
    assert(newTree.search(10).contains("ten"))
  }

  test("BTreeEmpty toString should format correctly") {
    val emptyTree = new BTreeEmpty[Int, String](3)

    assert(emptyTree.toString == "Empty(t=3)")
    assert(emptyTree.toString("  ") == "  Empty(t=3)")
  }

  test("BTreeEmpty invariants and flags") {
    val emptyTree = new BTreeEmpty[Int, String](3)

    assert(emptyTree.validateInvariants)
    assert(!emptyTree.isFull)
    assert(emptyTree.isLeaf)
  }

  test("BTreeEmpty with minDegree 2 should work correctly") {
    val emptyTree = new BTreeEmpty[Int, String](2)

    assert(emptyTree.t == 2)
    assert(emptyTree.minDegree == 2)
    assert(emptyTree.isEmpty)
  }

  test("BTreeEmpty allKeys should return empty vector") {
    val emptyTree = new BTreeEmpty[Int, String](2)

    assert(emptyTree.allKeys == Vector.empty)
  }

  test("BTreeEmpty multiple insertions should maintain tree structure") {
    var tree: IBTree[Int, String] = new BTreeEmpty[Int, String](2)

    tree = tree.insert(10, "ten")
    tree = tree.insert(20, "twenty")
    tree = tree.insert(5, "five")

    assert(tree.size == 3)
    assert(tree.contains(10))
    assert(tree.contains(20))
    assert(tree.contains(5))
  }