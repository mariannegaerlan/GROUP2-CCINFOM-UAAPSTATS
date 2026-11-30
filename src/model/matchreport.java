package model;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class matchreport {
	private LocalDate match_date;
	private String home_team, away_team, winner, venue, round;
	private int home_score, away_score, total_matches;

	private static final String DB_URL = System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/uaapstats");
    private static final String USER = System.getenv().getOrDefault("DB_USER","root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD","tomemyxmen1997"); // insert ur local password here lol

    private static Connection conn = null;

    private static boolean connectDB()
	   {
	    try
	    {
	        conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
	        System.out.println("UAAP DB Connected Successfully.");
	        return true;
	    }
	    catch (SQLException e)
	    {
	        System.out.println(e.getMessage());
	        return false;
	    }

	}

	public matchreport(LocalDate match_date, String home_team, String away_team, int home_score, int away_score, String winner, String venue, String round, int total_matches){
		this.match_date = match_date;
		this.home_team = home_team;
		this.away_team = away_team;
		this.home_score = home_score;
		this.away_score = away_score;
		this.winner = winner;
		this.venue = venue;
		this.round = round;
		this.total_matches = total_matches;
	}

	public LocalDate getMatchDate(){
		return match_date;
	}

	public String getHomeTeam(){
		return home_team;
	}

	public String getAwayTeam(){
		return away_team;
	}

	public int getHomeScore(){
		return home_score;
	}

	public int getAwayScore(){
		return away_score;
	}

	public String getWinner(){
		return winner;
	}

	public String getVenue(){
		return venue;
	}

	public String getRound(){
		return round;
	}

	public int getTotalMatches(){
		return total_matches;
	}

	public static List <matchreport> viewmatchreport(int year, int month){
		List<matchreport> reportresults = new ArrayList<>();

		String query = "SELECT " +
        "m.match_date, home.team_name AS home_team, away.team_name AS away_team, m.home_score, m.away_score, " +

        //contiuation with the winners
        "CASE " +
        "WHEN m.home_score > m.away_score " +
        "THEN home.team_name " +
        "WHEN m.away_score > m.home_score " +
        "THEN away.team_name " +
        "ELSE 'TIE' " +
        "END AS winner, " +

        //Contiunation with venue and round and total matches

        "m.venue, m.match_round, " +
        "COUNT(m.match_ID) OVER (PARTITION BY m.match_round) AS total_matches " +

        //Joining the tables needed
        "FROM match_record_management m " +
        "INNER JOIN team_record_management home " +
        "ON m.home_teamcode = home.schoolCode " +
        "INNER JOIN team_record_management away " +
        "ON m.away_teamcode = away.schoolCode " +

        //Where clause

        "WHERE YEAR(m.match_date) = ? " +
        "AND MONTH(m.match_date) = ? " +

        //Order by and grouping

        "ORDER BY m.match_round DESC";

        try {
		    if (conn == null || conn.isClosed()) {
		        if (!connectDB()) {
		            return reportresults;
		        }
		    }
		} catch (SQLException e) {
		    e.printStackTrace();
		    return reportresults;
		}

        try{
            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setInt(1, year);
            pstmt.setInt(2, month);

            ResultSet rs = pstmt.executeQuery();

            while(rs.next()){
            	matchreport report = new matchreport(
            	rs.getObject("match_date", LocalDate.class),
                rs.getString("home_team"),
                rs.getString("away_team"),
                rs.getInt("home_score"),
                rs.getInt("away_score"),
                rs.getString("winner"),
                rs.getString("venue"),
                rs.getString("match_round"),
               	rs.getInt("total_matches")
            	);

            	reportresults.add(report);
            }

            rs.close();
            pstmt.close();
        } catch(SQLException e){
            e.printStackTrace();
        }
        return reportresults;
    }

	}