package model;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import java.time.LocalDate;

public class match{

	//Match attributes
	private int match_ID;
	private LocalDate match_date;
	private String home_teamcode;
	private String away_teamcode;
	private int away_score;
	private int home_score;
	private int top_scorer;
	public enum Venue{
		Araneta_Coliseum, Mall_of_Asia_Arena
	}
	public enum Round{
		Round_1, Round_2, Semi_Finals, Battle_for_Third, Championship
	}
	private Venue venue;
	private Round round;
	private int season;

	//Constructor

	public match(int match_ID, LocalDate match_date, String home_teamcode, String away_teamcode, int away_score, int home_score, int top_scorer, Venue venue, Round round, int season){
		this.match_ID = match_ID;
		this.match_date = match_date;
		this.home_teamcode = home_teamcode;
		this.away_teamcode = away_teamcode;
		this.away_score = away_score;
		this.home_score = home_score;
		this.top_scorer = top_scorer;
		this.venue = venue;
		this.round = round;
		this.season = season;
	}

	//getters

	public int getMatchID(){
		return this.match_ID;
	}

	public LocalDate getMatchDate(){
		return this.match_date;
	}

	public String getHomeTeamCode(){
		return this.home_teamcode;
	}

	public String getAwayTeamCode(){
		return this.away_teamcode;
	}

	public int getAwayScore(){
		return this.away_score;
	}

	public int getHomeScore(){
		return this.home_score;
	}

	public int getTopScorer(){
		return this.top_scorer;
	}

	public Venue getVenue(){
		return this.venue;
	}

	public Round getRound(){
		return this.round;
	}

	public int getSeason(){
		return this.season;
	}

	//Setters

	public void setMatchID(int match_ID){
		this.match_ID = match_ID;
	}

	public void setDate(LocalDate match_date){
		this.match_date = match_date;
	}

	public void setHomeTeamCode(String home_teamcode){
		this.home_teamcode = home_teamcode;
	}

	public void setAwayTeamCode(String away_teamcode){
		this.away_teamcode = away_teamcode;
	}

	public void setAwayScore(int away_score){
		this.away_score = away_score;
	}

	public void setHomeScore(int home_score){
		this.home_score = home_score;
	}

	public void setTopScorer(int top_scorer){
		this.top_scorer = top_scorer;
	}

	public void setVenue(Venue venue){
		this.venue = venue;
	}

	public void setRound(Round round){
		this.round = round;
	}

	public void setSeason(int season){
		this.season = season;
	}

	//Display method for testing

	public void displayMatchInfo(){
		System.out.println("Match Id" + this.match_ID + " | Match Date: " + this.match_date + " | Home Teamcode: " + this.home_teamcode + 
		" | Away Teamcode: " + this.away_teamcode + " | Home Score: " + this.home_score + 
		" | Away Score: " + this.away_score + " | Top Scorer: " + this.top_scorer + " | Venue: " + this.venue + 
		" | Round: " + this.round + " | Season: " + this.season);
	}

	//Database Connection

	private static final String DB_URL = System.getenv().getOrDefault("DB_URL","jdbc:mysql://localhost:3306/uaapstats");
    private static final String USER = System.getenv().getOrDefault("DB_USER","root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD","tomemyxmen1997"); 

    private static Connection conn = null;

    //database methods

    private static boolean connectDB(){
    	try{
    		conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
    		System.out.println("UAAP DB Connected Successfully.");
    		return true;
    	} catch (SQLException e){
    		System.out.println(e.getMessage());
    		return false;
    	}
    }

