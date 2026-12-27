package dataset

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.util.Success

class NetflixLoaderSpec extends AnyFunSuite with Matchers:

  test("Load valid CSV file") {
    val loader = new NetflixLoader("src/test/resources/netflix_sample.csv")
    val result = loader.load()

    result shouldBe a[Success[_]]
    result.get should not be empty
  }

  test("Reject missing file") {
    val loader = new NetflixLoader("data/nonexistent.csv")
    loader.load().isFailure shouldBe true
  }

  test("Parse CSV line correctly") {
    val loader = new NetflixLoader("src/test/resources/netflix_sample.csv")
    val shows = loader.load().get

    shows.map(_.showId) shouldBe List("s1", "s2")
    shows.head.listedIn shouldBe "Documentaries"
    shows.head.description shouldBe "A sample, with a comma."
    shows(1).title shouldBe "The \"Quoted\" Show"
  }

  test("Validate show data") {
    val validShow = new NetflixShow(
      "s1", "Movie", "Title", "", "", "", "", 2020, "", "", "", ""
    )
    validShow.isValid shouldBe true

    val invalidShow = new NetflixShow(
      "", "Movie", "", "", "", "", "", 1800, "", "", "", ""
    )
    invalidShow.isValid shouldBe false
  }

  test("Report parsing errors") {
    val loader = new NetflixLoader("src/test/resources/netflix_sample.csv")
    loader.load()

    val (total, valid, invalid) = loader.statistics
    (total, valid, invalid) shouldBe (3, 2, 1)
    loader.errors should have size 1
  }