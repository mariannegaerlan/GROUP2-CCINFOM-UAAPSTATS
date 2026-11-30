package model;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class teamreport {
    private String schoolCode;
    private String teamName;
    private int totalmatches;
    private int wins;
    private int losses;
    private double winrate;

    public teamreport(String schoolCode, String teamName, int totalmatches, int wins, int losses, double winrate)
    {
        this.schoolCode = schoolCode;
        this.teamName = teamName;
        this.totalmatches = totalmatches;
        this.wins = wins;
        this.losses = losses;
        this.winrate = winrate;
    }

    public String getschoolCode()
    {
        return schoolCode;
    }
     public String getteamName()
    {
        return teamName;
    }   
     public int gettotalmatches()
    {
        return totalmatches;
    }   
     public int getwins()
    {
        return wins;
    }   
     public int getlosses()
    {
        return losses;
    }   
     public double getwinrate()
    {
        return winrate;
    }   
    // database connection

    private static final String DB_URL = System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/uaapstats");
    private static final String USER = System.getenv().getOrDefault("DB_USER","root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD","tomemyxmen1997"); // insert ur local password here lol

    private static Connection conn = null;

    //database methods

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

    public static List <teamreport> viewteamreport(int year)
    {
        List<teamreport> reportresults = new ArrayList<>();
		//Select statement for school code + team name coloumns
		String query = "SELECT " +
		"t.schoolCode, t.team_name, " +
		"COUNT(DISTINCT m.match_ID) AS total_matches, " + //gets the total matches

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

		//joining the tables needed
		"FROM team_record_management t " +
		"INNER JOIN match_record_management m " +
		"ON t.schoolCode = m.home_teamcode " +
		"OR t.schoolCode = m.away_teamcode " +

		//Filtering based on year
		"WHERE YEAR(m.match_date) = ? " +

		//For the aggregate functions
		"GROUP BY t.schoolCode, t.team_name";

        if (conn == null)
        {
            if (!connectDB())
            {
                return reportresults;
            }
        }

		try{
			PreparedStatement pstmt = conn.prepareStatement(query);

			pstmt.setInt(1, year);

			ResultSet rs = pstmt.executeQuery();

			while(rs.next()){
                teamreport report = new teamreport(
				rs.getString("schoolCode"),
				rs.getString("team_name"),
				rs.getInt("total_matches"),
				rs.getInt("wins"),
				rs.getInt("losses"),
				rs.getDouble("win_rate"));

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
