package model;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class coachreport {
	private String full_name;
	private int matches_coached, wins, losses, career_championships;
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

	public coachreport(String full_name,  int matches_coached, int wins, int losses, double win_rate, int career_championships){
		this.full_name = full_name;
		this.matches_coached = matches_coached;
		this.wins = wins;
		this.losses = losses;
		this.win_rate = win_rate;
		this.career_championships = career_championships;
	}

	public String getFullName(){
		return full_name;
	}



	public int getMatchesCoached(){
		return matches_coached;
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
	public int getChampionships(){
		return career_championships;
	}
	public static List <coachreport> viewcoachreport(int year){
		List<coachreport> reportresults = new ArrayList<>();

		String query = "SELECT " +
        "CONCAT(c.first_name, ' ', c.last_name) AS full_name, " +

        //Getting the total number of matches
        "COUNT( m.match_ID) AS matches_coached, " +

        //Computes for total wins
        "SUM(CASE " +
        "WHEN (m.home_teamcode = c.schoolCode AND m.home_score > m.away_score) " +
        "OR (m.away_teamcode = c.schoolCode AND m.away_score > m.home_score) " +
        "THEN 1 ELSE 0 END) AS wins, " +

        //computs for total loses
        "SUM(CASE " +
        "WHEN (m.home_teamcode = c.schoolCode AND m.home_score < m.away_score) " +
        "OR (m.away_teamcode = c.schoolCode AND m.away_score < m.home_score) " +
        "THEN 1 ELSE 0 END) AS losses, " +

        //Computes for win rate
        "ROUND(SUM(CASE " +
        "WHEN (m.home_teamcode = c.schoolCode AND m.home_score > m.away_score) " +
        "OR (m.away_teamcode = c.schoolCode AND m.away_score > m.home_score) " +
        "THEN 1 ELSE 0 END) * 100.0 / " +
        "NULLIF(COUNT(DISTINCT m.match_ID), 0), 2) AS win_rate, " +

		"c.career_championships " +

        //Joining the needed tables

        "FROM coach_record_management c " +
        "LEFT JOIN match_record_management m " +
        "ON (m.home_teamcode = c.schoolcode OR m.away_teamcode = c.schoolcode)" +
        "AND m.match_date >= c.contract_start " +
        "AND m.match_date <= c.contract_end " +
		"AND YEAR(m.match_date) = ? " +


        //For the aggregate functions
        "GROUP BY c.coach_ID,c.first_name, c.last_name, c.career_championships " + 
		"ORDER BY c.career_championships DESC, win_rate DESC";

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
				rs.getInt("matches_coached"),
				rs.getInt("wins"),
				rs.getInt("losses"),
				rs.getDouble("win_rate"),
				rs.getInt("career_championships")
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