	public static Venue parseVenue(String venue)
	{
		if (venue.trim().equals("Smart Araneta Coliseum"))
			return Venue.Araneta_Coliseum;
		else if (venue.trim().equals("Mall of Asia Arena"))
			return Venue.Mall_of_Asia_Arena;
		else
			throw new IllegalArgumentException("Invalid Venue");
	}
	public static Round parseRound(String round)
	{
		if (round.trim().equals("Round 1"))
			return Round.Round_1;
		else if (round.trim().equals("Round 2"))
			return Round.Round_2;
		else if (round.trim().equals("Semi-Finals"))
			return Round.Semi_Finals;
		else if (round.trim().equals("Battle for Third"))
			return Round.Battle_for_Third;
		else if (round.trim().equals("Championship"))
			return Round.Championship;
		else
			throw new IllegalArgumentException("Invalid Round");
	}
	public static String convertRound(Round round) {
		switch (round) {
			case Round_1:
				return "Round 1";
			case Round_2:
				return "Round 2";
			case Semi_Finals:
				return "Semi-Finals";
			case Battle_for_Third:
				return "Battle for third";
			case Championship:
				return "Championship";
			default:
				throw new IllegalArgumentException("Invalid Round ");
		}
	}
	public static String convertVenue(Venue venue) {
		switch (venue) {
			case Araneta_Coliseum:
				return "Smart Araneta Coliseum";
			case Mall_of_Asia_Arena:
				return "Mall of Asia Arena";
			default:
				throw new IllegalArgumentException("Invalid Venue");
		}
	}
    public static List<match> getAllMatches(){
    	List<match> matches = new ArrayList<>();

    	try{
    		if(conn == null || conn.isClosed()){
    			if(!connectDB()){
    				return matches;
    			}
    		}
    	} catch(SQLException e){
    		System.out.println(e.getMessage());
    		return matches;
    	}

    	StringBuilder query = new StringBuilder("SELECT * FROM match_record_management ");

    	try(Statement stmt = conn.createStatement();
    	ResultSet rs = stmt.executeQuery(query.toString())){
    		while(rs.next()){
    			String roundStr = rs.getString("match_round");
				String venueStr = rs.getString("venue");
				Venue venue = parseVenue(venueStr);
    			Round round = parseRound(roundStr);
    			LocalDate match_date = rs.getObject("match_date",LocalDate.class);

    			match m = new match(
    				rs.getInt("match_ID"),
    				match_date,
    				rs.getString("home_teamcode"),
    				rs.getString("away_teamcode"),
    				rs.getInt("away_score"),
    				rs.getInt("home_score"),
    				rs.getInt("top_scorer"),
					venue,
    				round,
    				rs.getInt("season")
    			);
    			matches.add(m);
    		}
    	}catch(SQLException e){
    		System.out.println(e.getMessage());
    	}

    	return matches;
    }

    public void match_record_view(){
		String query = "SELECT * " +
		"FROM match_record_management";

		try{
			PreparedStatement pstmt = conn.prepareStatement(query);

			ResultSet rs = pstmt.executeQuery();

			while(rs.next()){
				System.out.println(rs.getInt("match_ID"));
				System.out.println(rs.getDate("match_date"));
				System.out.println(rs.getString("home_teamcode"));
				System.out.println(rs.getString("away_teamcode"));
				System.out.println(rs.getInt("away_score"));
				System.out.println(rs.getInt("home_score"));
				System.out.println(rs.getInt("top_scorer"));
				System.out.println(rs.getString("venue"));
				System.out.println(rs.getString("round"));
				System.out.println(rs.getInt("season"));
			}
		} catch(SQLException e){
			e.printStackTrace();
		}
	}

	public boolean match_record_insert(int match_ID, LocalDate match_date, String home_teamcode, String away_teamcode, int away_score, int home_score, int top_scorer, Venue venue, Round round, int season){
		String query = "INSERT INTO match_record_management( match_ID, match_date, home_teamcode, away_teamcode, away_score, home_score, top_scorer, venue, match_round, season) VALUES (?,?,?,?,?,?,?,?,?,?)";

		if (home_teamcode.equalsIgnoreCase(away_teamcode))
		{
			JOptionPane.showMessageDialog(null, "Home and Away Team Cant have the same code");
			return false;
		}
		if (!topScorerOrigin(top_scorer, home_teamcode, away_teamcode))
		{
			JOptionPane.showMessageDialog(null, "Invalid Top Scorer ID! Player must be from either home or away team");
			return false;
		}
		if (teamSchedule(match_date, home_teamcode, away_teamcode,0))
		{
			return false;
		}
		try{
			PreparedStatement pstmt = conn.prepareStatement(query);
			pstmt.setInt(1, match_ID);
			pstmt.setDate(2, java.sql.Date.valueOf(match_date));
			pstmt.setString(3, home_teamcode);
			pstmt.setString(4, away_teamcode);
			pstmt.setInt(5, away_score);
			pstmt.setInt(6, home_score);
			pstmt.setInt(7, top_scorer);
			pstmt.setString(8, convertVenue(venue));
			pstmt.setString(9, convertRound(round));
			pstmt.setInt(10, season);

			return pstmt.executeUpdate() > 0;
		} catch(SQLException e){
			if (e.getErrorCode() == 1062)
			{
				JOptionPane.showMessageDialog(null,"Match ID Already Exists!");
			}
			else if(e.getErrorCode() == 1452){
				String errorMessage = e.getMessage();

				if(errorMessage.contains("top_scorer")){
					JOptionPane.showMessageDialog(null,"Invalid Top Scorer ID: Player does not exist!");
				}
				else if(errorMessage.contains("home_teamcode")){
					JOptionPane.showMessageDialog(null,"Invalid Home Team Code: Team does not exist!");
				}
				else if(errorMessage.contains("away_teamcode")){
					JOptionPane.showMessageDialog(null,"Invalid Away Team Code: Team does not exist!");
				}
				else{
					JOptionPane.showMessageDialog(null,"Invalid foreign key reference!");
				}
			}
			else{
				e.printStackTrace();
			}
			return false;
		}
	}

