package experiments

import dataset.{BTreeIndexer, NetflixLoader, NetflixShow}
import java.nio.file.{Files, Paths}
import java.nio.charset.StandardCharsets
import scala.util.{Random, Try}
import scala.collection.mutable.ListBuffer
import scala.jdk.CollectionConverters.*

object BenchmarkRunner:

  case class ExperimentConfig(
      minDegree: Int = 3,
      sampleSizes: List[Int] = List(500, 1000, 2000, 4000, 8000),
      searchTrials: Int = 500,
      datasetPath: Option[String] = None
  )

  case class Measurement(
      size: Int,
      indexType: String,
      insertionMs: Double,
      searchMs: Double,
      height: Int
  )

  private val defaultDataPath = "data/netflix_titles.csv"

  @main def run(): Unit =
    main(Array.empty)

  def main(args: Array[String]): Unit =
    val config = parseArgs(args)
    val rawShows = loadShows(config)
    val maxSize = config.sampleSizes.maxOption.getOrElse(rawShows.length)
    val shows = ensureEnoughShows(rawShows, maxSize)

    val measurements = runBenchmarks(shows, config)
    val csvPath = writeCsv(measurements)
    val charts = GraphGenerator.generateAll(measurements)

    println(s"Benchmark data stored at ${csvPath.toAbsolutePath}")
    charts.foreach { case (label, path) => println(s"Chart '$label' saved to ${path.toAbsolutePath}") }

  private def parseArgs(args: Array[String]): ExperimentConfig =
    val datasetArg = args.find(_.startsWith("--dataset=")).map(_.split('=')(1))
    val sizesArg = args.find(_.startsWith("--sizes=")).map(_.split('=')(1))
    val trialsArg = args.find(_.startsWith("--search-trials=")).map(_.split('=')(1))
    val degreeArg = args.find(_.startsWith("--t=")).map(_.split('=')(1))

    val explicitPath = datasetArg.orElse(defaultDatasetIfAvailable)
    val sampleSizes = sizesArg.map(parseSizes).getOrElse(ExperimentConfig().sampleSizes)
    val trials = trialsArg.flatMap(s => Try(s.toInt).toOption).getOrElse(ExperimentConfig().searchTrials)
    val t = degreeArg.flatMap(s => Try(s.toInt).toOption).getOrElse(ExperimentConfig().minDegree)

    ExperimentConfig(minDegree = t, sampleSizes = sampleSizes, searchTrials = trials, datasetPath = explicitPath)

  private def defaultDatasetIfAvailable: Option[String] =
    val path = Paths.get(defaultDataPath)
    if Files.exists(path) then Some(path.toString) else None

  private def parseSizes(raw: String): List[Int] =
    raw.split(',').flatMap(s => Try(s.trim.toInt).toOption).filter(_ > 0).toList match
      case Nil => ExperimentConfig().sampleSizes
      case xs  => xs

  private def loadShows(config: ExperimentConfig): List[NetflixShow] =
    config.datasetPath match
      case Some(path) =>
        val loader = new NetflixLoader(path)
        loader.load().getOrElse {
          println(s"[warn] Unable to load dataset at $path, falling back to synthetic data")
          SyntheticDataGenerator.generate(5000)
        }
      case None =>
        println("[info] Dataset not found, generating synthetic Netflix shows")
        SyntheticDataGenerator.generate(5000)

  private def ensureEnoughShows(shows: List[NetflixShow], target: Int): List[NetflixShow] =
    if shows.length >= target then shows
    else shows ++ SyntheticDataGenerator.generate(target - shows.length, offset = shows.length + 1)

  private def runBenchmarks(shows: List[NetflixShow], config: ExperimentConfig): List[Measurement] =
    val sortedSizes = config.sampleSizes.sorted
    val data = ListBuffer.empty[Measurement]
    sortedSizes.foreach { size =>
      val subset = shows.take(size)
      if subset.nonEmpty then
        val numeric = measureIndex("numeric", subset, config, BTreeIndexer.buildNumericIndex)
        val textual = measureIndex("textual", subset, config, BTreeIndexer.buildTextualIndex)
        data += numeric
        data += textual
    }
    data.toList

  private def measureIndex(
      label: String,
      subset: List[NetflixShow],
      config: ExperimentConfig,
      builder: (List[NetflixShow], Int) => BTreeIndexer.IndexResult[Long]
  ): Measurement =
    val numRuns = 7 // Más mediciones para mejor estabilidad
    
    // Warm-up extenso: calentar la JVM muy bien
    val warmupSize = math.min(400, subset.length)
    (1 to 5).foreach(_ => builder(subset.take(warmupSize), config.minDegree))
    
    // Forzar GC múltiples veces
    (1 to 3).foreach { _ =>
      System.gc()
      Thread.sleep(50)
    }
    
    // Medición real: 7 ejecuciones
    val results = (1 to numRuns).map { i =>
      if i > 1 then
        System.gc()
        Thread.sleep(30)
      builder(subset, config.minDegree)
    }
    
    // Descartar los 2 extremos y promediar los 3 del medio
    val sortedResults = results.sortBy(_.stats.insertionTimeMs)
    val middleResults = sortedResults.slice(2, 5)
    val avgTime = middleResults.map(_.stats.insertionTimeMs).sum / middleResults.length
    val medianResult = sortedResults(3)
    
    val searchMs = measureSearch(medianResult, config.searchTrials)
    Measurement(
      size = subset.length,
      indexType = label,
      insertionMs = avgTime,
      searchMs = searchMs,
      height = medianResult.stats.treeHeight
    )

  private def measureSearch(result: BTreeIndexer.IndexResult[Long], trials: Int): Double =
    val rand = new Random(42L)
    val keys = result.keyMap.keys.toVector
    if keys.isEmpty then return 0.0
    
    // Generar consultas de antemano (50% existentes, 50% aleatorias)
    val queries = (0 until trials).map { idx =>
      if idx % 2 == 0 then keys(rand.nextInt(keys.length))
      else rand.nextLong()
    }.toVector
    
    // Warm-up extenso: ejecutar múltiples veces
    (1 to 5).foreach { _ =>
      (0 until math.min(300, trials)).foreach(i => result.tree.search(queries(i)))
    }
    
    // Forzar GC
    (1 to 2).foreach { _ =>
      System.gc()
      Thread.sleep(50)
    }
    
    // Medición real: ejecutar 7 veces, descartar extremos y promediar
    val times = (1 to 7).map { _ =>
      val start = System.nanoTime()
      queries.foreach(result.tree.search)
      (System.nanoTime() - start) / 1_000_000.0
    }
    
    // Descartar los 2 extremos y promediar los 3 del medio
    val sortedTimes = times.sorted
    sortedTimes.slice(2, 5).sum / 3.0

  private def writeCsv(measurements: List[Measurement]) =
    val outDir = Paths.get("results", "experiments")
    Files.createDirectories(outDir)
    val csvPath = outDir.resolve("performance.csv")
    val header = "size,index_type,insertion_ms,search_ms,height"
    val rows = measurements.sortBy(_.size).map { m =>
      // Usar String.format con Locale.US para garantizar punto decimal
      s"${m.size},${m.indexType},${"%.4f".formatLocal(java.util.Locale.US, m.insertionMs)},${"%.4f".formatLocal(java.util.Locale.US, m.searchMs)},${m.height}"
    }
    Files.write(csvPath, (header +: rows).asJava, StandardCharsets.UTF_8)
    csvPath

end BenchmarkRunner

object SyntheticDataGenerator:
  def generate(count: Int, offset: Int = 1): List[NetflixShow] =
    val rand = new Random(99L)
    (0 until count).map { i =>
      val idNum = offset + i
      new NetflixShow(
        showId = s"s$idNum",
        showType = if i % 2 == 0 then "Movie" else "TV Show",
        title = s"Synthetic Show $idNum",
        director = s"Director $idNum",
        cast = s"Actor ${idNum}A, Actor ${idNum}B",
        country = if i % 3 == 0 then "USA" else "Canada",
        dateAdded = s"January ${(i % 28) + 1}, 2025",
        releaseYear = 1980 + rand.nextInt(45),
        rating = if i % 2 == 0 then "PG" else "TV-MA",
        duration = if i % 2 == 0 then s"${90 + (i % 30)}min" else s"${(i % 5) + 1} Seasons",
        listedIn = "Drama, Sci-Fi",
        description = s"Auto-generated show number $idNum"
      )
    }.toList
