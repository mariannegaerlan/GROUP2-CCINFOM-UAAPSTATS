package model;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class matchreport {

	private String home_team, away_team;
	private int games, homewins, awaywins;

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

	public matchreport( String home_team, String away_team, int games, int homewins, int awaywins){
		this.home_team = home_team;
		this.away_team = away_team;
		this.games = games;
		this.homewins= homewins;
		this.awaywins= awaywins;

	}



	public String getHomeTeam(){
		return home_team;
	}

	public String getAwayTeam(){
		return away_team;
	}

	public int getGames(){
		return games;
	}

	public int getHomewins(){
		return homewins;
	}
	public int getAwaywins(){
		return awaywins;
	}
	public static List <matchreport> viewmatchreport(int year, int month){
		List<matchreport> reportresults = new ArrayList<>();

		String query = "SELECT " +"home.schoolCode AS home_team, " + "away.schoolCode AS away_team, " +"COUNT(*) AS games, " + "home.team_championships AS home_championships, " + "away.team_championships AS away_championships " + "FROM match_record_management m " +"INNER JOIN team_record_management home " + "ON m.home_teamcode = home.schoolCode " + "INNER JOIN team_record_management away " + "ON m.away_teamcode = away.schoolCode " + "WHERE home.schoolCode < away.schoolCode " +"AND YEAR(m.match_date) = ? " +
    "AND MONTH(m.match_date) = ? " + "GROUP BY home.schoolCode, away.schoolCode, " +"home.team_championships, away.team_championships " + "ORDER BY games DESC";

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
                rs.getString("home_team"),
                rs.getString("away_team"),
                rs.getInt("games"),
                rs.getInt("home_championships"),
                rs.getInt("away_championships")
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