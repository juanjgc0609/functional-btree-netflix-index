package dataset

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.util.Success

class NetflixLoaderSpec extends AnyFunSuite with Matchers:

  test("Load valid CSV file") {
    val loader = new NetflixLoader("data/netflix_titles.csv")
    val result = loader.load()

    result shouldBe a[Success[_]]
    result.get should not be empty
  }

  test("Reject missing file") {
    val loader = new NetflixLoader("data/nonexistent.csv")
    loader.load().isFailure shouldBe true
  }

  test("Parse CSV line correctly") {
    val loader = new NetflixLoader("data/netflix_titles.csv")
    val shows = loader.load().get

    shows.head.showId should not be empty
    shows.head.title should not be empty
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
    val loader = new NetflixLoader("data/netflix_titles.csv")
    loader.load()

    val (total, valid, invalid) = loader.statistics
    total shouldBe (valid + invalid)
  }