package model;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class coachreport {
	private String full_name, team_name;
	private int team_championships, total_matches, wins, losses;
	private double win_rate;

	private static final String DB_URL = System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/uaapstats");
    private static final String USER = System.getenv().getOrDefault("DB_USER","root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD","tomemyxmen1997"); // insert ur local password here lol

    private static Connection conn = null;

    private static boolean connectDB(){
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

	public coachreport(String full_name, int team_championships, String team_name, int total_matches, int wins, int losses, double win_rate){
		this.full_name = full_name;
		this.team_championships = team_championships;
		this.team_name = team_name;
		this.total_matches = total_matches;
		this.wins = wins;
		this.losses = losses;
		this.win_rate = win_rate;
	}

	public String getFullName(){
		return full_name;
	}

	public int getTeamChampionships(){
		return team_championships;
	}

	public String getTeamName(){
		return team_name;
	}

	public int getTotalMatches(){
		return total_matches;
	}

	public int getWins(){
		return wins;
	}

	public int getLosses(){
		return losses;
	}

	public double getWinRate(){
		return win_rate;
	}

	public static List <coachreport> viewcoachreport(int year){
		List<coachreport> reportresults = new ArrayList<>();

		String query = "SELECT " +
        "CONCAT(c.first_name, ' ', c.last_name) AS full_name, t.team_name, t.team_championships, " +

        //Getting the total number of matches
        "COUNT(DISTINCT m.match_ID) AS total_matches, " +

        //Computes for total wins
        "SUM(CASE " +
        "WHEN (m.home_teamcode = t.schoolCode AND m.home_score > m.away_score) " +
        "OR (m.away_teamcode = t.schoolCode AND m.away_score > m.home_score) " +
        "THEN 1 ELSE 0 END) AS wins, " +

        //computs for total loses
        "SUM(CASE " +
        "WHEN (m.home_teamcode = t.schoolCode AND m.home_score < m.away_score) " +
        "OR (m.away_teamcode = t.schoolCode AND m.away_score < m.home_score) " +
        "THEN 1 ELSE 0 END) AS losses, " +

        //Computes for win rate
        "ROUND(SUM(CASE " +
        "WHEN (m.home_teamcode = t.schoolCode AND m.home_score > m.away_score) " +
        "OR (m.away_teamcode = t.schoolCode AND m.away_score > m.home_score) " +
        "THEN 1 ELSE 0 END) * 100.0 / " +
        "NULLIF(COUNT(DISTINCT m.match_ID), 0), 2) AS win_rate " +

        //Joining the needed tables

        "FROM coach_record_management c " +
        "INNER JOIN team_record_management t " +
        "ON c.coach_ID = t.coach_ID " +
        "INNER JOIN match_record_management m " +
        "ON t.schoolCode = m.home_teamcode " +
        "OR t.schoolCode = m.away_teamcode " +

        //Where condition

        "WHERE YEAR(m.match_date) = ? " +

        //For the aggregate functions
        "GROUP BY t.schoolCode, t.team_name, c.first_name, c.last_name, t.team_championships";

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

			ResultSet rs = pstmt.executeQuery();

			while(rs.next()){
				coachreport report = new coachreport(
				rs.getString("full_name"),
				rs.getInt("team_championships"),
				rs.getString("team_name"),
				rs.getInt("total_matches"),
				rs.getInt("wins"),
				rs.getInt("losses"),
				rs.getDouble("win_rate")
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