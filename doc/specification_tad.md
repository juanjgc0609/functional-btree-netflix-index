# B-Tree ADT Specification

## Project Information
**Course:** Computation and Discrete Structures II - 2025-2  
**Team:** Eulerian Keys  
**Members:** Juan José Gordillo, Stiven Valencia, Juan Manuel Ramírez

---

## Description

A B-Tree is a data structure that stores sorted and balanced information, allowing search, insertion, and deletion operations in logarithmic time (T(n) = O(log n)). Unlike a binary tree, a B-Tree can contain multiple values (keys) and multiple subtrees. This, along with balancing, causes the tree height to grow slowly.

This specification follows exactly the B-tree definition given in the assignment (Cormen — Section 18.1) and adapts it for an immutable, functional/object-oriented implementation.

---

## ADT B-Tree<K, V>

| ADT B-Tree |
|------------|
| **BTree** = { keys = ⟨keys⟩, values = ⟨values⟩, children = ⟨subtrees⟩, t = ⟨minimum_degree⟩ } |
| **{ inv :** (t ≥ 2) ∧ (∀ N ∈ nodes(tree): let n = \|keys(N)\| ⇒ (isInternal(N) ⇒ \|children(N)\| = n+1) ∧ (isLeaf(N) ⇒ \|children(N)\| = 0) ∧ (∀ i ∈ [0, n-2]: keys(N)[i] < keys(N)[i+1]) ∧ (N ≠ root ⇒ t−1 ≤ \|keys(N)\| ≤ 2t−1) ∧ (N = root ∧ ¬isEmpty ⇒ 1 ≤ \|keys(N)\| ≤ 2t−1) ∧ (isInternal(N) ∧ N ≠ root ⇒ t ≤ \|children(N)\| ≤ 2t) ∧ (isInternal(N) ∧ N = root ∧ \|keys(N)\| ≥ 1 ⇒ \|children(N)\| ≥ 2) ∧ (separationProperty(N))) ∧ (∀ L₁, L₂ ∈ leaves(tree): depth(L₁) = depth(L₂)) **}** |
| **t:** BTree<K,V> → ℕ |
| **isEmpty:** BTree<K,V> → Boolean |
| **size:** BTree<K,V> → ℕ |
| **height:** BTree<K,V> → ℕ |
| **contains:** BTree<K,V> × K → Boolean |
| **search:** BTree<K,V> × K → Option[V] |
| **insert:** BTree<K,V> × K × V → BTree<K,V> |
| **isFull:** BTree<K,V> → Boolean |
| **isLeaf:** BTree<K,V> → Boolean |
| **validateInvariants:** BTree<K,V> → Boolean |
| **toString:** BTree<K,V> × String → String |

---

## Restrictions by Node Type

| Subtype             | Minimum keys | Maximum keys | Minimum children | Maximum children |
|---------------------|--------------|--------------|------------------|------------------|
| Leaf (non-root)     | t − 1        | 2t − 1       | 0                | 0                |
| Internal (non-root) | t − 1        | 2t − 1       | t                | 2t               |
| Root (leaf)         | 1            | 2t − 1       | 0                | 0                |
| Root (internal)     | 1            | 2t − 1       | 2                | 2t               |

---

| t() |
|-----|
| "Returns the minimum degree of the B-tree (t ≥ 2)." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = t ∧ result ∈ ℕ ∧ result ≥ 2 **}** |

| isEmpty() |
|-----------|
| "Determines if the tree is empty." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = (\|keys(tree)\| = 0) ∧ tree' = tree **}** |

| size() |
|--------|
| "Returns the total number of keys stored in the tree." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = ∑(N ∈ nodes(tree)) \|keys(N)\| ∧ result ∈ ℕ ∧ tree' = tree **}** |

| height() |
|----------|
| "Returns the height of the tree (depth of any leaf node)." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = depth(L) where L is any leaf ∧ result ∈ ℕ ∧ (isEmpty(tree) ⇒ result = 0) ∧ tree' = tree **}** |

