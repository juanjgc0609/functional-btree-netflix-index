package dataset

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import btree._
import keygen.KeyGenerator
import scala.util.{Try, Success, Failure}
import java.io.{File, PrintWriter}
import java.nio.file.{Files, Paths}


class IntegrationSpec extends AnyFunSuite with Matchers:

  def createTempCSV(filename: String, content: String): File =
    val tempFile = new File(System.getProperty("java.io.tmpdir"), filename)
    val writer = new PrintWriter(tempFile)
    try {
      writer.write(content)
    } finally {
      writer.close()
    }
    tempFile.deleteOnExit()
    tempFile

  val csvHeader = "show_id,type,title,director,cast,country,date_added,release_year,rating,duration,listed_in,description"

  def sampleCSVData: String =
    s"""$csvHeader
s1,Movie,The Matrix,Wachowski Brothers,Keanu Reeves,USA,January 1 2020,1999,R,136min,Action,A computer hacker learns about reality.
s2,TV Show,Breaking Bad,Vince Gilligan,Bryan Cranston,USA,January 2 2020,2008,TV-MA,5 Seasons,Drama,A chemistry teacher turns to crime.
s3,Movie,Inception,Christopher Nolan,Leonardo DiCaprio,USA,January 3 2020,2010,PG-13,148min,Sci-Fi,A thief enters dreams to steal secrets.
s4,Movie,The Dark Knight,Christopher Nolan,Christian Bale,USA,January 4 2020,2008,PG-13,152min,Action,Batman fights the Joker.
s5,TV Show,Stranger Things,The Duffer Brothers,Millie Bobby Brown,USA,January 5 2020,2016,TV-14,4 Seasons,Sci-Fi,Kids investigate supernatural events."""

  def largeCSVData(rows: Int): String =
    val sb = new StringBuilder(csvHeader + "\n")
    for (i <- 1 to rows) {
      sb.append(s"s$i,Movie,Movie Title $i,Director $i,Actor $i,USA,January $i 2020,${2000 + (i % 20)},PG,${90 + i}min,Drama,Description $i\n")
    }
    sb.toString


  test("NetflixLoader should successfully load valid CSV file") {
    val tempFile = createTempCSV("valid_netflix.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    val result = loader.load()

    result shouldBe a[Success[_]]
    result.get.length shouldBe 5

    val (total, valid, invalid) = loader.statistics
    total shouldBe 5
    valid shouldBe 5
    invalid shouldBe 0
  }

  test("NetflixLoader should handle file not found") {
    val loader = new NetflixLoader("/nonexistent/file.csv")
    val result = loader.load()

    result shouldBe a[Failure[_]]
  }

  test("NetflixLoader should handle empty CSV file") {
    val tempFile = createTempCSV("empty.csv", "")
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    val result = loader.load()

    result shouldBe a[Failure[_]]
  }

  test("NetflixLoader should handle CSV with only header") {
    val tempFile = createTempCSV("header_only.csv", csvHeader)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    val result = loader.load()

    result shouldBe a[Success[_]]
    result.get.length shouldBe 0
  }

  test("NetflixLoader should handle malformed CSV rows") {
    val malformedData = s"""$csvHeader
s1,Movie,Title,Director,Cast,Country,Date,2020,Rating,Duration,Genre,Description
s2,Movie,Title2
s3,Movie,Title3,Director3,Cast3,Country3,Date3,InvalidYear,Rating3,Duration3,Genre3,Description3"""

    val tempFile = createTempCSV("malformed.csv", malformedData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    val result = loader.load()

    result shouldBe a[Success[_]]
    val shows = result.get

    shows.length should be <= 1

    val (total, valid, invalid) = loader.statistics
    invalid should be > 0
  }

  test("NetflixLoader should handle CSV with quoted fields containing commas") {
    val quotedData = s"""$csvHeader
s1,Movie,"Title, with comma",Director,"Cast1, Cast2",USA,January 1 2020,2020,PG,"90min, extended",Drama,Description"""

    val tempFile = createTempCSV("quoted.csv", quotedData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    val result = loader.load()

    result shouldBe a[Success[_]]
    val shows = result.get
    shows.length shouldBe 1
    shows.head.title shouldBe "Title, with comma"
  }


  test("Should load CSV and build numeric index successfully") {
    val tempFile = createTempCSV("test_numeric.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildNumericIndex(shows, minDegree = 3)

        result.stats.totalShows shouldBe 5
        result.stats.uniqueKeys should be <= 5
        result.tree.size should be > 0

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should load CSV and build textual index successfully") {
    val tempFile = createTempCSV("test_textual.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildTextualIndex(shows, minDegree = 3)

        result.stats.totalShows shouldBe 5
        result.stats.uniqueKeys should be <= 5
        result.tree.size should be > 0

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should load CSV and build combined index successfully") {
    val tempFile = createTempCSV("test_combined.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildCombinedIndex(shows, minDegree = 3)

        result.stats.totalShows shouldBe 5
        result.stats.uniqueKeys should be <= 5
        result.tree.size should be > 0

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }


  test("Should search and retrieve shows from numeric index") {
    val tempFile = createTempCSV("search_numeric.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildNumericIndex(shows, minDegree = 3)

        val testShow = shows.head
        val key = KeyGenerator.knuthHash(testShow.showId)

        result.tree.search(key) shouldBe defined

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should search and retrieve shows from textual index") {
    val tempFile = createTempCSV("search_textual.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildTextualIndex(shows, minDegree = 3)

        val testShow = shows.head
        val key = KeyGenerator.polyHash(testShow.title)

        result.tree.search(key) shouldBe defined

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should search and retrieve shows from combined index") {
    val tempFile = createTempCSV("search_combined.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildCombinedIndex(shows, minDegree = 3)

        val testShow = shows.head
        val maxShowNum = shows.map(s => KeyGenerator.extractShowNum(s.showId)).max
        val key = KeyGenerator.combinedKey(testShow.title, testShow.showId, maxShowNum).toLong

        result.tree.search(key) shouldBe defined

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should return None for non-existent keys in all indexes") {
    val tempFile = createTempCSV("search_missing.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val numericResult = BTreeIndexer.buildNumericIndex(shows, minDegree = 3)
        val textualResult = BTreeIndexer.buildTextualIndex(shows, minDegree = 3)
        val combinedResult = BTreeIndexer.buildCombinedIndex(shows, minDegree = 3)

        val fakeKey = 999999999L

        numericResult.tree.search(fakeKey) shouldBe None
        textualResult.tree.search(fakeKey) shouldBe None
        combinedResult.tree.search(fakeKey) shouldBe None

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }


  test("Should handle large dataset (100 shows) with all three index types") {
    val tempFile = createTempCSV("large_dataset.csv", largeCSVData(100))
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        shows.length shouldBe 100

        val numericResult = BTreeIndexer.buildNumericIndex(shows, minDegree = 5)
        val textualResult = BTreeIndexer.buildTextualIndex(shows, minDegree = 5)
        val combinedResult = BTreeIndexer.buildCombinedIndex(shows, minDegree = 5)

        BTreeIndexer.validateIndex(numericResult) shouldBe true
        BTreeIndexer.validateIndex(textualResult) shouldBe true
        BTreeIndexer.validateIndex(combinedResult) shouldBe true

        numericResult.stats.totalShows shouldBe 100
        textualResult.stats.totalShows shouldBe 100
        combinedResult.stats.totalShows shouldBe 100

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should handle large dataset (500 shows) efficiently") {
    val tempFile = createTempCSV("very_large_dataset.csv", largeCSVData(500))
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        shows.length shouldBe 500

        val startTime = System.nanoTime()
        val result = BTreeIndexer.buildCombinedIndex(shows, minDegree = 10)
        val elapsedSeconds = (System.nanoTime() - startTime) / 1_000_000_000.0

        result.stats.totalShows shouldBe 500
        result.tree.size should be > 0

        elapsedSeconds should be < 5.0

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should maintain data integrity through load-index-search cycle") {
    val tempFile = createTempCSV("integrity_test.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildNumericIndex(shows, minDegree = 3)

        shows.foreach { originalShow =>
          val key = KeyGenerator.knuthHash(originalShow.showId)
          result.tree.search(key) match {
            case Some(retrievedShow) =>
              retrievedShow.showId shouldBe originalShow.showId
              retrievedShow.title shouldBe originalShow.title
              retrievedShow.releaseYear shouldBe originalShow.releaseYear
            case None =>
              if !result.keyMap.contains(key) then
                fail(s"Show ${originalShow.showId} not found in index")
          }
        }

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should detect duplicate show IDs correctly") {
    val duplicateData = s"""$csvHeader
s1,Movie,Title1,Director1,Cast1,USA,January 1 2020,2020,PG,90min,Drama,Desc1
s1,Movie,Title2,Director2,Cast2,USA,January 2 2020,2021,PG,95min,Drama,Desc2
s2,Movie,Title3,Director3,Cast3,USA,January 3 2020,2022,PG,100min,Drama,Desc3"""

    val tempFile = createTempCSV("duplicates.csv", duplicateData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        shows.length shouldBe 3

        val result = BTreeIndexer.buildNumericIndex(shows, minDegree = 2)

        result.stats.collisions shouldBe 1
        result.stats.uniqueKeys shouldBe 2

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("KeyGenerator should produce consistent keys for same inputs") {
    val tempFile = createTempCSV("consistency_test.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val show = shows.head

        val key1 = KeyGenerator.knuthHash(show.showId)
        val key2 = KeyGenerator.knuthHash(show.showId)
        val key3 = KeyGenerator.polyHash(show.title)
        val key4 = KeyGenerator.polyHash(show.title)

        key1 shouldBe key2
        key3 shouldBe key4

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("KeyGenerator should produce different keys for different shows") {
    val tempFile = createTempCSV("uniqueness_test.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val numericKeys = shows.map(s => KeyGenerator.knuthHash(s.showId)).distinct
        val textualKeys = shows.map(s => KeyGenerator.polyHash(s.title)).distinct

        numericKeys.length should be > 1
        textualKeys.length should be > 1

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }



  test("Should compare performance of all three index types") {
    val tempFile = createTempCSV("comparison_test.csv", largeCSVData(50))
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val numericResult = BTreeIndexer.buildNumericIndex(shows, minDegree = 3)
        val textualResult = BTreeIndexer.buildTextualIndex(shows, minDegree = 3)
        val combinedResult = BTreeIndexer.buildCombinedIndex(shows, minDegree = 3)

        numericResult.stats.totalShows shouldBe 50
        textualResult.stats.totalShows shouldBe 50
        combinedResult.stats.totalShows shouldBe 50

        numericResult.stats.insertionTimeMs should be > 0.0
        textualResult.stats.insertionTimeMs should be > 0.0
        combinedResult.stats.insertionTimeMs should be > 0.0

        BTreeIndexer.validateIndex(numericResult) shouldBe true
        BTreeIndexer.validateIndex(textualResult) shouldBe true
        BTreeIndexer.validateIndex(combinedResult) shouldBe true

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }


  test("Should handle shows with minimal valid data") {
    val minimalData = s"""$csvHeader
s1,Movie,Title,,,,,2020,,,,"""

    val tempFile = createTempCSV("minimal.csv", minimalData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        if shows.nonEmpty then
          val result = BTreeIndexer.buildNumericIndex(shows, minDegree = 2)
          result.stats.totalShows should be >= 0
          result.tree.size should be > 0
        else
          succeed

      case Failure(_) =>
        succeed
    }
  }

  test("Should handle special characters in titles across full workflow") {
    val specialData = s"""$csvHeader
s1,Movie,Café: The Movie™,Director,Cast,USA,January 1 2020,2020,PG,90min,Drama,Description
s2,Movie,Москва & 日本,Director,Cast,USA,January 2 2020,2021,PG,95min,Drama,Description"""

    val tempFile = createTempCSV("special_chars.csv", specialData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val result = BTreeIndexer.buildTextualIndex(shows, minDegree = 2)

        result.stats.totalShows shouldBe 2
        result.tree.size should be > 0

        shows.foreach { show =>
          val key = KeyGenerator.polyHash(show.title)
          if result.keyMap.contains(key) then
            result.tree.search(key) shouldBe defined
        }

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }


  test("Should validate dataset after loading") {
    val tempFile = createTempCSV("validation_test.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val report = loader.validateDataset(shows)

        report should include("Dataset Validation Report")
        report should include("unique")

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }

  test("Should track statistics throughout loading process") {
    val tempFile = createTempCSV("stats_test.csv", sampleCSVData)
    val loader = new NetflixLoader(tempFile.getAbsolutePath)

    loader.load() match {
      case Success(shows) =>
        val (total, valid, invalid) = loader.statistics

        total shouldBe 5
        valid shouldBe 5
        invalid shouldBe 0
        valid + invalid shouldBe total

      case Failure(ex) =>
        fail(s"Failed to load CSV: ${ex.getMessage}")
    }
  }