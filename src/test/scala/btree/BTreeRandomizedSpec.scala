package btree

import org.scalatest.funsuite.AnyFunSuite

import scala.util.Random

/** Compares the tree against an immutable Map on random insertion sequences. */
class BTreeRandomizedSpec extends AnyFunSuite:

  private def build(t: Int, pairs: Seq[(Int, String)]): IBTree[Int, String] =
    pairs.foldLeft(new BTreeEmpty[Int, String](t): IBTree[Int, String]) { case (tree, (k, v)) => tree.insert(k, v) }

  for t <- 2 to 5 do
    test(s"random insertions with repeated keys keep every invariant (t = $t)") {
      val random = new Random(1234L + t)
      for _ <- 1 to 40 do
        val pairs = Seq.fill(random.nextInt(400))(random.nextInt(300) -> random.nextString(3))
        val tree = build(t, pairs)
        val expected = pairs.toMap

        assert(tree.validateInvariants)
        assert(tree.size == expected.size)
        assert(tree.allKeys == expected.keys.toVector.sorted)
        expected.foreach { case (k, v) => assert(tree.search(k).contains(v), s"key $k") }
        assert(!tree.contains(-1))
        // CLRS bound on the number of edges from the root to a leaf: h <= log_t((n + 1) / 2)
        if tree.size > 0 then
          assert(tree.height - 1 <= math.log((tree.size + 1) / 2.0) / math.log(t) + 1e-9)
    }

  test("re-inserting the key that a split moves up updates it instead of duplicating it") {
    // With t = 2 this builds root [50] over the full child [10, 20, 40], whose median is 20
    val tree = build(2, Seq(40 -> "a", 50 -> "b", 60 -> "c", 10 -> "d", 20 -> "e"))
    val updated = tree.insert(20, "new")
    assert(updated.size == tree.size)
    assert(updated.search(20).contains("new"))
    assert(updated.allKeys == Vector(10, 20, 40, 50, 60))
    assert(updated.validateInvariants)
  }

  test("validateInvariants rejects a child key on the wrong side of its separator") {
    val left = new BTreeLeaf[Int, String](Vector(5, 15), Vector("a", "b"), 2)
    val right = new BTreeLeaf[Int, String](Vector(20), Vector("c"), 2)
    val node = new BTreeNode[Int, String](Vector(10), Vector("x"), Vector(left, right), 2)
    assert(!node.validateInvariants)
  }

  test("inserting never changes an earlier version of the tree") {
    val random = new Random(99L)
    val keys = Seq.fill(200)(random.nextInt(1000)).distinct
    val versions = keys.scanLeft(new BTreeEmpty[Int, String](3): IBTree[Int, String])((tree, k) => tree.insert(k, k.toString))
    versions.zipWithIndex.foreach { case (tree, i) =>
      assert(tree.size == i)
      assert(tree.allKeys == keys.take(i).sorted.toVector)
    }
  }
