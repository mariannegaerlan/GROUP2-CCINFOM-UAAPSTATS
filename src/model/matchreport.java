package model;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class matchreport {

	private String home_team, away_team;
	private int games, homewins, awaywins;
	private int team1wins, team2wins;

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

	public matchreport( String home_team, String away_team, int games, int team1wins, int team2wins, int homewins, int awaywins){
		this.home_team = home_team;
		this.away_team = away_team;
		this.games = games;
		this.team1wins = team1wins;
		this.team2wins = team2wins;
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
	public int getteam1wins(){
		return team1wins;
	}
	public int getteam2wins(){
		return team2wins;
	}
	public int getHomewins(){
		return homewins;
	}
	public int getAwaywins(){
		return awaywins;
	}
	public static List <matchreport> viewmatchreport(int year, int month){
		List<matchreport> reportresults = new ArrayList<>();

		String query = "SELECT " +"team1.schoolCode AS team1, " + "team2.schoolCode AS team2, " +"COUNT(*) AS games, " + 
		"SUM(CASE WHEN (m.home_teamcode = team1.schoolCode AND m.home_score > m.away_score) OR (m.away_teamcode = team1.schoolCode AND m.away_score > m.home_score) THEN 1 ELSE 0 END) AS team1_wins," +
		"SUM(CASE WHEN (m.home_teamcode = team2.schoolCode AND m.home_score > m.away_score) OR (m.away_teamcode = team2.schoolCode AND m.away_score > m.home_score) THEN 1 ELSE 0 END) AS team2_wins, " +
		"team1.team_championships AS team1_championships, " + "team2.team_championships AS team2_championships " + "FROM match_record_management m " + "INNER JOIN team_record_management team1 " +
		"ON team1.schoolCode = LEAST(m.home_teamcode, m.away_teamcode) " +
		"INNER JOIN team_record_management team2 " +
		"ON team2.schoolCode = GREATEST(m.home_teamcode, m.away_teamcode) " +
		"WHERE YEAR(m.match_date) = ? " +
		"AND MONTH(m.match_date) = ? " + "GROUP BY team1.schoolCode, team2.schoolCode, " +" team1.team_championships, team2.team_championships " + "ORDER BY games DESC";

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
                rs.getString("team1"),
                rs.getString("team2"),
                rs.getInt("games"),
				rs.getInt("team1_wins"),
				rs.getInt("team2_wins"),
                rs.getInt("team1_championships"),
                rs.getInt("team2_championships")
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