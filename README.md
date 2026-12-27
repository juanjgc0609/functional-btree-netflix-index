# Functional B-Tree Project

## Team Members - Equipo Eulerian Keys
- **Juan José Gordillo**
- **Stiven Valencia**
- **Juan Manuel Ramírez**
---

## Project Description

This project implements an **immutable B-Tree (B-Tree)** in Scala, following the principles of **pure functional programming**.

The objective is to design and test the Abstract Data Type (**TAD IBTree**) that supports recursive search and insertion operations, ensuring immutability and balance according to the formal definition of a B-Tree from *Cormen et al.*

The project also includes:
- Generation of **numeric and textual keys** using number theory and lightweight cryptographic functions.
- Experimental evaluation of **insertion and search times** on two tree instances (numeric and textual).
- Comparison between **empirical results** and theoretical complexity *O(log n)*.
- Documentation and UML diagrams included in the `/doc` folder.

---

## Progress Indicator - Indicador de Avance

**Current Progress: 100.00%**
```
Avance = (Completed Points / Total Points) × 100
       = (100 / 100) × 100 = 100.00%
```


### Feature Breakdown (100 points total)

| # | Feature | Points | Status       | Completed |
|---|---------|--------|--------------|-----------|
| **1. ANALYSIS AND DESIGN (10 pts)** |
| 1.1 | B-Tree ADT Specification | 3 | ✅ Completed  | 3/3       |
| 1.2 | Complete UML Class Diagram | 3 |  ✅ Completed     | 3/3       |
| 1.3 | Test Case Design (MD format) | 4 | ✅ Completed  | 4/4       |
| **2. B-TREE BASE STRUCTURE (15 pts)** |
| 2.1 | Complete IBTree trait | 2 | ✅ Completed  | 2/2       |
| 2.2 | Classes for nodes (Empty, Leaf, Node) | 4 | ✅ Completed  | 4/4       |
| 2.3 | Parameter t (minimum degree) handling | 2 | ✅ Completed  | 2/2       |
| 2.4 | Auxiliary methods (isEmpty, size, height) | 4 | ✅ Completed  | 4/4       |
| 2.5 | Invariants and structure validation | 3 | ✅ Completed  | 3/3       |
| **3. SEARCH OPERATION (8 pts)** |
| 3.1 | Search in empty tree | 1 | ✅ Completed  | 1/1       |
| 3.2 | Search in leaf node | 2 | ✅ Completed  | 2/2       |
| 3.3 | Recursive search in internal nodes | 3 | ✅ Completed  | 3/3       |
| 3.4 | Contains auxiliary method | 1 | ✅ Completed  | 1/1       |
| 3.5 | Edge case handling | 1 | ✅ Completed  | 1/1       |
| **4. INSERTION OPERATION (18 pts)** |
| 4.1 | Insertion in empty tree | 2 | ✅ Completed  | 2/2       |
| 4.2 | Insertion in non-full leaf | 3 | ✅ Completed  | 3/3       |
| 4.3 | Full node detection | 2 | ✅ Completed  | 2/2       |
| 4.4 | Split operation (node division) | 4 | ✅ Completed  | 4/4       |
| 4.5 | Root split (height increment) | 3 | ✅ Completed  | 3/3       |
| 4.6 | Preventive split (split-on-the-way-down) | 3 | ✅ Completed  | 3/3       |
| 4.7 | Immutability verification | 1 | ✅ Completed  | 1/1       |
| **5. KEY GENERATION (10 pts)** |
| 5.1 | Hash function for numeric keys | 3 | ✅ Completed  | 3/3       |
| 5.2 | Cipher/checksum algorithm for text | 4 | ✅ Completed  | 4/4       |
| 5.3 | Key uniqueness validation | 2 | ✅ Completed  | 2/2       |
| 5.4 | Algorithm documentation | 1 | ✅ Completed  | 1/1       |
| **6. DATASET HANDLING (8 pts)** |
| 6.1 | CSV reader class (Netflix) | 2 | ✅ Completed  | 2/2       |
| 6.2 | Data parsing and validation | 2 | ✅ Completed  | 2/2       |
| 6.3 | Bulk loading in B-Tree (numeric keys) | 2 | ✅ Completed  | 2/2       |
| 6.4 | Bulk loading in B-Tree (textual keys) | 2 | ✅ Completed  | 2/2       |
| **7. TESTING (12 pts)** |
| 7.1 | Unit tests for search | 2 | ✅ Completed  | 2/2       |
| 7.2 | Unit tests for insertion | 3 | ✅ Completed  | 3/3       |
| 7.3 | Unit tests for split | 2 | ✅ Completed  | 2/2       |
| 7.4 | Integration tests with dataset | 3 | ✅ Completed    | 3/3       |
| 7.5 | Immutability tests | 1 | ✅ Completed  | 1/1       |
| 7.6 | Minimum 80% coverage | 1 | ✅ Completed  | 1/1       |
| **8. EXPERIMENTAL ANALYSIS (10 pts)** |
| 8.1 | Insertion time measurement | 2 | ✅ Completed   | 2/2       |
| 8.2 | Search time measurement | 2 | ✅ Completed    | 2/2       |
| 8.3 | Comparative graphs generation | 2 | ✅ Completed   | 2/2       |
| 8.4 | Analysis vs theoretical O(log n) complexity | 2 | ✅ Completed    | 2/2       |
| 8.5 | Comparison numeric vs textual keys | 2 | ✅ Completed   | 2/2       |
| **9. DOCUMENTATION AND PRESENTATION (9 pts)** |
| 9.1 | Experimental results report | 3 | ✅ Completed   | 3/3       |
| 9.2 | Complete README with instructions | 2 | ✅ Completed  | 2/2       |
| 9.3 | Code documentation (Scaladoc) | 2 | ✅ Completed   | 2/2       |
| 9.4 | 10-minute presentation preparation | 2 | ✅ Completed   | 2/2       |

