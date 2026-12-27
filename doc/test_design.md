# Unit Test Design

## Test Scenario Setup

| Name | Class | Scenario |
|------|-------|----------|
| emptyTree() | BTreeEmptySpec | emptyTree = new BTreeEmpty[Int, String](3) |
| leafTree() | BTreeLeafSpec | leafTree = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) |
| nodeTree() | BTreeNodeSpec | nodeTree = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(leftChild, rightChild), 2) |

---

## Test Case Design

### BTreeEmpty Tests

#### Test's Goal: Verify that an empty B-Tree reports correct empty properties

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeEmpty | isEmpty() | emptyTree() | tree = new BTreeEmpty[Int, String](3) | The tree is empty<br>`tree.isEmpty == true` |
| BTreeEmpty | size() | emptyTree() | tree = new BTreeEmpty[Int, String](3) | The tree has size 0<br>`tree.size == 0` |
| BTreeEmpty | height() | emptyTree() | tree = new BTreeEmpty[Int, String](3) | The tree has height 0<br>`tree.height == 0` |
| BTreeEmpty | contains() | emptyTree() | tree = new BTreeEmpty[Int, String](3)<br>key = 10 | The tree does not contain any key<br>`tree.contains(10) == false` |
| BTreeEmpty | search() | emptyTree() | tree = new BTreeEmpty[Int, String](3)<br>key = 10 | The search returns None<br>`tree.search(10).isEmpty == true` |

#### Test's Goal: Verify that inserting into an empty tree produces a non-empty leaf with one element

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeEmpty | insert() | emptyTree() | tree = new BTreeEmpty[Int, String](3)<br>key = 10<br>value = "ten" | The new tree is not empty and contains the inserted element<br>`newTree.isEmpty == false`<br>`newTree.size == 1`<br>`newTree.contains(10) == true`<br>`newTree.search(10) == Some("ten")` |

#### Test's Goal: Verify that BTreeEmpty toString formats correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeEmpty | toString() | emptyTree() | tree = new BTreeEmpty[Int, String](3)<br>indent = "" | The string representation shows empty tree with minDegree<br>`tree.toString == "Empty(t=3)"` |
| BTreeEmpty | toString() | emptyTree() | tree = new BTreeEmpty[Int, String](3)<br>indent = "  " | The string representation includes indentation<br>`tree.toString("  ") == "  Empty(t=3)"` |

#### Test's Goal: Verify that BTreeEmpty validates invariants and flags correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeEmpty | validateInvariants() | emptyTree() | tree = new BTreeEmpty[Int, String](3) | The empty tree is valid<br>`tree.validateInvariants == true` |
| BTreeEmpty | isFull() | emptyTree() | tree = new BTreeEmpty[Int, String](3) | The empty tree is not full<br>`tree.isFull == false` |
| BTreeEmpty | isLeaf() | emptyTree() | tree = new BTreeEmpty[Int, String](3) | The empty tree is considered a leaf<br>`tree.isLeaf == true` |

#### Test's Goal: Verify that BTreeEmpty rejects invalid minimum degree

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeEmpty | constructor | N/A | minDegree = 1 | An IllegalArgumentException is thrown<br>`assertThrows[IllegalArgumentException]` |

---

### BTreeLeaf Tests

#### Test's Goal: Verify that BTreeLeaf constructor validates parameters correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | constructor | N/A | keys = Vector(1)<br>values = Vector("one")<br>minDegree = 1 | An IllegalArgumentException is thrown for minDegree < 2<br>`assertThrows[IllegalArgumentException]` |
| BTreeLeaf | constructor | N/A | keys = Vector(1, 2)<br>values = Vector("one")<br>minDegree = 2 | An IllegalArgumentException is thrown for mismatched lengths<br>`assertThrows[IllegalArgumentException]` |
| BTreeLeaf | constructor | N/A | keys = Vector.empty<br>values = Vector.empty<br>minDegree = 2 | An IllegalArgumentException is thrown for empty keys/values<br>`assertThrows[IllegalArgumentException]` |
| BTreeLeaf | constructor | N/A | keys = Vector(10)<br>values = Vector("ten")<br>minDegree = 2 | A valid leaf is created<br>`leaf.size == 1`<br>`leaf.keys == Vector(10)` |