	public static boolean match_record_delete(int match_ID){

		String query = "DELETE FROM match_record_management WHERE match_ID = ?";

		try{
			PreparedStatement pstmt = conn.prepareStatement(query);
			pstmt.setInt(1, match_ID);
			return pstmt.executeUpdate() > 0;
		} catch(SQLException e){
			e.printStackTrace();
			return false;
		}
	}

	public boolean match_record_update(LocalDate match_date, String home_teamcode, String away_teamcode, int away_score, int home_score, int top_scorer, Venue venue, Round round, int season){

		if (home_teamcode.equalsIgnoreCase(away_teamcode))
		{
			JOptionPane.showMessageDialog(null, "Home and Away Team Cant have the same code");
			return false;
		}
		if (!topScorerOrigin(top_scorer, home_teamcode, away_teamcode))
		{
			JOptionPane.showMessageDialog(null, "Invalid Top Scorer ID! Player must be from either home or away team");
			return false;
		}
		if (teamSchedule(match_date, home_teamcode, away_teamcode,0))
		{
			return false;
		}
		String query = "UPDATE match_record_management SET " +
						"match_date = ?, home_teamcode = ?, away_teamcode = ?, " +
						"away_score = ?, home_score = ?, top_scorer = ?, " +
						"venue = ?, match_round = ?, season = ? WHERE match_ID = ?";
		
		try{
			PreparedStatement pstmt = conn.prepareStatement(query);
			pstmt.setDate(1, java.sql.Date.valueOf(match_date));
			pstmt.setString(2, home_teamcode);
			pstmt.setString(3, away_teamcode);
			pstmt.setInt(4, away_score);
			pstmt.setInt(5, home_score);
			pstmt.setInt(6, top_scorer);
			pstmt.setString(7, venue.name());
			pstmt.setString(8, round.name());
			pstmt.setInt(9, season);
			pstmt.setInt(10, match_ID);

			return pstmt.executeUpdate() > 0;
			} catch(SQLException e){
				if (e.getErrorCode() == 1062)
				{
					JOptionPane.showMessageDialog(null,"Match ID Already Exists!");
				}
				else if(e.getErrorCode() == 1452){
					String errorMessage = e.getMessage();

					if(errorMessage.contains("top_scorer")){
						JOptionPane.showMessageDialog(null,"Invalid Top Scorer ID: Player does not exist!");
					}
					else if(errorMessage.contains("home_teamcode")){
						JOptionPane.showMessageDialog(null,"Invalid Home Team Code: Team does not exist!");
					}
					else if(errorMessage.contains("away_teamcode")){
						JOptionPane.showMessageDialog(null,"Invalid Away Team Code: Team does not exist!");
					}
					else{
						JOptionPane.showMessageDialog(null,"Invalid foreign key reference!");
					}
				}
				else{
					e.printStackTrace();
				}
				return false;
			}

	}

