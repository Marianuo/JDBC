import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class FilmReport {
    final static String DB_URL = "jdbc:mysql://localhost:3306/sakila?serverTimezone=UTC";
    private String USERNAME;
    private String PASSWORD;


    public FilmReport(String USERNAME, String PASSWORD) {
        this.USERNAME = USERNAME;
        this.PASSWORD = PASSWORD;
    }
/**
 * this method finds a
 * @param firstName is a String of an actors first name
 * @param lastName is a String of an actors last name
 * @return an array of strings of the films the actor with the firstName and lastName acted in.
 * */
    public String[] getFilmsByActor(String firstName, String lastName)
            throws Exception {

        Connection con = DriverManager.getConnection(FilmReport.DB_URL, this.USERNAME, this.PASSWORD);
        PreparedStatement pstmt = con.prepareStatement("Select film.title " +
                "from film join film_actor on film.film_id = film_actor.film_id join actor on actor.actor_id= film_actor.actor_id " +
                "where actor.first_name = ? and actor.last_name = ? " + "order by film.title asc");

        pstmt.setString(1, firstName); //planting into the first ?
        pstmt.setString(2, lastName); //planting  into the second ?
        ResultSet rs = pstmt.executeQuery();
        StringBuilder filmsByActor = new StringBuilder();
        while (rs.next()) {
            filmsByActor.append(rs.getString(1)).append(","); // appending the results that are appended with a comma

        }
        if (!filmsByActor.isEmpty()) {
            filmsByActor = new StringBuilder(filmsByActor.substring(0, filmsByActor.length() - 1)); // removing the last extra comma if it exists
        }
        rs.close();
        pstmt.close();
        con.close(); // cleaning

        return filmsByActor.toString().split(","); // splitting to an array

    }
    /**
     * this function find the first 5-lettered word from a description it's given
     * @param desc is a String
     * @return String a 5-letter word
     * */

    private String findFirstWord(String desc) {
        String[] descAsArray = desc.split(" "); // splitting the description of a film to words so we can search for the first 5-letter word
        for (int i = 0; i < descAsArray.length; i++) {
            if (descAsArray[i].length() >=5)
                return descAsArray[i];
        }
        return null;
    }
/**
 * this function finds a films description from its title
 * @param title is a String
 * @return String description of a film
 * */
    private String descOfFilm(String title)
            throws Exception {
        Connection con = DriverManager.getConnection(FilmReport.DB_URL, this.USERNAME, this.PASSWORD);
        PreparedStatement pstmt = con.prepareStatement("Select description " +
                "from film " +
                "where title = ?");

        pstmt.setString(1, title); // planting
        ResultSet rs = pstmt.executeQuery();
        String filmDesc="";
        if (rs.next())
         filmDesc = rs.getString(1);
        rs.close();
        pstmt.close();
        con.close(); // cleaning
        return filmDesc;
    }
/**
 * this method finds a films length from its title in the data
 * @param title is A string
 * @return an integer of a films length
 * */
    private int lengthOfFilm(String title)
            throws Exception {
        Connection con = DriverManager.getConnection(FilmReport.DB_URL, this.USERNAME, this.PASSWORD);
        PreparedStatement pstmt = con.prepareStatement("Select length " +
                "from film " +
                "where title = ?");

        pstmt.setString(1, title); // planting
        ResultSet rs = pstmt.executeQuery();
        int filmLength = 0;
        if (rs.next()){
          filmLength = rs.getInt(1);}
        rs.close();
        pstmt.close();
        con.close(); // cleaning
        return filmLength;


    }
    /**
     * Finds similar titles for each title in the received array of titles.
     * Titles are separated by ':' for each similar film, and a comma when moving on to a different film.
     * A similar title is determined when a film's description's first 5-letter word and the received film's description's
     * first 5-letter word are similar, and the movie length is within 2 as requested by my lecturer: Professor Boaz Miller.
     * Important to mention that this method uses 3 other private methods (lengthOfFilm(), descOfFilm(),findFirstWord()) to function as intended.
     * @param titles is an array of titles
     * @return an array of similarTitles
     * */
    public String[] getSimilarTitles(String[] titles)
            throws Exception {
        StringBuilder allSimilarTitles= new StringBuilder();
        for (int i = 0; i < titles.length; i++) {
            Connection con = DriverManager.getConnection(FilmReport.DB_URL, this.USERNAME, this.PASSWORD);
            PreparedStatement pstmt = con.prepareStatement("Select film.title " +
                    "from film " +
                    "where description like CONCAT ('%',?,'%')"); //chatgpt helped with concating the LIKE, gpt was used here AND only here. everything else was done by hand!.

            String descOfFilm = descOfFilm(titles[i]); // using a private method we built
            pstmt.setString(1, findFirstWord(descOfFilm)); // Planting into the ? the first 5-lettered word of a movies description using an private method we built
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                if (rs.getString(1).equals(titles[i]))
                    continue; // skipping over the duplicate title.
                if
                (Math.abs(lengthOfFilm(titles[i]) - lengthOfFilm(rs.getString(1)))<=2) //finding the movie length range by using a private method we built
                { allSimilarTitles.append(rs.getString(1)).append(":");} // appending the similar film then appending the :
            }
            rs.close();
            pstmt.close();
            con.close(); // cleaning
             if (!allSimilarTitles.isEmpty())
                allSimilarTitles = new StringBuilder(allSimilarTitles.substring(0, allSimilarTitles.length() - 1)); // removing the last :
            allSimilarTitles.append(",");
        }

        return allSimilarTitles.toString().split(","); //splitting into an array to return
}}