#### Test's Goal: Verify that BTreeLeaf reports correct basic properties

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | isEmpty() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) | The leaf is not empty<br>`leaf.isEmpty == false` |
| BTreeLeaf | size() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) | The leaf has size 3<br>`leaf.size == 3` |
| BTreeLeaf | height() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) | The leaf has height 1<br>`leaf.height == 1` |
| BTreeLeaf | t() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) | The minimum degree is 2<br>`leaf.t == 2`<br>`leaf.minDegree == 2` |
| BTreeLeaf | isLeaf() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) | The node is a leaf<br>`leaf.isLeaf == true` |

#### Test's Goal: Verify that BTreeLeaf isFull works correctly for different minimum degrees

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | isFull() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10), Vector("five", "ten"), 2)<br>maxKeys = 2*2-1 = 3 | The leaf is not full (has 2 keys, max is 3)<br>`leaf.isFull == false` |
| BTreeLeaf | isFull() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>maxKeys = 2*2-1 = 3 | The leaf is full (has 3 keys, max is 3)<br>`leaf.isFull == true` |
| BTreeLeaf | isFull() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(1, 2, 3, 4), Vector("a", "b", "c", "d"), 3)<br>maxKeys = 2*3-1 = 5 | The leaf is not full (has 4 keys, max is 5)<br>`leaf.isFull == false` |
| BTreeLeaf | isFull() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(1, 2, 3, 4, 5), Vector("a", "b", "c", "d", "e"), 3)<br>maxKeys = 2*3-1 = 5 | The leaf is full (has 5 keys, max is 5)<br>`leaf.isFull == true` |

#### Test's Goal: Verify that BTreeLeaf search finds existing keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15, 20), Vector("five", "ten", "fifteen", "twenty"), 3)<br>key = 5 | The search returns the correct value<br>`leaf.search(5) == Some("five")` |
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15, 20), Vector("five", "ten", "fifteen", "twenty"), 3)<br>key = 10 | The search returns the correct value<br>`leaf.search(10) == Some("ten")` |
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15, 20), Vector("five", "ten", "fifteen", "twenty"), 3)<br>key = 15 | The search returns the correct value<br>`leaf.search(15) == Some("fifteen")` |
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15, 20), Vector("five", "ten", "fifteen", "twenty"), 3)<br>key = 20 | The search returns the correct value<br>`leaf.search(20) == Some("twenty")` |

#### Test's Goal: Verify that BTreeLeaf search returns None for non-existing keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 1 | The search returns None for key not in tree<br>`leaf.search(1).isEmpty == true` |
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 7 | The search returns None for key between existing keys<br>`leaf.search(7).isEmpty == true` |
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 12 | The search returns None for key between existing keys<br>`leaf.search(12).isEmpty == true` |
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 100 | The search returns None for key larger than all keys<br>`leaf.search(100).isEmpty == true` |

#### Test's Goal: Verify that BTreeLeaf contains works correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | contains() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 5 | The leaf contains the key<br>`leaf.contains(5) == true` |
| BTreeLeaf | contains() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 10 | The leaf contains the key<br>`leaf.contains(10) == true` |
| BTreeLeaf | contains() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 15 | The leaf contains the key<br>`leaf.contains(15) == true` |
| BTreeLeaf | contains() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 1 | The leaf does not contain the key<br>`leaf.contains(1) == false` |
| BTreeLeaf | contains() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 7 | The leaf does not contain the key<br>`leaf.contains(7) == false` |
| BTreeLeaf | contains() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 20 | The leaf does not contain the key<br>`leaf.contains(20) == false` |

#### Test's Goal: Verify that BTreeLeaf insert adds new key in correct sorted position

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(10, 20), Vector("ten", "twenty"), 2)<br>key = 5<br>value = "five" | The new key is inserted at the beginning<br>`newLeaf.keys == Vector(5, 10, 20)`<br>`newLeaf.values == Vector("five", "ten", "twenty")`<br>`newLeaf.size == 3` |
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 20), Vector("five", "twenty"), 2)<br>key = 10<br>value = "ten" | The new key is inserted in the middle<br>`newLeaf.keys == Vector(5, 10, 20)`<br>`newLeaf.values == Vector("five", "ten", "twenty")` |
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10), Vector("five", "ten"), 2)<br>key = 20<br>value = "twenty" | The new key is inserted at the end<br>`newLeaf.keys == Vector(5, 10, 20)`<br>`newLeaf.values == Vector("five", "ten", "twenty")` |