	private boolean topScorerOrigin(int top_scorer, String home, String away)
	{
		String query = "SELECT EXISTS (SELECT 1 from player_record_management WHERE playerID = ? AND schoolCode in (?,?))";

		try (PreparedStatement pstmt = conn.prepareStatement(query))
		{
			pstmt.setInt(1, top_scorer);
			pstmt.setString(2, home);
			pstmt.setString(3, away);

			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) { return rs.getBoolean(1);}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
		return false;

	}

private boolean teamSchedule(LocalDate match_date, String home_teamcode, String away_teamcode, int matchID) {

    String query = "SELECT COUNT(*) FROM match_record_management WHERE match_date = ? AND (home_teamcode IN (?, ?) OR away_teamcode IN (?, ?)) AND (? = 0 OR match_ID <> ?)";

    try (PreparedStatement pstmt = conn.prepareStatement(query)) {

        pstmt.setDate(1, java.sql.Date.valueOf(match_date));
        pstmt.setString(2, home_teamcode);
        pstmt.setString(3, away_teamcode);
        pstmt.setString(4, home_teamcode);
        pstmt.setString(5, away_teamcode);
        pstmt.setInt(6, matchID);
        pstmt.setInt(7, matchID);

        try (ResultSet rs = pstmt.executeQuery()) {

            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(
                    null,
                    "A team can only have one game per day!"
                );

                return true; 
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return true; 
    }

    return false; 
}

// view with filter

	public static List<match> viewCommonPlayers()
	{
    	List<match> matches = new ArrayList<>();

    	try{
    		if(conn == null || conn.isClosed()){
    			if(!connectDB()){
    				return matches;
    			}
    		}
    	} catch(SQLException e){
    		System.out.println(e.getMessage());
    		return matches;
    	}

    	StringBuilder query = new StringBuilder("SELECT * FROM match_record_management WHERE top_scorer IN (SELECT top_scorer FROM match_record_management GROUP BY top_scorer HAVING COUNT(*) > 3);  ");

    	try(Statement stmt = conn.createStatement();
    	ResultSet rs = stmt.executeQuery(query.toString())){
    		while(rs.next()){
    			String roundStr = rs.getString("match_round");
				String venueStr = rs.getString("venue");
				Venue venue = parseVenue(venueStr);
    			Round round = parseRound(roundStr);
    			LocalDate match_date = rs.getObject("match_date",LocalDate.class);

    			match m = new match(
    				rs.getInt("match_ID"),
    				match_date,
    				rs.getString("home_teamcode"),
    				rs.getString("away_teamcode"),
    				rs.getInt("away_score"),
    				rs.getInt("home_score"),
    				rs.getInt("top_scorer"),
    				venue,
    				round,
    				rs.getInt("season")
    			);
    			matches.add(m);
    		}
    	}catch(SQLException e){
    		System.out.println(e.getMessage());
    	}

    	return matches;

	}


	public static List<match> viewMOAgames()
	{
    	List<match> matches = new ArrayList<>();

    	try{
    		if(conn == null || conn.isClosed()){
    			if(!connectDB()){
    				return matches;
    			}
    		}
    	} catch(SQLException e){
    		System.out.println(e.getMessage());
    		return matches;
    	}

    	StringBuilder query = new StringBuilder("SELECT * FROM match_record_management WHERE venue = 'Mall of Asia'; ");

    	try(Statement stmt = conn.createStatement();
    	ResultSet rs = stmt.executeQuery(query.toString())){
    		while(rs.next()){
    			String roundStr = rs.getString("match_round");
				String venueStr = rs.getString("venue");
				Venue venue = parseVenue(venueStr);
    			Round round = parseRound(roundStr);
    			LocalDate match_date = rs.getObject("match_date",LocalDate.class);

    			match m = new match(
    				rs.getInt("match_ID"),
    				match_date,
    				rs.getString("home_teamcode"),
    				rs.getString("away_teamcode"),
    				rs.getInt("away_score"),
    				rs.getInt("home_score"),
    				rs.getInt("top_scorer"),
    				venue,
    				round,
    				rs.getInt("season")
    			);
    			matches.add(m);
    		}
    	}catch(SQLException e){
    		System.out.println(e.getMessage());
    	}

    	return matches;


	}
	//main

	public static void main(String[] args){
		connectDB();
		List<match> matches = getAllMatches();

		for(match m: matches){
			m.displayMatchInfo();
		}
	}
}
