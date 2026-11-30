package controller;
import model.team;
import model.teamreport;
import model.topplayer;
import model.player;
import model.player.PlayerStatus;
import model.coach;
import model.coachreport;
import model.coach.coach_status;
import model.match;
import model.matchreport;

import java.sql.Time;
import java.util.List;
import java.time.LocalDate;


public class controller
{

    // team record management

	public List<team> viewTeams()
	{
		return team.getAllTeams();
	}

	public boolean team_insert(String schoolCode, String team_name, int year, int coach_ID, int championships)
	{
		team newTeam = new team(schoolCode, team_name, year, coach_ID, championships);
		return newTeam.team_record_insert(schoolCode, team_name, year, coach_ID, championships);
	}

	public boolean team_delete(String schoolCode)
	{
		return team.team_record_delete(schoolCode);
	}
	public boolean team_update(String schoolCode, String team_name, int year, int coach_ID, int championships)
	{
		team newTeam = new team(schoolCode, team_name, year, coach_ID, championships);
		return newTeam.team_record_update(schoolCode, team_name, year, coach_ID, championships);
	}

    // method for viewing with filter: top 3 schools with most championships

	public List<team> viewTop3Championships()
	{
		return team.viewTop3Championships();
	}

    // method for viewing with filter: viewing the newest schools that entered the league after 1938 (founding year)
	public List<team> viewNonFounders()
	{
		return team.viewNonFounders();
	}

    // player record management
	public List<player> viewPlayers()
	{
		return player.getAllPlayers();
	}

	public boolean player_insert(int playerID, int jersey_num, String schooLCode, String last_name, String first_name,
         int age, int total_points, int total_rebounds, int total_assists, int total_blocks, int total_steals, Time minutes_played, PlayerStatus playerStatus)
	{
		player newPlayer = new player( playerID,  jersey_num,  schooLCode,  last_name,  first_name,
          age,  total_points,  total_rebounds,  total_assists,  total_blocks,  total_steals,  minutes_played,  playerStatus);
		return newPlayer.player_record_insert(playerID,  jersey_num,  schooLCode,  last_name,  first_name,
          age,  total_points,  total_rebounds,  total_assists,  total_blocks,  total_steals,  minutes_played,  playerStatus);
	}

	public boolean player_delete(int playerID)
	{
		return player.player_record_delete(playerID);
	}
	public boolean player_update(int playerID, int jersey_num, String schooLCode, String last_name, String first_name,
         int age, int total_points, int total_rebounds, int total_assists, int total_blocks, int total_steals, Time minutes_played, PlayerStatus playerStatus)
	{
		player newPlayer = new player( playerID, jersey_num,  schooLCode,  last_name,  first_name,
          age,  total_points,  total_rebounds,  total_assists,  total_blocks,  total_steals,  minutes_played,  playerStatus);
		return newPlayer.player_record_update(jersey_num,  schooLCode,  last_name,  first_name,
          age,  total_points,  total_rebounds,  total_assists,  total_blocks,  total_steals,  minutes_played,  playerStatus);
	}
	

    // method for viewing with filter: viewing players with the highest number of stats for MVP leaderboard per season 

	public static List<player> viewTopPlayers()
	{
		return player.viewTopPlayers();
	}


    // method for viewing with filter: viewing injured players
	public static List<player> viewInjuredPlayers()
	{
		return player.viewInjuredPlayers();
	}


    // match record manageemnt
	public List <match> getAllMatches()
	{
		return match.getAllMatches();
	}

	public boolean match_insert(int match_ID, LocalDate match_date, String home_teamcode, String away_teamcode, int away_score, int home_score, int top_scorer, match.Venue venue, match.Round round, int season)
	{
		match newMatch = new match(match_ID,  match_date,  home_teamcode,  away_teamcode,  away_score,  home_score,  top_scorer,  venue,  round,  season);
		return newMatch.match_record_insert(match_ID,  match_date,  home_teamcode,  away_teamcode,  away_score,  home_score,  top_scorer,  venue,  round,  season);
	}

	public boolean match_delete(int match_ID)
	{
		return match.match_record_delete(match_ID);
	}

	public boolean match_update(int match_ID, LocalDate match_date, String home_teamcode, String away_teamcode, int away_score, int home_score, int top_scorer, match.Venue venue, match.Round round, int season)
	{
		match newMatch = new match(match_ID,  match_date,  home_teamcode,  away_teamcode,  away_score,  home_score,  top_scorer,  venue,  round,  season);
		return newMatch.match_record_update(match_date,  home_teamcode,  away_teamcode,  away_score,  home_score,  top_scorer,  venue,  round,  season);
	}

    // method for viewing with filter: viewing games with a common player that scored the most points

	public static List<match> viewCommonPlayers()
	{
		return match.viewCommonPlayers();
	}
	
    // method for viewing with filter: viewing games based in MOA

	public static List<match> viewMOAgames()
	{
		return match.viewMOAgames();
	}

    // coach record management
	public List<coach> viewCoaches()
	{
		return coach.getAllCoaches();
	}

	public boolean coach_insert(int coach_ID, String schoolCode, String last_name, String first_name, LocalDate contract_start, LocalDate contract_end, double monthly_salary, int career_championships, coach.coach_status coachStatus)
	{
		coach newCoach = new coach( coach_ID,  schoolCode,  last_name,  first_name,  contract_start,  contract_end,  monthly_salary,  career_championships, coachStatus);
		return newCoach.coach_record_insert(coach_ID,  schoolCode,  last_name,  first_name,  contract_start,  contract_end,  monthly_salary,  career_championships, coachStatus);
	}

	public boolean coach_delete(int coachID)
	{
		return coach.coach_record_delete(coachID);
	}
	public boolean coach_update(int coach_ID, String schoolCode, String last_name, String first_name, LocalDate contract_start, LocalDate contract_end, double monthly_salary, int career_championships, coach_status coachStatus)
	{
		coach newCoach = new coach( coach_ID,  schoolCode,  last_name,  first_name,  contract_start,  contract_end,  monthly_salary,  career_championships, coachStatus);
		return newCoach.coach_record_update(schoolCode,  last_name,  first_name,  contract_start,  contract_end,  monthly_salary,  career_championships, coachStatus);
	}
	
    // method for viewing with filter: viewing suspended coaches

	public static List<coach> viewSuspendedCoaches()
	{
		return coach.viewSuspendedCoaches();
	}


    // method for viewing with filter: viewing coaches with high monthly salaries (more than 70,000)

   public static List<coach> viewCoachesHighSalaries()
   {
	return coach.viewCoachesHighSalaries();
   }


    // method for viewing with filter: viewing coaches whose contracts started in the last 5 years

   public static List<coach> viewNewCoaches()
   {
	return coach.viewNewCoaches();
   }

   //reports

    public List<teamreport> team_performance_report(int year){
		return teamreport.viewteamreport(year);
	}
    public List<coachreport> coach_performance_report(int year){
		return coachreport.viewcoachreport(year);
	}
    public List<matchreport> match_performance_report(int year, int month){
		return matchreport.viewmatchreport(year,month);
	}
    public List<topplayer> player_performance_report(int year, int month){
		return topplayer.viewtopplayerreport(year,month);
	}
}

    
