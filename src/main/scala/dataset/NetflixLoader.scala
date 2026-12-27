package dataset

import scala.io.Source
import scala.util.{Try, Success, Failure}
import java.io.File

class NetflixLoader(val filePath: String):

  private var _totalLines = 0
  private var _validShows = 0
  private var _invalidShows = 0
  private var _parseErrors = List.empty[String]

  def load(): Try[List[NetflixShow]] =
    Try {
      val file = new File(filePath)
      if (!file.exists())
        throw new IllegalArgumentException(s"File not found: $filePath")

      val source = Source.fromFile(file, "UTF-8")
      try {
        val lines = source.getLines().toList
        if (lines.isEmpty)
          throw new IllegalArgumentException("CSV file is empty")

        val dataLines = lines.tail
        _totalLines = dataLines.length

        dataLines.zipWithIndex.flatMap { case (line, idx) =>
          parseLine(line, idx + 2) match
            case Success(show) if show.isValid =>
              _validShows += 1
              Some(show)
            case Success(_) =>
              _invalidShows += 1
              _parseErrors ::= s"Line ${idx + 2}: Invalid data"
              None
            case Failure(ex) =>
              _invalidShows += 1
              _parseErrors ::= s"Line ${idx + 2}: ${ex.getMessage}"
              None
        }
      } finally {
        source.close()
      }
    }

  private def parseLine(line: String, lineNum: Int): Try[NetflixShow] =
    Try {
      val fields = parseCSVLine(line)
      if (fields.length < 12)
        throw new IllegalArgumentException(s"Expected 12 fields, got ${fields.length}")

      val year = fields(7).trim.toIntOption
        .getOrElse(throw new IllegalArgumentException(s"Invalid year: ${fields(7)}"))

      new NetflixShow(
        showId = fields(0).trim,
        showType = fields(1).trim,
        title = fields(2).trim,
        director = fields(3).trim,
        cast = fields(4).trim,
        country = fields(5).trim,
        dateAdded = fields(6).trim,
        releaseYear = year,
        rating = fields(8).trim,
        duration = fields(9).trim,
        listedIn = fields(10).trim,
        description = fields(11).trim
      )
    }

  private def parseCSVLine(line: String): Array[String] =
    val fields = scala.collection.mutable.ArrayBuffer[String]()
    val current = new StringBuilder()
    var inQuotes = false
    var i = 0

    while (i < line.length) {
      line.charAt(i) match {
        case '"' if inQuotes && i + 1 < line.length && line.charAt(i + 1) == '"' =>
          current.append('"')
          i += 1
        case '"' =>
          inQuotes = !inQuotes
        case ',' if !inQuotes =>
          fields += current.toString
          current.clear()
        case c =>
          current.append(c)
      }
      i += 1
    }
    fields += current.toString
    fields.toArray

  def statistics: (Int, Int, Int) = (_totalLines, _validShows, _invalidShows)

  def errors: List[String] = _parseErrors.reverse

  def validateDataset(shows: List[NetflixShow]): String =
    val sb = new StringBuilder("Dataset Validation Report\n")
    sb.append("=" * 60 + "\n")

    val duplicates = shows.groupBy(_.showId).filter(_._2.length > 1)
    sb.append(
      if (duplicates.nonEmpty) s"${duplicates.size} duplicate IDs found\n"
      else "All IDs unique\n"
    )

    val missingTitles = shows.count(_.title.isEmpty)
    sb.append(
      if (missingTitles > 0) s"$missingTitles missing titles\n"
      else "All titles present\n"
    )

    if (shows.nonEmpty) {
      val years = shows.map(_.releaseYear)
      sb.append(s"Years: ${years.min} - ${years.max}\n")
    }

    val types = shows.groupBy(_.showType).view.mapValues(_.size).toMap
    sb.append("Content types:\n")
    types.foreach { case (t, c) =>
      sb.append(f"  - $t: $c (${c.toDouble / shows.size * 100}%.2f%%)\n")
    }

    sb.append("=" * 60)
    sb.toString
