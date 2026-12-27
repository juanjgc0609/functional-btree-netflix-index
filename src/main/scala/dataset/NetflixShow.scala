package dataset

class NetflixShow(val showId: String, val showType: String, val title: String, val director: String, val cast: String, val country: String, val dateAdded: String, val releaseYear: Int, val rating: String, val duration: String, val listedIn: String, val description: String) {

  def isValid: Boolean =
    showId.nonEmpty &&
      title.nonEmpty &&
      releaseYear > 1900 &&
      releaseYear <= java.time.Year.now.getValue

  override def toString: String =
    s"NetflixShow($showId: '$title' [$releaseYear] - $showType)"

  override def equals(obj: Any): Boolean = obj match {
    case that: NetflixShow => this.showId == that.showId
    case _                 => false
  }

  override def hashCode(): Int = showId.hashCode
}