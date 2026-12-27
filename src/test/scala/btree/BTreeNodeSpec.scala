package btree

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class BTreeNodeSpec extends AnyFunSuite with Matchers:

  test("BTreeNode should reject minDegree < 2") {
    val child = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2)
    assertThrows[IllegalArgumentException] {
      new BTreeNode[Int, String](Vector.empty, Vector.empty, Vector(child), 1)
    }
  }

  test("BTreeNode should reject mismatched keys and values") {
    val child1 = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val child2 = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    assertThrows[IllegalArgumentException] {
      new BTreeNode[Int, String](Vector(10, 20), Vector("ten"), Vector(child1, child2), 2)
    }
  }

  test("BTreeNode should reject incorrect children count") {
    val child = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2)
    assertThrows[IllegalArgumentException] {
      new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(child), 2)
    }
  }

  test("BTreeNode should accept valid structure with 1 key and 2 children") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)

    assert(node.keys == Vector(10))
    assert(node.values == Vector("ten"))
    assert(node.children.length == 2)
  }

  test("BTreeNode should report correct basic properties") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val middle = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val right = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10, 20),
      Vector("ten", "twenty"),
      Vector(left, middle, right),
      2
    )

    assert(!node.isEmpty)
    assert(node.t == 2)
    assert(node.minDegree == 2)
    assert(!node.isLeaf)
    assert(node.height == 2)
  }

  test("BTreeNode size should sum keys and all children") {
    val left = new BTreeLeaf[Int, String](Vector(5, 7), Vector("five", "seven"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15, 17), Vector("fifteen", "seventeen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    assert(node.size == 5)
  }

  test("BTreeNode isFull should work correctly") {
    val child1 = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val child2 = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val child3 = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)
    val child4 = new BTreeLeaf[Int, String](Vector(35), Vector("thirty-five"), 2)

    val notFull = new BTreeNode[Int, String](
      Vector(10, 20),
      Vector("ten", "twenty"),
      Vector(child1, child2, child3),
      2
    )
    assert(!notFull.isFull)

    val full = new BTreeNode[Int, String](
      Vector(10, 20, 30),
      Vector("ten", "twenty", "thirty"),
      Vector(child1, child2, child3, child4),
      2
    )
    assert(full.isFull)
  }

  test("BTreeNode search should find key in node itself") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val middle = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val right = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10, 20),
      Vector("TEN", "TWENTY"),
      Vector(left, middle, right),
      2
    )

    assert(node.search(10).contains("TEN"))
    assert(node.search(20).contains("TWENTY"))
  }

  test("BTreeNode search should delegate to left child") {
    val left = new BTreeLeaf[Int, String](Vector(3, 5, 7), Vector("three", "five", "seven"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    assert(node.search(3).contains("three"))
    assert(node.search(5).contains("five"))
    assert(node.search(7).contains("seven"))
  }

  test("BTreeNode search should delegate to right child") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15, 17, 19), Vector("fifteen", "seventeen", "nineteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    assert(node.search(15).contains("fifteen"))
    assert(node.search(17).contains("seventeen"))
    assert(node.search(19).contains("nineteen"))
  }

  test("BTreeNode search should delegate to middle child") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val middle = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val right = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10, 20),
      Vector("ten", "twenty"),
      Vector(left, middle, right),
      2
    )

    assert(node.search(15).contains("fifteen"))
  }

  test("BTreeNode search should return None for non-existing keys") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    assert(node.search(1).isEmpty)
    assert(node.search(7).isEmpty)
    assert(node.search(12).isEmpty)
    assert(node.search(100).isEmpty)
  }

  test("BTreeNode contains should work correctly") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    assert(node.contains(5))
    assert(node.contains(10))
    assert(node.contains(15))
    assert(!node.contains(1))
    assert(!node.contains(20))
  }

  test("BTreeNode search in multi-level tree") {
    val leaf1 = new BTreeLeaf[Int, String](Vector(3, 5), Vector("three", "five"), 2)
    val leaf2 = new BTreeLeaf[Int, String](Vector(13, 15), Vector("thirteen", "fifteen"), 2)
    val leaf3 = new BTreeLeaf[Int, String](Vector(23, 25), Vector("twenty-three", "twenty-five"), 2)

    val internalLeft = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(leaf1, leaf2),
      2
    )

    val root = new BTreeNode[Int, String](
      Vector(20),
      Vector("twenty"),
      Vector(internalLeft, leaf3),
      2
    )

    assert(root.height == 3)
    assert(root.search(3).contains("three"))
    assert(root.search(10).contains("ten"))
    assert(root.search(15).contains("fifteen"))
    assert(root.search(20).contains("twenty"))
    assert(root.search(25).contains("twenty-five"))
  }

  test("BTreeNode insert into non-full leaf child") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    val newTree = node.insert(7, "seven").asInstanceOf[BTreeNode[Int, String]]

    val leftChild = newTree.children(0).asInstanceOf[BTreeLeaf[Int, String]]
    assert(leftChild.keys == Vector(5, 7))
    assert(leftChild.values == Vector("five", "seven"))
  }

  test("BTreeNode insert should update existing key") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    val newTree = node.insert(5, "FIVE_UPDATED").asInstanceOf[BTreeNode[Int, String]]

    val leftChild = newTree.children(0).asInstanceOf[BTreeLeaf[Int, String]]
    assert(leftChild.values == Vector("FIVE_UPDATED"))
  }

  test("BTreeNode insert should maintain immutability") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val original = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    val modified = original.insert(7, "seven").asInstanceOf[BTreeNode[Int, String]]

    val origLeft = original.children(0).asInstanceOf[BTreeLeaf[Int, String]]
    assert(origLeft.keys == Vector(5))
    assert(original.keys == Vector(10))

    val modLeft = modified.children(0).asInstanceOf[BTreeLeaf[Int, String]]
    assert(modLeft.keys == Vector(5, 7))
  }

  test("BTreeNode should split full leaf child") {
    val fullLeaf = new BTreeLeaf[Int, String](Vector(5, 7, 9), Vector("five", "seven", "nine"), 2)
    val rightLeaf = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(fullLeaf, rightLeaf),
      2
    )

    val newTree = node.insert(6, "six").asInstanceOf[BTreeNode[Int, String]]

    assert(newTree.keys.length == 2)
    assert(newTree.keys.contains(7))
    assert(newTree.keys.contains(10))

    assert(newTree.children.length == 3)
  }

  test("BTreeNode should create new root when inserting into full root") {
    val child1 = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val child2 = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val child3 = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)
    val child4 = new BTreeLeaf[Int, String](Vector(35), Vector("thirty-five"), 2)

    val fullNode = new BTreeNode[Int, String](
      Vector(10, 20, 30),
      Vector("ten", "twenty", "thirty"),
      Vector(child1, child2, child3, child4),
      2
    )

    assert(fullNode.isFull)

    val newTree = fullNode.insert(40, "forty")

    assert(newTree.height == fullNode.height + 1)
    assert(!newTree.isEmpty)
  }

  test("BTreeNode split should promote median key") {
    val fullLeaf = new BTreeLeaf[Int, String](Vector(5, 7, 9), Vector("five", "seven", "nine"), 2)
    val rightLeaf = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(fullLeaf, rightLeaf),
      2
    )

    val newTree = node.insert(6, "six").asInstanceOf[BTreeNode[Int, String]]

    assert(newTree.keys.contains(7))
    assert(newTree.search(7).contains("seven"))
  }

  test("BTreeNode toString should format correctly") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    val str = node.toString
    assert(str.contains("Internal[10->ten]"))
    assert(str.contains("Leaf[5->five]"))
    assert(str.contains("Leaf[15->fifteen]"))
  }

  test("BTreeNode toString with indent should format correctly") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    val str = node.toString("  ")
    assert(str.startsWith("  Internal[10->ten]"))
  }

  test("BTreeNode validateInvariants should pass for valid tree") {
    val left = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    assert(node.validateInvariants)
  }

  test("BTreeNode validateInvariants should verify sorted keys") {
    val child1 = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val child2 = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val child3 = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)

    val sorted = new BTreeNode[Int, String](
      Vector(10, 20),
      Vector("ten", "twenty"),
      Vector(child1, child2, child3),
      2
    )

    assert(sorted.validateInvariants)
  }

  test("BTreeNode validateInvariants should verify same height for all children") {
    val leaf1 = new BTreeLeaf[Int, String](Vector(5), Vector("five"), 2)
    val leaf2 = new BTreeLeaf[Int, String](Vector(15), Vector("fifteen"), 2)
    val leaf3 = new BTreeLeaf[Int, String](Vector(25), Vector("twenty-five"), 2)

    val node = new BTreeNode[Int, String](
      Vector(10, 20),
      Vector("ten", "twenty"),
      Vector(leaf1, leaf2, leaf3),
      2
    )

    assert(node.validateInvariants)
  }

  test("BTreeNode validateInvariants should fail for children with different heights") {
    val leaf1 = new BTreeLeaf[Int, String](Vector(3, 5), Vector("three", "five"), 2)
    val leaf2 = new BTreeLeaf[Int, String](Vector(13, 15), Vector("thirteen", "fifteen"), 2)
    val leaf3 = new BTreeLeaf[Int, String](Vector(23, 25), Vector("twenty-three", "twenty-five"), 2)

    val internalLeft = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(leaf1, leaf2),
      2
    )

    val root = new BTreeNode[Int, String](
      Vector(20),
      Vector("twenty"),
      Vector(internalLeft, leaf3),
      2
    )

    assert(!root.validateInvariants)
  }

  test("BTreeNode sequential insertions should maintain structure") {
    var tree: IBTree[Int, String] = new BTreeEmpty[Int, String](2)

    val keysToInsert = List(10, 20, 5, 6, 12, 30, 7, 17)
    keysToInsert.foreach { k =>
      tree = tree.insert(k, s"val$k")
    }

    keysToInsert.foreach { k =>
      assert(tree.contains(k), s"Tree should contain key $k")
      assert(tree.search(k).contains(s"val$k"))
    }

    assert(tree.validateInvariants)
  }

  test("BTreeNode ascending insertions should maintain balance") {
    var tree: IBTree[Int, String] = new BTreeEmpty[Int, String](2)

    (1 to 10).foreach { k =>
      tree = tree.insert(k, s"val$k")
    }

    (1 to 10).foreach { k =>
      assert(tree.contains(k))
    }

    assert(tree.validateInvariants)
  }

  test("BTreeNode descending insertions should maintain balance") {
    var tree: IBTree[Int, String] = new BTreeEmpty[Int, String](2)

    (10 to 1 by -1).foreach { k =>
      tree = tree.insert(k, s"val$k")
    }

    (1 to 10).foreach { k =>
      assert(tree.contains(k))
    }

    assert(tree.validateInvariants)
  }

  test("BTreeNode with String keys should maintain sort order") {
    val left = new BTreeLeaf[String, Int](Vector("apple"), Vector(1), 2)
    val right = new BTreeLeaf[String, Int](Vector("cherry"), Vector(3), 2)
    val node = new BTreeNode[String, Int](
      Vector("banana"),
      Vector(2),
      Vector(left, right),
      2
    )

    assert(node.search("apple").contains(1))
    assert(node.search("banana").contains(2))
    assert(node.search("cherry").contains(3))
    assert(node.validateInvariants)
  }

  test("BTreeNode with String keys should handle insertion correctly") {
    val left = new BTreeLeaf[String, Int](Vector("apple"), Vector(1), 2)
    val right = new BTreeLeaf[String, Int](Vector("cherry"), Vector(3), 2)
    val node = new BTreeNode[String, Int](
      Vector("banana"),
      Vector(2),
      Vector(left, right),
      2
    )

    val newTree = node.insert("apricot", 4)
    assert(newTree.contains("apricot"))
    assert(newTree.search("apricot").contains(4))
  }

  test("BTreeNode with large minDegree") {
    val minDeg = 5
    val keysPerChild = minDeg - 1
    val children = (0 until minDeg).map { i =>
      val start = i * 100 + 1
      val childKeys = (0 until keysPerChild).map(j => start + j).toVector
      val childValues = childKeys.map(k => s"val$k")
      new BTreeLeaf[Int, String](childKeys, childValues, minDeg)
    }.toVector
    val keys = (1 until minDeg).map(i => i * 100).toVector
    val values = keys.map(k => s"node$k")

    val node = new BTreeNode[Int, String](keys, values, children, minDeg)

    assert(node.minDegree == minDeg)
    assert(node.children.length == 5)
    assert(node.keys.length == 4)
    assert(node.validateInvariants)
  }

  test("BTreeNode complex tree with multiple levels") {
    var tree: IBTree[Int, String] = new BTreeEmpty[Int, String](3)

    (1 to 20).foreach { k =>
      tree = tree.insert(k, s"val$k")
    }

    assert(tree.size == 20)
    assert(tree.height >= 2)
    assert(tree.validateInvariants)

    (1 to 20).foreach { k =>
      assert(tree.contains(k))
      assert(tree.search(k).contains(s"val$k"))
    }
  }

  test("BTreeNode allKeys should return all keys in sorted order") {
    val left = new BTreeLeaf[Int, String](Vector(3, 5), Vector("three", "five"), 2)
    val right = new BTreeLeaf[Int, String](Vector(15, 17), Vector("fifteen", "seventeen"), 2)
    val node = new BTreeNode[Int, String](
      Vector(10),
      Vector("ten"),
      Vector(left, right),
      2
    )

    val allKeys = node.allKeys
    assert(allKeys == Vector(3, 5, 10, 15, 17))
    assert(allKeys == allKeys.sorted)
  }