# Immutable B-Tree in Scala

Purely functional B-tree, following the definition in Cormen et al., used to index the Netflix titles dataset by numeric and textual keys and to measure insertion and search times against the theoretical O(log n).

Integrative task 2 of Computación y Estructuras Discretas II, Universidad Icesi, 2025-2.

**Team Eulerian Keys:** Juan José Gordillo, Stiven Valencia, Juan Manuel Ramírez.

## What it does

- `IBTree[K, V]` with three immutable cases: `BTreeEmpty`, `BTreeLeaf` and `BTreeNode`. Every insertion returns a new tree and leaves the previous one unchanged.
- Search and insertion with preventive splits on the way down (split-on-the-way-down), including root splits. Inserting an existing key updates its value.
- `validateInvariants` checks key counts per node, sorted keys, the separator property between children and equal leaf depth.
- Key generation: Knuth multiplicative hashing for `show_id` and a polynomial (Horner) hash for titles.
- `NetflixLoader` reads and validates the CSV, and `BTreeIndexer` builds the numeric and textual indexes.
- `BenchmarkRunner` measures insertion and search times for several sizes and draws the charts in `results/graphs`.

## Requirements

JDK 17 or later and sbt 1.11. Dependencies (ScalaTest) are downloaded by sbt.

## Run

```bash
sbt test
```

135 tests: unit tests for each node type, dataset tests with a small sample in `src/test/resources`, and randomized tests that compare the tree with a `Map` for minimum degrees 2 to 5, check every invariant and the height bound h <= log_t((n + 1) / 2), and check that older versions of the tree never change.

To reproduce the experiments, download `netflix_titles.csv` from [Kaggle](https://www.kaggle.com/datasets/shivamb/netflix-shows) into `data/` (it is not included in the repository) and run:

```bash
sbt "runMain experiments.BenchmarkRunner --sizes=500,1000,2000,4000 --search-trials=2000 --t=3"
```

Without the CSV the runner generates synthetic Netflix-like rows. Results go to `results/experiments/performance.csv` and the charts to `results/graphs/`. Options: `--dataset=<path>`, `--sizes=<n1,n2,...>`, `--search-trials=<n>`, `--t=<minimum degree>`.

## Structure

| Path | Contents |
|---|---|
| `src/main/scala/btree` | ADT and the empty, leaf and internal node classes |
| `src/main/scala/keygen` | Numeric and textual key generation |
| `src/main/scala/dataset` | CSV loader, show model and indexer |
| `src/main/scala/experiments` | Benchmark runner and chart generator |
| `src/test` | ScalaTest suites and the dataset sample |
| `doc` | ADT specification, test design, class diagram (PDF and Visual Paradigm), report and experimental report |
| `results` | Reference measurements and charts |

## Complexity

| Operation | Cost | Notes |
|---|---|---|
| Search | O(t log_t n) | Binary search inside each node along one root-to-leaf path |
| Insert | O(t log_t n) | One path down, with at most one split per level |
| Split | O(t) | Copies t - 1 keys and t children to each half |
| Height | h <= log_t((n + 1) / 2) edges | The tree is always balanced |

Here n is the number of keys and t the minimum degree. The measured times and the comparison with O(log n) are in `doc/experimental-report.md`.

## License

Academic work for the course Computación y Estructuras Discretas II, Universidad Icesi.
