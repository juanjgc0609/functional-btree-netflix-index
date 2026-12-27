package btree

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class BTreeLeafSpec extends AnyFunSuite with Matchers:

  test("BTreeLeaf should reject minDegree < 2") {
    assertThrows[IllegalArgumentException] {
      new BTreeLeaf[Int, String](Vector(1), Vector("one"), 1)
    }
  }

  test("BTreeLeaf should reject mismatched keys and values") {
    assertThrows[IllegalArgumentException] {
      new BTreeLeaf[Int, String](Vector(1, 2), Vector("one"), 2)
    }
  }

  test("BTreeLeaf should reject empty keys/values") {
    assertThrows[IllegalArgumentException] {
      new BTreeLeaf[Int, String](Vector.empty, Vector.empty, 2)
    }
  }

  test("BTreeLeaf should accept valid single element") {
    val leaf = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2)
    assert(leaf.size == 1)
    assert(leaf.keys == Vector(10))
    assert(leaf.values == Vector("ten"))
  }

  test("BTreeLeaf should report correct basic properties") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)

    assert(!leaf.isEmpty)
    assert(leaf.size == 3)
    assert(leaf.height == 1)
    assert(leaf.t == 2)
    assert(leaf.minDegree == 2)
    assert(leaf.isLeaf)
  }

  test("BTreeLeaf isFull should work correctly") {
    val notFull = new BTreeLeaf[Int, String](Vector(5, 10), Vector("five", "ten"), 2)
    assert(!notFull.isFull)

    val full = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)
    assert(full.isFull)

    val notFull2 = new BTreeLeaf[Int, String](Vector(1, 2, 3, 4), Vector("a", "b", "c", "d"), 3)
    assert(!notFull2.isFull)

    val full2 = new BTreeLeaf[Int, String](Vector(1, 2, 3, 4, 5), Vector("a", "b", "c", "d", "e"), 3)
    assert(full2.isFull)
  }

  test("BTreeLeaf search should find existing keys") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15, 20), Vector("five", "ten", "fifteen", "twenty"), 3)

    assert(leaf.search(5).contains("five"))
    assert(leaf.search(10).contains("ten"))
    assert(leaf.search(15).contains("fifteen"))
    assert(leaf.search(20).contains("twenty"))
  }

  test("BTreeLeaf search should return None for non-existing keys") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)

    assert(leaf.search(1).isEmpty)
    assert(leaf.search(7).isEmpty)
    assert(leaf.search(12).isEmpty)
    assert(leaf.search(100).isEmpty)
  }

  test("BTreeLeaf contains should work correctly") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)

    assert(leaf.contains(5))
    assert(leaf.contains(10))
    assert(leaf.contains(15))
    assert(!leaf.contains(1))
    assert(!leaf.contains(7))
    assert(!leaf.contains(20))
  }

  test("BTreeLeaf insert should add new key in correct sorted position - beginning") {
    val leaf = new BTreeLeaf[Int, String](Vector(10, 20), Vector("ten", "twenty"), 2)
    val newLeaf = leaf.insert(5, "five").asInstanceOf[BTreeLeaf[Int, String]]

    assert(newLeaf.keys == Vector(5, 10, 20))
    assert(newLeaf.values == Vector("five", "ten", "twenty"))
    assert(newLeaf.size == 3)
  }

  test("BTreeLeaf insert should add new key in correct sorted position - middle") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 20), Vector("five", "twenty"), 2)
    val newLeaf = leaf.insert(10, "ten").asInstanceOf[BTreeLeaf[Int, String]]

    assert(newLeaf.keys == Vector(5, 10, 20))
    assert(newLeaf.values == Vector("five", "ten", "twenty"))
  }

  test("BTreeLeaf insert should add new key in correct sorted position - end") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10), Vector("five", "ten"), 2)
    val newLeaf = leaf.insert(20, "twenty").asInstanceOf[BTreeLeaf[Int, String]]

    assert(newLeaf.keys == Vector(5, 10, 20))
    assert(newLeaf.values == Vector("five", "ten", "twenty"))
  }

  test("BTreeLeaf insert should update existing key (upsert)") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)
    val newLeaf = leaf.insert(10, "TEN_UPDATED").asInstanceOf[BTreeLeaf[Int, String]]

    assert(newLeaf.keys == Vector(5, 10, 15))
    assert(newLeaf.values == Vector("five", "TEN_UPDATED", "fifteen"))
    assert(newLeaf.size == 3)
  }

  test("BTreeLeaf insert should maintain immutability") {
    val original = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2)
    val modified = original.insert(20, "twenty").asInstanceOf[BTreeLeaf[Int, String]]

    assert(original.keys == Vector(10))
    assert(original.values == Vector("ten"))
    assert(original.size == 1)

    assert(modified.keys == Vector(10, 20))
    assert(modified.values == Vector("ten", "twenty"))
    assert(modified.size == 2)
  }

  test("BTreeLeaf insert on full leaf should split and produce a valid tree (new root)") {
    val fullLeaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)

    assert(fullLeaf.isFull)

    val result = fullLeaf.insert(7, "seven")

    assert(!result.isLeaf, "Expected result to be a non-leaf (new root after split)")
    assert(result.contains(7), "Resulting tree should contain inserted key 7")
    assert(result.validateInvariants, "Resulting tree should satisfy invariants")
    assert(result.height == 2, "Resulting tree height should be 2 after split")
  }

  test("BTreeLeaf toString should format correctly") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)

    val expected = "Leaf[5->five, 10->ten, 15->fifteen]"
    assert(leaf.toString == expected)
  }

  test("BTreeLeaf toString with indent should format correctly") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10), Vector("five", "ten"), 2)

    val expected = "  Leaf[5->five, 10->ten]"
    assert(leaf.toString("  ") == expected)
  }

  test("BTreeLeaf toString with single element") {
    val leaf = new BTreeLeaf[Int, String](Vector(42), Vector("answer"), 2)

    assert(leaf.toString == "Leaf[42->answer]")
  }

  test("BTreeLeaf validateInvariants should pass for valid leaf") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)
    assert(leaf.validateInvariants)
  }

  test("BTreeLeaf validateInvariants should pass for single element") {
    val leaf = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2)
    assert(leaf.validateInvariants)
  }

  test("BTreeLeaf validateInvariants should pass for maximum elements") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)
    assert(leaf.validateInvariants)
    assert(leaf.isFull)
  }

  test("BTreeLeaf validateInvariants should verify sorted keys") {
    val sorted = new BTreeLeaf[Int, String](Vector(1, 5, 10, 20), Vector("a", "b", "c", "d"), 3)
    assert(sorted.validateInvariants)
  }

  test("BTreeLeaf with String keys should maintain sort order") {
    val leaf = new BTreeLeaf[String, Int](Vector("apple", "banana"), Vector(1, 2), 2)
    val newLeaf = leaf.insert("cherry", 3).asInstanceOf[BTreeLeaf[String, Int]]

    assert(newLeaf.keys == Vector("apple", "banana", "cherry"))
    assert(newLeaf.values == Vector(1, 2, 3))
    assert(newLeaf.validateInvariants)
  }

  test("BTreeLeaf with String keys should insert in middle correctly") {
    val leaf = new BTreeLeaf[String, Int](Vector("apple", "cherry"), Vector(1, 3), 2)
    val newLeaf = leaf.insert("banana", 2).asInstanceOf[BTreeLeaf[String, Int]]

    assert(newLeaf.keys == Vector("apple", "banana", "cherry"))
    assert(newLeaf.values == Vector(1, 2, 3))
  }

  test("BTreeLeaf with negative numbers should work correctly") {
    val leaf = new BTreeLeaf[Int, String](Vector(-10, 0, 10), Vector("minus", "zero", "plus"), 2)

    assert(leaf.search(-10).contains("minus"))
    assert(leaf.search(0).contains("zero"))
    assert(leaf.search(10).contains("plus"))
    assert(leaf.validateInvariants)
  }

  test("BTreeLeaf insert negative number in correct position") {
    val leaf = new BTreeLeaf[Int, String](Vector(0, 10), Vector("zero", "ten"), 2)
    val newLeaf = leaf.insert(-5, "minus").asInstanceOf[BTreeLeaf[Int, String]]

    assert(newLeaf.keys == Vector(-5, 0, 10))
    assert(newLeaf.values == Vector("minus", "zero", "ten"))
  }

  test("BTreeLeaf with large minDegree should handle many elements") {
    val minDeg = 5
    val maxKeys = 2 * minDeg - 1
    val keys = (1 to maxKeys).toVector
    val values = keys.map(k => s"val$k")

    val leaf = new BTreeLeaf[Int, String](keys, values, minDeg)

    assert(leaf.size == maxKeys)
    assert(leaf.isFull)
    assert(leaf.validateInvariants)
    assert(leaf.search(5).contains("val5"))
  }

  test("BTreeLeaf allKeys should return all keys") {
    val leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)

    assert(leaf.allKeys == Vector(5, 10, 15))
  }