#### Test's Goal: Verify that BTreeLeaf insert updates existing key (upsert)

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>key = 10<br>value = "TEN_UPDATED" | The existing key's value is updated<br>`newLeaf.keys == Vector(5, 10, 15)`<br>`newLeaf.values == Vector("five", "TEN_UPDATED", "fifteen")`<br>`newLeaf.size == 3` |

#### Test's Goal: Verify that BTreeLeaf insert maintains immutability

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | insert() | leafTree() | original = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2)<br>key = 20<br>value = "twenty" | The original tree remains unchanged after insertion<br>`original.keys == Vector(10)`<br>`original.size == 1`<br>`modified.keys == Vector(10, 20)`<br>`modified.size == 2` |

#### Test's Goal: Verify that BTreeLeaf insert handles multiple sequential insertions correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | insert() | leafTree() | Start with Vector(10)<br>Insert 20, 5, 15 sequentially | All keys are present in sorted order<br>`finalLeaf.keys == Vector(5, 10, 15, 20)`<br>`finalLeaf.values == Vector("five", "ten", "fifteen", "twenty")` |

#### Test's Goal: Verify that BTreeLeaf toString formats correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | toString() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>indent = "" | The string representation is correct<br>`leaf.toString == "Leaf[5->five, 10->ten, 15->fifteen]"` |
| BTreeLeaf | toString() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10), Vector("five", "ten"), 2)<br>indent = "  " | The string representation includes indentation<br>`leaf.toString("  ") == "  Leaf[5->five, 10->ten]"` |
| BTreeLeaf | toString() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(42), Vector("answer"), 2)<br>indent = "" | The string representation works for single element<br>`leaf.toString == "Leaf[42->answer]"` |

#### Test's Goal: Verify that BTreeLeaf validateInvariants works correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | validateInvariants() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2) | The valid leaf passes invariant checks<br>`leaf.validateInvariants == true` |
| BTreeLeaf | validateInvariants() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(10), Vector("ten"), 2) | A single element leaf is valid<br>`leaf.validateInvariants == true` |
| BTreeLeaf | validateInvariants() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(5, 10, 15), Vector("five", "ten", "fifteen"), 2)<br>leaf.isFull == true | A full leaf is valid<br>`leaf.validateInvariants == true` |
| BTreeLeaf | validateInvariants() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(1, 5, 10, 20), Vector("a", "b", "c", "d"), 3) | A leaf with sorted keys is valid<br>`leaf.validateInvariants == true` |

#### Test's Goal: Verify that BTreeLeaf works correctly with String keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[String, Int](Vector("apple", "banana"), Vector(1, 2), 2)<br>key = "cherry"<br>value = 3 | String keys are maintained in sorted order<br>`newLeaf.keys == Vector("apple", "banana", "cherry")`<br>`newLeaf.values == Vector(1, 2, 3)`<br>`newLeaf.validateInvariants == true` |
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[String, Int](Vector("apple", "cherry"), Vector(1, 3), 2)<br>key = "banana"<br>value = 2 | String keys are inserted in the middle correctly<br>`newLeaf.keys == Vector("apple", "banana", "cherry")`<br>`newLeaf.values == Vector(1, 2, 3)` |

#### Test's Goal: Verify that BTreeLeaf works correctly with negative numbers

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | search() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(-10, 0, 10), Vector("minus", "zero", "plus"), 2)<br>keys = -10, 0, 10 | All negative, zero, and positive keys are searchable<br>`leaf.search(-10) == Some("minus")`<br>`leaf.search(0) == Some("zero")`<br>`leaf.search(10) == Some("plus")`<br>`leaf.validateInvariants == true` |
| BTreeLeaf | insert() | leafTree() | leaf = new BTreeLeaf[Int, String](Vector(0, 10), Vector("zero", "ten"), 2)<br>key = -5<br>value = "minus" | Negative numbers are inserted in correct position<br>`newLeaf.keys == Vector(-5, 0, 10)`<br>`newLeaf.values == Vector("minus", "zero", "ten")` |

