# Anagram Cluster Analysis (Java 21 • Parallel Chunk Processing • TDD)

This project implements a robust **Anagram Cluster Analysis** tool using **Java 21**, featuring:

- Efficient **sequential** and **parallel** processing
- Java 21 **Virtual Threads**
- Chunk-based file processing
- Clean modular design
- Thorough **TDD test suite**, including stress tests for parallel execution

The tool reads a text file, extracts alphabetic words, groups them into anagram clusters, and reports:
- Total number of valid clusters (≥ 3 words)
- All clusters sorted by size
- Size of the largest cluster

---

## Features

### ✔ Word Processing
- Reads input file line-by-line  
- Extracts alphabetic-only words  
- Converts to lowercase  
- Ignores punctuation, digits, and symbols  

### ✔ Clustering Logic
- Generates a canonical signature by sorting characters  
  (`listen → eilnst`)  
- Groups all words with identical signatures  
- Uses **LinkedHashSet** for deterministic ordering and duplicate removal  

### ✔ High-Performance Parallel Mode (Java 21)
- Splits input file into **500-line chunks**
- Uses **Virtual Threads** for concurrency
- Uses a **ConcurrentHashMap** to safely accumulate clusters
- Merges results without race conditions
- Validated through extensive stress tests  

### ✔ Output
- Total number of clusters (size ≥ 3)
- Each cluster printed in descending size order
- Largest cluster size

---

## Tech Stack

| Component | Technology |
|----------|-------------|
| JVM | Java 21 |
| Concurrency | Virtual Threads |
| Collections | ConcurrentHashMap, LinkedHashMap, LinkedHashSet |
| Testing | JUnit 5 |
| Build | Maven |

---

## Project Structure

```
src/
 ├── main/java/com/anagram/
 │     ├── AnagramClusterAnalysis.java          # CLI entrypoint
 │     ├── model/ClusterResult.java             # Immutable analysis result
 │     └── service/
 │           ├── WordExtractor.java             # Extracts alphabetic words
 │           ├── SignatureGenerator.java        # Produces sorted-character signatures
 │           ├── ClusterBuilder.java            # Groups words via collectors
 │           └── AnagramClusterService.java     # Sequential + parallel orchestrator
 │
 └── test/java/com/anagram/service/
       ├── WordExtractorTest.java
       ├── SignatureGeneratorTest.java
       ├── ClusterBuilderTest.java
       ├── AnagramClusterServiceIntegrationTest.java
       ├── ParallelStressTest.java
       ├── ParallelSignatureCollisionTest.java
       ├── ParallelNoiseHeavyTest.java
       └── ChunkBoundaryTest.java
```

---

# Test Suite (TDD + Stress Tests)

The project includes a strong test suite verifying correctness, parallel consistency, and stability.

## Unit Tests
| Test | Purpose |
|------|----------|
| `WordExtractorTest` | Ensures correct extraction of lowercase alphabetic words |
| `SignatureGeneratorTest` | Ensures anagram signatures are correct |
| `ClusterBuilderTest` | Ensures grouping logic works in sequential & parallel modes |

## Integration Test
| Test | Purpose |
|------|----------|
| `AnagramClusterServiceIntegrationTest` | Ensures sequential and parallel results match exactly |

## Parallel Stress Tests
| Test | Purpose |
|------|----------|
| `ParallelStressTest` | Validates parallel correctness on **10,000+ lines** |
| `ParallelSignatureCollisionTest` | Ensures no word loss when thousands of collisions occur |
| `ParallelNoiseHeavyTest` | Ensures correctness with heavy noise (large non-anagram data) |
| `ChunkBoundaryTest` | Verifies correctness at chunk boundaries (500-line splitting) |

---

## ▶️ Running the Program

### 1️⃣ Run Tests
```
mvn clean test
```

### 2️⃣ Package the Application
```
mvn package
```

### 3️⃣ Execute the Analyzer
```
java -cp target/final-anagram-java21-1.0-SNAPSHOT.jar com.anagram.AnagramClusterAnalysis <input-file>
```

Example:
```
java -cp target/final-anagram-java21-1.0-SNAPSHOT.jar com.anagram.AnagramClusterAnalysis sample-input.txt
```

---

## Example Input

```
Listen to the Silent breeze.
The VEIL fell as EVIL laughed, VILE echoes rising.
ANGEL voices GLEAN truths LANGE forgotten.
SECURE the site, RESCUE all, RECUSE none.
```

---

## Example Output

```
Total clusters: 4
Cluster 1: [evil, live, veil, vile]
Cluster 2: [listen, silent, enlist]
Cluster 3: [angel, glean, lange]
Cluster 4: [secure, rescue, recuse]
Largest cluster size: 4
```

---

## Extensibility

The design supports easy additions:
- JSON/CSV export  
- CLI flags (`--parallel`, `--chunksize`, etc.)  
- Memory-mapped IO for very large files  
- Distributed clustering (Kafka / Akka Streams)  