---

## Folder Structure
```
functional-btree-project/
├── src/
│   ├── main/
│   │   └── scala/
│   │       ├── btree/
│   │       │   ├── IBTree.scala          ✅ Completed
│   │       │   ├── BTreeEmpty.scala      ✅ Completed
│   │       │   ├── BTreeLeaf.scala       ✅ Completed
│   │       │   └── BTreeNode.scala       ✅ Completed
│   │       ├── keygen/
│   │       │   └── KeyGenerator.scala    ✅ Completed
│   │       ├── dataset/
│   │       │   ├── NetflixShow.scala     ✅ Completed
│   │       │   ├── NetflixLoader.scala   ✅ Completed
│   │       │   └── BTreeIndexer.scala    ✅ Completed
│   │       └── experiments/
│   │           └── BenchmarkRunner.scala ✅ Completed
│   └── test/
│       └── scala/
│           └── btree/
│               ├── BTreeEmptySpec.scala  ✅ Completed (77 tests total)
│               ├── BTreeLeafSpec.scala   ✅ Completed
│               └── BTreeNodeSpec.scala   ✅ Completed
├── doc/
│   ├── tad-specification.md              ✅ Completed
│   ├── test-design.md                    ✅ Completed
│   ├── uml-diagram.jpeg                  ✅ Completed
│   └── experimental-report.md            ✅ Completed
├── data/
│   └── netflix_titles.csv                ✅ Completed
├── results/
│   └── graphs/                           ✅ Completed
├── .gitignore                            ✅ Completed
├── build.sbt                             ✅ Completed
└── README.md                             ✅ Completed
```

---
## Dataset Information