#### Test's Goal: Verify that BTreeLeaf handles large minimum degree correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeLeaf | constructor | leafTree() | minDegree = 5<br>maxKeys = 2*5-1 = 9<br>keys = Vector(1, 2, ..., 9)<br>values = Vector("val1", ..., "val9") | A leaf with large minDegree handles many elements<br>`leaf.size == 9`<br>`leaf.isFull == true`<br>`leaf.validateInvariants == true`<br>`leaf.search(5) == Some("val5")` |

---

### BTreeNode Tests

#### Test's Goal: Verify that BTreeNode constructor validates parameters correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | constructor | N/A | minDegree = 1<br>children = Vector(child) | An IllegalArgumentException is thrown for minDegree < 2<br>`assertThrows[IllegalArgumentException]` |
| BTreeNode | constructor | N/A | keys = Vector(10, 20)<br>values = Vector("ten")<br>children = Vector(child1, child2) | An IllegalArgumentException is thrown for mismatched keys/values<br>`assertThrows[IllegalArgumentException]` |
| BTreeNode | constructor | N/A | keys = Vector(10)<br>values = Vector("ten")<br>children = Vector(child) | An IllegalArgumentException is thrown for incorrect children count<br>`assertThrows[IllegalArgumentException]`<br>(should have n+1 children for n keys) |
| BTreeNode | constructor | N/A | keys = Vector(10)<br>values = Vector("ten")<br>children = Vector(left, right) | A valid node is created<br>`node.keys == Vector(10)`<br>`node.values == Vector("ten")`<br>`node.children.length == 2` |

#### Test's Goal: Verify that BTreeNode reports correct basic properties

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | isEmpty() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(left, middle, right), 2) | Internal nodes are never empty<br>`node.isEmpty == false` |
| BTreeNode | t() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(left, middle, right), 2) | The minimum degree is correct<br>`node.t == 2`<br>`node.minDegree == 2` |
| BTreeNode | isLeaf() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(left, middle, right), 2) | Internal nodes are not leaves<br>`node.isLeaf == false` |
| BTreeNode | height() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>children height = 1 | Height is 1 plus children's height<br>`node.height == 2` |

#### Test's Goal: Verify that BTreeNode size calculation is correct

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | size() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left has 2 keys<br>right has 2 keys | Size is sum of node keys and all children keys<br>`node.size == 5` (1 + 2 + 2) |

#### Test's Goal: Verify that BTreeNode isFull works correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | isFull() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(c1, c2, c3), 2)<br>maxKeys = 2*2-1 = 3 | The node is not full (has 2 keys, max is 3)<br>`node.isFull == false` |
| BTreeNode | isFull() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20, 30), Vector("ten", "twenty", "thirty"), Vector(c1, c2, c3, c4), 2)<br>maxKeys = 2*2-1 = 3 | The node is full (has 3 keys, max is 3)<br>`node.isFull == true` |

#### Test's Goal: Verify that BTreeNode search finds keys in the node itself

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("TEN", "TWENTY"), Vector(left, middle, right), 2)<br>key = 10 | The key is found in the node<br>`node.search(10) == Some("TEN")` |
| BTreeNode | search() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("TEN", "TWENTY"), Vector(left, middle, right), 2)<br>key = 20 | The key is found in the node<br>`node.search(20) == Some("TWENTY")` |

#### Test's Goal: Verify that BTreeNode search delegates to left child correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(3, 5, 7))<br>keys = 3, 5, 7 | Keys less than node key are found in left child<br>`node.search(3) == Some("three")`<br>`node.search(5) == Some("five")`<br>`node.search(7) == Some("seven")` |

#### Test's Goal: Verify that BTreeNode search delegates to right child correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>right = BTreeLeaf(Vector(15, 17, 19))<br>keys = 15, 17, 19 | Keys greater than node key are found in right child<br>`node.search(15) == Some("fifteen")`<br>`node.search(17) == Some("seventeen")`<br>`node.search(19) == Some("nineteen")` |

#### Test's Goal: Verify that BTreeNode search delegates to middle child correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(left, middle, right), 2)<br>middle = BTreeLeaf(Vector(15))<br>key = 15 | Keys between node keys are found in middle child<br>`node.search(15) == Some("fifteen")` |

#### Test's Goal: Verify that BTreeNode search returns None for non-existing keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5))<br>right = BTreeLeaf(Vector(15))<br>keys = 1, 7, 12, 100 | Non-existing keys return None<br>`node.search(1).isEmpty == true`<br>`node.search(7).isEmpty == true`<br>`node.search(12).isEmpty == true`<br>`node.search(100).isEmpty == true` |