| contains() |
|------------|
| "Verifies if a key exists in the tree." |
| **{pre:** tree ∈ BTree<K,V> ∧ key ∈ K ∧ ∃ Ordering[K] **}** |
| **{post:** result = (∃ N ∈ nodes(tree): key ∈ keys(N)) ∧ tree' = tree **}** |

| search() |
|----------|
| "Searches for the value associated with a key." |
| **{pre:** tree ∈ BTree<K,V> ∧ key ∈ K ∧ ∃ Ordering[K] **}** |
| **{post:** result ∈ Option[V] ∧ (∃ N ∈ nodes(tree), i ∈ [0, \|keys(N)\|-1]: keys(N)[i] = key ⇒ result = Some(values(N)[i])) ∧ (∀ N ∈ nodes(tree): key ∉ keys(N) ⇒ result = None) ∧ tree' = tree **}** |

| insert() |
|----------|
| "Inserts or updates a key-value pair maintaining B-Tree properties following split-on-the-way-down (Cormen definition)." |
| **{pre:** tree ∈ BTree<K,V> ∧ key ∈ K ∧ value ∈ V ∧ ∃ Ordering[K] ∧ t ≥ 2 **}** |
| **{post:** tree' ∈ BTree<K,V> ∧ tree' ≠ tree ∧ search(tree', key) = Some(value) ∧ (key ∉ keys(tree) ⇒ size(tree') = size(tree) + 1) ∧ (key ∈ keys(tree) ⇒ size(tree') = size(tree)) ∧ height(tree') ∈ {height(tree), height(tree) + 1} ∧ (isFull(tree) ∧ ¬isEmpty(tree) ⇒ height(tree') = height(tree) + 1) ∧ validateInvariants(tree') = true **}** |

| isFull() |
|----------|
| "Checks whether the root node is full (contains 2t−1 keys). For node-level checks in other contexts, apply same definition to that node." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = (\|keys(root)\| = 2t−1) ∧ tree' = tree **}** |

| isLeaf() |
|----------|
| "Checks whether the root is a leaf (has no children). For node-level checks in other contexts, apply same definition to that node." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = (\|children(root)\| = 0) ∧ tree' = tree **}** |

| validateInvariants() |
|----------------------|
| "Verifies global B-tree invariants (structure, node capacities, separation/ranges, and equal leaf depth) following the enunciado's Cormen-based definition." |
| **{pre:** tree ∈ BTree<K,V> **}** |
| **{post:** result = (inv(tree) holds) ∧ tree' = tree **}** |

| toString() |
|------------|
| "Returns a string representation of the tree with optional indentation." |
| **{pre:** tree ∈ BTree<K,V> ∧ indent ∈ String **}** |
| **{post:** result ∈ String ∧ result represents the structure of tree with indentation indent ∧ tree' = tree **}** |

---

## Separation Property

| Separation |
|------------|
| ∀ N ∈ nodes(tree) with keys(N) = [k₁, k₂, ..., kₙ] ∧ children(N) = [c₁, c₂, ..., cₙ₊₁]: |
| ∀ k' ∈ keys(c₁): k' < k₁ |
| ∀ i ∈ [2, n]: ∀ k' ∈ keys(cᵢ): kᵢ₋₁ < k' < kᵢ |
| ∀ k' ∈ keys(cₙ₊₁): kₙ < k' |

---

## Computational Complexity

| Operation          | Complexity     |
|--------------------|----------------|
| t                  | Θ(1)           |
| isEmpty            | Θ(1)           |
| size               | Θ(1)*          |
| height             | Θ(1)*          |
| isFull             | Θ(1)           |
| isLeaf             | Θ(1)           |
| validateInvariants | Θ(n)           |
| search             | O(t · log_t n) |
| insert             | O(t · log_t n) |
| contains           | O(t · log_t n) |
| toString           | Θ(n)           |

---

## References

[1] Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. *Introduction to Algorithms* (3rd ed.). MIT Press. Chapter 18.