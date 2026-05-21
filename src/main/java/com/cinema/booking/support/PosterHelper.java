package com.cinema.booking.support;

import com.cinema.booking.entity.Movie;
import com.cinema.booking.repository.MovieRepository;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class PosterHelper {

    private static final String TMDB = "https://image.tmdb.org/t/p/w500";

    private static final Map<String, String> BY_TITLE = Map.ofEntries(
            Map.entry("Avengers: Endgame", TMDB + "/or06FN3Dka5tukK1e9sl16pB3iy.jpg"),
            Map.entry("Spider-Man: No Way Home", TMDB + "/1E5baAaEse26fej7uHcjOgEE2t2.jpg"),
            Map.entry("Titanic", TMDB + "/yC2waNaokYeCRHSsYMB8DJK7rGS.jpg"),
            Map.entry("Interstellar", TMDB + "/if4TI9LbqNIrzkoOgWjX5PZYDYe.jpg"),
            Map.entry("Joker", TMDB + "/7DIrtrRgZWWO8jXklLXkkivqpBG.jpg"),
            Map.entry("Doctor Strange", TMDB + "/rkklqyyUzYrJoo3iDYiTjGbhbaw.jpg"),
            Map.entry("Avatar: The Way of Water", TMDB + "/luCqqHf10eQuGAYFO3U7JEqT4XC.jpg"),
            Map.entry("Jurassic World", TMDB + "/g1ZJCfuSCWaCzgiUtGXkyCmvHpM.jpg"),
            Map.entry("The Lion King", TMDB + "/AsGpIREstvwExc3UqczmIPP4pay.jpg"),
            Map.entry("Finding Nemo", TMDB + "/scAcBk4q6g8DWt8yryWlnc006ad.jpg"),
            Map.entry("The Matrix", TMDB + "/fE7S6EwaBgRQeqKoDVFoImMmAF4.jpg"),
            Map.entry("Harry Potter and the Sorcerer's Stone", TMDB + "/wuMc08IPKEatf9rnMNXvIDxqP4W.jpg"),
            Map.entry("Star Wars: A New Hope", TMDB + "/6FfCtAuVAW8XJjZ7eWeLibRLWTw.jpg"),
            Map.entry("Toy Story", TMDB + "/2k5424igOcC1rjJoME8WNREEOgy.jpg"),
            Map.entry("Shrek", TMDB + "/iB64vpL3dIObOtMZgX3RqdVdQDc.jpg"),
            Map.entry("Iron Man", TMDB + "/qwZiKSoWFevkPSjt21zi3Mgcity.jpg"),
            Map.entry("Captain America: The First Avenger", TMDB + "/pm662PuyCIYlifX5NR9B1fE4VDm.jpg"),
            Map.entry("Ant-Man", TMDB + "/oVZIVwOXZuZ28xLhsGlY0LlfP41.jpg"),
            Map.entry("Coco", TMDB + "/7UZo67RI5hINBk6UfZoBZZRsDIa.jpg"),
            Map.entry("Inside Out", TMDB + "/iSPYSsRnDVyLyWhoGOQA5V4vux4.jpg"),
            Map.entry("Up", TMDB + "/y8zhQBzsNt7cyLdYkOdPnzOL9Ez.jpg"),
            Map.entry("WALL-E", TMDB + "/jNPu8FFumN2gTdUn4Np4kFVobtU.jpg"),
            Map.entry("Pirates of the Caribbean", TMDB + "/kvDwL2gTf6yxujbsWbsGQB3Z9Wa.jpg"),
            Map.entry("The Godfather", TMDB + "/84MHN3JvOV4ORHgELrQM6SBlhdB.jpg"),
            Map.entry("Forrest Gump", TMDB + "/yvEDqdIQnYUahG6oY9bKHMubqp8.jpg"),
            Map.entry("Gladiator", TMDB + "/usBP3JEXW7iyDfpSfgYFCncg1NA.jpg"),
            Map.entry("Fight Club", TMDB + "/wBxkCbNI8eDRRfUEl8w0G2rfLyu.jpg"),
            Map.entry("The Shawshank Redemption", TMDB + "/zLyG4nquaaZKCA3CJdQCEzTwN1R.jpg"),
            Map.entry("Back to the Future", TMDB + "/d8O1txQtDobdenlyL7uArsRezdj.jpg"),
            Map.entry("E.T. the Extra-Terrestrial", TMDB + "/an0nD6uq6byfxXCfk6lQBzdL2J1.jpg")
    );

    private final MovieRepository movieRepository;

    public PosterHelper(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public String resolve(String poster, String title) {
        if (poster != null && !poster.isBlank()
                && (poster.startsWith("http://") || poster.startsWith("https://"))) {
            return poster;
        }
        return placeholder(title);
    }

    public void syncPostersInDatabase() {
        for (Movie movie : movieRepository.findAll()) {
            String url = BY_TITLE.get(movie.getTitle());
            if (url != null && !url.equals(movie.getPoster())) {
                movie.setPoster(url);
                movieRepository.save(movie);
            }
        }
    }

    private static String placeholder(String title) {
        String text = (title == null || title.isBlank()) ? "Phim" : title;
        if (text.length() > 28) {
            text = text.substring(0, 28);
        }
        return "https://placehold.co/400x600/1a1a2e/e50914/png?text="
                + URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}