#### Test's Goal: Verify that BTreeNode contains works correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | contains() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5))<br>right = BTreeLeaf(Vector(15))<br>keys = 5, 10, 15 | The node contains keys in itself and children<br>`node.contains(5) == true`<br>`node.contains(10) == true`<br>`node.contains(15) == true` |
| BTreeNode | contains() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>keys = 1, 20 | The node does not contain non-existing keys<br>`node.contains(1) == false`<br>`node.contains(20) == false` |

#### Test's Goal: Verify that BTreeNode search works in multi-level trees

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | 3-level tree:<br>root = BTreeNode(Vector(20), Vector("twenty"), Vector(internalLeft, leaf3), 2)<br>internalLeft = BTreeNode(Vector(10), Vector("ten"), Vector(leaf1, leaf2), 2)<br>leaf1 = BTreeLeaf(Vector(3, 5))<br>leaf2 = BTreeLeaf(Vector(13, 15))<br>leaf3 = BTreeLeaf(Vector(23, 25)) | All keys are searchable in multi-level tree<br>`root.height == 3`<br>`root.search(3) == Some("three")`<br>`root.search(10) == Some("ten")`<br>`root.search(15) == Some("fifteen")`<br>`root.search(20) == Some("twenty")`<br>`root.search(25) == Some("twenty-five")` |

#### Test's Goal: Verify that BTreeNode insert works in non-full leaf child

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5))<br>key = 7<br>value = "seven" | The key is inserted into the appropriate child<br>Left child becomes: Vector(5, 7)<br>`newTree.children(0).keys == Vector(5, 7)` |

#### Test's Goal: Verify that BTreeNode insert updates existing keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5), Vector("five"))<br>key = 5<br>value = "FIVE_UPDATED" | The existing key's value is updated<br>`newTree.children(0).values == Vector("FIVE_UPDATED")` |

#### Test's Goal: Verify that BTreeNode insert maintains immutability

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | original = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5))<br>key = 7<br>value = "seven" | The original tree remains unchanged<br>`original.children(0).keys == Vector(5)`<br>`modified.children(0).keys == Vector(5, 7)` |

#### Test's Goal: Verify that BTreeNode splits full leaf child correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(fullLeaf, rightLeaf), 2)<br>fullLeaf = BTreeLeaf(Vector(5, 7, 9)) (full for t=2)<br>key = 6<br>value = "six" | The full leaf is split, median key promoted<br>`newTree.keys.length == 2`<br>`newTree.keys.contains(7) == true`<br>`newTree.children.length == 3` |

#### Test's Goal: Verify that BTreeNode creates new root when inserting into full root

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | fullNode = new BTreeNode[Int, String](Vector(10, 20, 30), Vector(...), Vector(c1, c2, c3, c4), 2)<br>(full for t=2, max=3 keys)<br>key = 40<br>value = "forty" | A new root is created, tree height increases<br>`newTree.height == fullNode.height + 1`<br>`newTree.isEmpty == false` |

#### Test's Goal: Verify that BTreeNode split promotes median key correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(fullLeaf, rightLeaf), 2)<br>fullLeaf = BTreeLeaf(Vector(5, 7, 9))<br>Insert key = 6<br>Resulting in [5, 6, 7, 9] before split | The median key is promoted to parent<br>After split: left=[5,6], median=7, right=[9]<br>`newTree.keys.contains(7) == true`<br>`newTree.search(7) == Some("seven")` |

#### Test's Goal: Verify that BTreeNode toString formats correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | toString() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5))<br>right = BTreeLeaf(Vector(15)) | The string representation shows node and children<br>`str.contains("Internal[10->ten]") == true`<br>`str.contains("Leaf[5->five]") == true`<br>`str.contains("Leaf[15->fifteen]") == true` |
| BTreeNode | toString() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>indent = "  " | The string representation includes indentation<br>`str.startsWith("  Internal[10->ten]") == true` |

