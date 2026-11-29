package model;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class topplayer {
	private String top_player, home_teamcode, away_teamcode;
	private int jersey_num;
	private LocalDate match_date;
	private static final String DB_URL = System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/uaapstats");
    private static final String USER = System.getenv().getOrDefault("DB_USER","root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD",""); // insert ur local password here lol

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

	public topplayer(String top_player, int jersey_num, LocalDate match_date, String home_teamcode, String away_teamcode){
		this.top_player = top_player;
		this.jersey_num = jersey_num;
		this.match_date = match_date;
		this.home_teamcode = home_teamcode;
		this.away_teamcode = away_teamcode;
	}

	public String getTopPlayer(){
		return top_player;
	}

	public int getJerseyNum(){
		return jersey_num;
	}

	public LocalDate getMatchDate(){
		return match_date;
	}

	public String getHomeTeamcode(){
		return home_teamcode;
	}

	public String getAwayTeamcode(){
		return away_teamcode;
	}

	public static List <topplayer> viewtopplayerreport(int year, int month){
		List<topplayer> reportresults = new ArrayList<>();

		String query = "SELECT " +
        "CONCAT(p.last_name, ', ', p.first_name) AS top_player, p.jersey_num, " +
        "m.match_date, m.home_teamcode, m.away_teamcode " +

        //From with inner join clause

        "FROM player_record_management p " +
        "INNER JOIN match_record_management m " +
        "ON m.top_scorer = p.playerID " +

        //Where clause

        "WHERE YEAR(m.match_date) = ? " +
        "AND MONTH(m.match_date) = ? " +

        //Ordering by dates in descending order

        "ORDER BY m.match_date DESC";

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
            	topplayer report = new topplayer(
                rs.getString("top_player"),
                rs.getInt("jersey_num"),
               	rs.getObject("match_date", LocalDate.class),
                rs.getString("home_teamcode"),
                rs.getString("away_teamcode")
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
