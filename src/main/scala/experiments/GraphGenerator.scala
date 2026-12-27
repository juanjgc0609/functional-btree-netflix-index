package experiments

import experiments.BenchmarkRunner.Measurement
import java.awt.{BasicStroke, Color, Font, RenderingHints}
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import java.nio.file.{Files, Paths}

object GraphGenerator:

  private val insertionColors = Map(
    "numeric" -> new Color(33, 150, 243),
    "textual" -> new Color(244, 67, 54)
  )
  private val searchColors = Map(
    "numeric" -> new Color(76, 175, 80),
    "textual" -> new Color(255, 193, 7)
  )

  def generateAll(measurements: List[Measurement]): Map[String, java.nio.file.Path] =
    val graphDir = Paths.get("results", "graphs")
    Files.createDirectories(graphDir)
    val insertionPath = graphDir.resolve("insertion.png")
    val searchPath = graphDir.resolve("search.png")
    saveChart(measurements, _.insertionMs, "Insertion Time (ms)", insertionPath, insertionColors)
    saveChart(measurements, _.searchMs, "Search Time (ms)", searchPath, searchColors)
    Map("insertion" -> insertionPath, "search" -> searchPath)

  private def saveChart(
      measurements: List[Measurement],
      metric: Measurement => Double,
      yLabel: String,
      outPath: java.nio.file.Path,
      colorPalette: Map[String, Color]
  ): Unit =
    val grouped = measurements.groupBy(_.indexType)
    val sizes = measurements.map(_.size).distinct.sorted
    if sizes.isEmpty then return

    val width = 900
    val height = 520
    val padding = 60
    val img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
    val g = img.createGraphics()

    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    g.setColor(Color.white)
    g.fillRect(0, 0, width, height)

    // axes
    g.setColor(Color.darkGray)
    g.setStroke(new BasicStroke(2f))
    g.drawLine(padding, height - padding, width - padding, height - padding)
    g.drawLine(padding, height - padding, padding, padding)

    val maxValue = math.max(1.0, measurements.map(metric).max)
    val yScale = (height - 2 * padding) / maxValue
    val xStep = (width - 2 * padding).toDouble / (sizes.length - 1).max(1)

    drawHorizontalGuides(g, padding, width, height, maxValue, yLabel)
    drawSizeLabels(g, sizes, padding, height, xStep)

    grouped.foreach { case (label, data) =>
      val color = colorPalette.getOrElse(label, Color.gray)
      g.setColor(color)
      g.setStroke(new BasicStroke(3f))
      val sorted = data.sortBy(_.size)
      sorted.indices.foreach { idx =>
        val size = sorted(idx).size
        val value = metric(sorted(idx))
        val x = (padding + idx * xStep).toInt
        val y = (height - padding - value * yScale).toInt
        g.fillOval(x - 4, y - 4, 8, 8)
        if idx > 0 then
          val prevSize = sorted(idx - 1).size
          val prevValue = metric(sorted(idx - 1))
          val px = (padding + (idx - 1) * xStep).toInt
          val py = (height - padding - prevValue * yScale).toInt
          g.drawLine(px, py, x, y)
      }
    }

    g.setColor(Color.black)
    g.setFont(new Font("SansSerif", Font.BOLD, 16))
    g.drawString(yLabel, padding, padding - 15)

    drawLegend(g, grouped.keySet.toList, colorPalette, width, padding)

    g.dispose()
    ImageIO.write(img, "png", outPath.toFile)

  private def drawHorizontalGuides(
      g: java.awt.Graphics2D,
      padding: Int,
      width: Int,
      height: Int,
      maxValue: Double,
      yLabel: String
  ): Unit =
    g.setFont(new Font("SansSerif", Font.PLAIN, 12))
    val steps = 5
    for i <- 0 to steps do
      val value = maxValue * i / steps
      val y = (height - padding - (height - 2 * padding) * i / steps.toDouble).toInt
      g.setColor(new Color(224, 224, 224))
      g.drawLine(padding, y, width - padding, y)
      g.setColor(Color.darkGray)
      g.drawString(f"${value}%.1f", 5, y + 4)

  private def drawSizeLabels(
      g: java.awt.Graphics2D,
      sizes: List[Int],
      padding: Int,
      height: Int,
      xStep: Double
  ): Unit =
    g.setColor(Color.black)
    g.setFont(new Font("SansSerif", Font.PLAIN, 12))
    sizes.indices.foreach { idx =>
      val label = sizes(idx).toString
      val x = (padding + idx * xStep).toInt
      g.drawString(label, x - 15, height - padding + 20)
    }
    g.drawString("Sample Size", padding + 20, height - padding + 40)

  private def drawLegend(
      g: java.awt.Graphics2D,
      labels: List[String],
      palette: Map[String, Color],
      width: Int,
      padding: Int
  ): Unit =
    val legendX = width - padding - 180
    val legendY = padding
    g.setFont(new Font("SansSerif", Font.PLAIN, 14))
    labels.zipWithIndex.foreach { case (label, idx) =>
      val y = legendY + idx * 22
      g.setColor(palette.getOrElse(label, Color.gray))
      g.fillRect(legendX, y - 12, 18, 12)
      g.setColor(Color.black)
      g.drawString(label.capitalize, legendX + 24, y - 2)
    }