#### Test's Goal: Verify that BTreeNode validateInvariants works for valid trees

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | validateInvariants() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(5))<br>right = BTreeLeaf(Vector(15)) | Valid tree passes invariant checks<br>`node.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode validateInvariants checks sorted keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | validateInvariants() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(c1, c2, c3), 2)<br>Keys are sorted: 10 < 20 | Node with sorted keys is valid<br>`node.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode validateInvariants checks child key ranges

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | validateInvariants() | nodeTree() | node = new BTreeNode[Int, String](Vector(10), Vector("ten"), Vector(left, right), 2)<br>left = BTreeLeaf(Vector(3, 5, 7)) (all < 10)<br>right = BTreeLeaf(Vector(15, 17, 19)) (all > 10) | Node with correct child key ranges is valid<br>`node.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode validateInvariants checks same height for all children

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | validateInvariants() | nodeTree() | node = new BTreeNode[Int, String](Vector(10, 20), Vector("ten", "twenty"), Vector(leaf1, leaf2, leaf3), 2)<br>All children are leaves (height=1) | Node with same-height children is valid<br>`node.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode validateInvariants detects different child heights

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | validateInvariants() | nodeTree() | root = new BTreeNode[Int, String](Vector(20), Vector("twenty"), Vector(internalLeft, leaf3), 2)<br>internalLeft has height=2<br>leaf3 has height=1 | Node with different-height children fails validation<br>`root.validateInvariants == false` |

#### Test's Goal: Verify that BTreeNode handles sequential insertions correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | Start with empty tree (t=2)<br>Insert keys: 10, 20, 5, 6, 12, 30, 7, 17 | All keys are present and tree is valid<br>`tree.contains(k) == true` for all k<br>`tree.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode handles ascending insertions (maintains balance)

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | Start with empty tree (t=2)<br>Insert keys: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 | All keys are present and tree remains valid<br>`tree.contains(k) == true` for k in 1..10<br>`tree.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode handles descending insertions (maintains balance)

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | Start with empty tree (t=2)<br>Insert keys: 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 | All keys are present and tree remains valid<br>`tree.contains(k) == true` for k in 1..10<br>`tree.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode works correctly with String keys

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | search() | nodeTree() | node = new BTreeNode[String, Int](Vector("banana"), Vector(2), Vector(left, right), 2)<br>left = BTreeLeaf(Vector("apple"), Vector(1))<br>right = BTreeLeaf(Vector("cherry"), Vector(3))<br>keys = "apple", "banana", "cherry" | String keys are searchable in sorted order<br>`node.search("apple") == Some(1)`<br>`node.search("banana") == Some(2)`<br>`node.search("cherry") == Some(3)`<br>`node.validateInvariants == true` |
| BTreeNode | insert() | nodeTree() | node = new BTreeNode[String, Int](Vector("banana"), Vector(2), Vector(left, right), 2)<br>key = "apricot"<br>value = 4 | String key is inserted correctly<br>`newTree.contains("apricot") == true`<br>`newTree.search("apricot") == Some(4)` |

#### Test's Goal: Verify that BTreeNode works with large minimum degree

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | constructor | nodeTree() | minDegree = 5<br>children = 5 leaf nodes<br>keys = 4 keys (Vector(10, 20, 30, 40)) | Node with large minDegree is valid<br>`node.minDegree == 5`<br>`node.children.length == 5`<br>`node.keys.length == 4`<br>`node.validateInvariants == true` |

#### Test's Goal: Verify that BTreeNode creates complex multi-level tree correctly

| Class | Method | Scenario | Input Values | Expected Result |
|-------|--------|----------|--------------|-----------------|
| BTreeNode | insert() | nodeTree() | Start with empty tree (t=3)<br>Insert keys 1 to 20 | Tree has multiple levels and is valid<br>`tree.size == 20`<br>`tree.height >= 2`<br>`tree.validateInvariants == true`<br>`tree.contains(k) == true` for k in 1..20<br>`tree.search(k) == Some("val" + k)` for all k |

---

## Test Statistics Summary

| Test Class | Total Tests | Constructor Tests | Property Tests | Search Tests | Insert Tests | Validation Tests | Edge Case Tests |
|------------|-------------|-------------------|----------------|--------------|--------------|------------------|-----------------|
| BTreeEmptySpec | 5 | 1 | 4 | 0 | 0 | 0 | 0 |
| BTreeLeafSpec | 34 | 4 | 5 | 6 | 8 | 4 | 7 |
| BTreeNodeSpec | 48 | 4 | 5 | 11 | 10 | 8 | 10 |
| **Total** | **87** | **9** | **14** | **17** | **18** | **12** | **17** |

---