The dataset `netflix_titles.csv` used in this project must be downloaded from [Kaggle](https://www.kaggle.com/datasets/shivamb/netflix-shows) and placed inside the `/data` folder before running the experiments.

**File path:** `data/netflix_titles.csv`

**Dataset fields:**
- `show_id`: Unique identifier (used for numeric keys with Knuth hashing)
- `type`: Movie or TV Show
- `title`: Title of the content (used for textual keys with polynomial hashing)
- `director`: Director name
- `cast`: Cast members
- `country`: Country of production
- `date_added`: Date added to Netflix
- `release_year`: Year of release
- `rating`: Content rating
- `duration`: Duration
- `listed_in`: Categories
- `description`: Synopsis

---

## System Requirements - Requisitos del Sistema

- **Scala**: 3.x
- **SBT**: 1.9.x or higher
- **JDK**: 11 or higher
- **Libraries** (dependencies in `build.sbt`):
  - ScalaTest 3.2.x (testing framework)
  - Scala CSV (CSV parsing) - TBD
  - (Additional libraries TBD for benchmarking and visualization)


## Development Methodology - Metodología TDD

This project follows **Test-Driven Development (TDD)**:

1. ✍️ **Write a test** (that fails initially)
2. ✅ **Implement minimal code** to pass the test
3. 🔄 **Refactor** while keeping tests green

**Commit goal:** Minimum 10 commits distributed evenly over time.

---

## Development Timeline - Cronograma de Desarrollo

### Phase 1: Analysis & Design ✅ (Partial - 30%)
- ✅ Complete TAD specification
- ✅ Design UML diagram
- ✅ Define test cases

### Phase 2: Core Implementation ✅ (Complete - 100%)
- ✅ B-Tree base structure (3 classes)
- ✅ Search operation (recursive)
- ✅ Insertion operation (complete)
- ✅ Split-on-the-way-down strategy
- ✅ Immutability guaranteed
- ✅ Full invariants validation

### Phase 3: Key Generation ✅ (Complete - 100%)
- ✅ Knuth's multiplicative hashing (numeric keys)
- ✅ Horner's polynomial hash (textual keys)
- ✅ Key validation utilities
- ✅ Algorithm documentation

### Phase 4: Testing ✅ (Complete - 100%)
- ✅ Unit tests for Empty, Leaf, Node (77 tests)
- ✅ Integration tests (multi-level trees)
- ✅ Edge cases coverage
- ✅ Immutability verification tests
- ✅ 100% test pass rate

### Phase 5: Dataset Integration ✅ (Complete - 100%)
- ✅ Netflix CSV reader implementation
- ✅ Data parsing and validation
- ✅ Dual indexing (numeric/textual)
- ✅ Bulk loading optimization

### Phase 6: Experimentation ✅ (Complete - 100%)
- ✅ Performance measurements (insertion/search)
- ✅ Graph generation (time vs size)
- ✅ Comparative analysis (numeric vs textual)
- ✅ Theoretical O(log n) validation

### Phase 7: Documentation & Presentation ✅ (Complete - 100%)
- ✅ Complete README
- ✅ UML class diagram
- ✅ Test design document
- ✅ Experimental report
- ✅ 10-minute English presentation

---

============================================================
Netflix Dataset Load Summary
============================================================
File: data/netflix_titles.csv
Total: 8807 | Valid: 8807 | Invalid: 0
============================================================

Dataset Validation Report
============================================================
All IDs unique
All titles present
Years: 1925 - 2021
Content types:
  - Movie: 6131 (69.60%)
  - TV Show: 2676 (30.40%)
============================================================

---

## Complexity Analysis - Análisis de Complejidad

| Operation | Complexity | Details |
|-----------|------------|---------|
| **Search** | `O(t * log_t(n))` ≈ `O(log n)` | Traversal through height h = log_t(n) |
| **Insert** | `O(t * log_t(n))` ≈ `O(log n)` | Search + split (if needed) |
| **Split** | `O(t)` | Copy t keys and t+1 children |
| **Height** | `h ≤ log_t((n+1)/2)` | Tree always balanced |

**Where:**
- `n` = total number of keys
- `t` = minimum degree (configured at construction)
- `h` = tree height

## License

This project is for **academic use only**, developed as part of the *Computación y Estructuras Discretas II – 2025-2* course at Universidad Icesi.

---

## Contributors

**Team Eulerian Keys** - Universidad Icesi  
Course: Computation and Discrete Structures II - 2025-2