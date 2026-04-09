/*
 * Template JAVA User Interface
 * =============================
 *
 * Database Management Systems
 * Department of Computer Science &amp; Engineering
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 *
 */


import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.ArrayList;
import java.lang.Math;

/**
 * This class defines a simple embedded SQL utility class that is designed to
 * work with PostgreSQL JDBC drivers.
 *
 */
public class AirlineManagement {

   // reference to physical database connection.
   private Connection _connection = null;

   // handling the keyboard inputs through a BufferedReader
   // This variable can be global for convenience.
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   /**
    * Creates a new instance of AirlineManagement
    *
    * @param hostname the MySQL or PostgreSQL server hostname
    * @param database the name of the database
    * @param username the user name used to login to the database
    * @param password the user login password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public AirlineManagement(String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         // constructs the connection URL
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         // obtain a physical connection
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }//end catch
   }//end AirlineManagement

   /**
    * Method to execute an update SQL statement.  Update SQL instructions
    * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
    *
    * @param sql the input SQL string
    * @throws java.sql.SQLException when update failed
    */
   public void executeUpdate (String sql) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the update instruction
      stmt.executeUpdate (sql);

      // close the instruction
      stmt.close ();
   }//end executeUpdate

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and outputs the results to
    * standard out.
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int executeQueryAndPrintResult (String query) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the query instruction
      ResultSet rs = stmt.executeQuery (query);

      /*
       ** obtains the metadata object for the returned result set.  The metadata
       ** contains row and column info.
       */
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      // iterates through the result set and output them to standard out.
      boolean outputHeader = true;
      while (rs.next()){
		 if(outputHeader){
			for(int i = 1; i <= numCol; i++){
			System.out.print(rsmd.getColumnName(i) + "\t");
			}
			System.out.println();
			outputHeader = false;
		 }
         for (int i=1; i<=numCol; ++i)
            System.out.print (rs.getString (i) + "\t");
         System.out.println ();
         ++rowCount;
      }//end while
      stmt.close();
      return rowCount;
   }//end executeQuery

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and returns the results as
    * a list of records. Each record in turn is a list of attribute values
    *
    * @param query the input query string
    * @return the query result as a list of records
    * @throws java.sql.SQLException when failed to execute the query
    */
   public List<List<String>> executeQueryAndReturnResult (String query) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the query instruction
      ResultSet rs = stmt.executeQuery (query);

      /*
       ** obtains the metadata object for the returned result set.  The metadata
       ** contains row and column info.
       */
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      // iterates through the result set and saves the data returned by the query.
      boolean outputHeader = false;
      List<List<String>> result  = new ArrayList<List<String>>();
      while (rs.next()){
        List<String> record = new ArrayList<String>();
		for (int i=1; i<=numCol; ++i)
			record.add(rs.getString (i));
        result.add(record);
      }//end while
      stmt.close ();
      return result;
   }//end executeQueryAndReturnResult

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and returns the number of results
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int executeQuery (String query) throws SQLException {
       // creates a statement object
       Statement stmt = this._connection.createStatement ();

       // issues the query instruction
       ResultSet rs = stmt.executeQuery (query);

       int rowCount = 0;

       // iterates through the result set and count nuber of results.
       while (rs.next()){
          rowCount++;
       }//end while
       stmt.close ();
       return rowCount;
   }

   /**
    * Method to fetch the last value from sequence. This
    * method issues the query to the DBMS and returns the current
    * value of sequence used for autogenerated keys
    *
    * @param sequence name of the DB sequence
    * @return current value of a sequence
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int getCurrSeqVal(String sequence) throws SQLException {
	Statement stmt = this._connection.createStatement ();

	ResultSet rs = stmt.executeQuery (String.format("Select currval('%s')", sequence));
	if (rs.next())
		return rs.getInt(1);
	return -1;
   }

   /**
    * Method to close the physical connection if it is open.
    */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }//end if
      }catch (SQLException e){
         // ignored.
      }//end try
   }//end cleanup

   /**
    * The main execution method
    *
    * @param args the command line arguments this inclues the <mysql|pgsql> <login file>
    */
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            AirlineManagement.class.getName () +
            " <dbname> <port> <user>");
         return;
      }//end if

      Greeting();
      AirlineManagement esql = null;
      try{
         // use postgres JDBC driver.
         Class.forName ("org.postgresql.Driver").newInstance ();
         // instantiate the AirlineManagement object and creates a physical
         // connection.
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new AirlineManagement (dbname, dbport, user, "");

         boolean keepon = true;
         while(keepon) {
            // These are sample SQL statements
            System.out.println("MAIN MENU");
            System.out.println("---------");
            System.out.println("1. Create user");
            System.out.println("2. Log in");
            System.out.println("9. < EXIT");
            String authorisedUser = null;
            switch (readChoice()){
               case 1: CreateUser(esql); break;
               case 2: authorisedUser = LogIn(esql); break;
               case 9: keepon = false; break;
               default : System.out.println("Unrecognized choice!"); break;
            }//end switch
            if (authorisedUser != null) {
              boolean usermenu = true;
              while(usermenu) {
                System.out.println("MAIN MENU");
                System.out.println("---------");

                //**the following functionalities should only be able to be used by Management**
                System.out.println("1. View Flights");
                System.out.println("2. View Flight Seats");
                System.out.println("3. View Flight Status");
                System.out.println("4. View Flights of the day");  
                System.out.println("5. View Full Order ID History");
                System.out.println("6.  View Reservation Info");
                System.out.println("7.  View Plane Info");
                System.out.println("8.  View Technician Repairs");
                System.out.println("9.  View Plane Repairs (date range)");
                System.out.println("10. View Flight Stats (date range)");
                System.out.println(".........................");

                //**the following functionalities should only be able to be used by customers**
                System.out.println("11. Search Flights");
                System.out.println("12. Find Ticket Cost");
                System.out.println("13. Find Airplane Type");
                System.out.println("14. Make Reservation");
                System.out.println(".........................");

                //**the following functionalities should ony be able to be used by Pilots**
                System.out.println("15. Maintenace Request");
                System.out.println("16. Add Repair Entry");
                System.out.println(".........................");

               //**the following functionalities should ony be able to be used by Technicians**
                System.out.println("17. Add Maintenance Request");
                System.out.println(".........................");

                System.out.println("20. Log out");
                switch (readChoice()){
                  case 1: viewFlightSchedule(esql, authorisedUser); break;
                  case 2: viewFlightSeats(esql, authorisedUser); break;
                  case 3: viewFlightStatus(esql, authorisedUser); break;
                  case 4: viewFlightsOfDay(esql, authorisedUser); break;
                  case 5: viewFullOrderIDHistory(esql, authorisedUser); break;
                  case 6: viewReservationInfo(esql, authorisedUser); break;
                  case 7: viewPlaneInfo(esql, authorisedUser); break;
                  case 8: viewTechnicianRepairs(esql, authorisedUser); break;
                  case 9: viewPlaneRepairs(esql, authorisedUser); break;
                  case 10: viewFlightStats(esql, authorisedUser); break;
                  case 11: searchFlights(esql, authorisedUser); break;
                  case 12: findTicketCost(esql, authorisedUser); break;
                  case 13: findAirplaneType(esql, authorisedUser); break;
                  case 14: makeReservation(esql, authorisedUser); break;
                  case 15: viewPilotRequests(esql, authorisedUser); break;
                  case 16: addRepairEntry(esql, authorisedUser); break;
                  case 17: addMaintenanceRequest(esql, authorisedUser); break;

                   case 20: usermenu = false; break;
                   default : System.out.println("Unrecognized choice!"); break;
                }
              }
            }
         }//end while
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         // make sure to cleanup the created table and close the connection.
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }//end if
         }catch (Exception e) {
            // ignored.
         }//end try
      }//end try
   }//end main

   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "              User Interface      	               \n" +
         "*******************************************************\n");
   }//end Greeting

   /*
    * Reads the users choice given from the keyboard
    * @int
    **/
   public static int readChoice() {
      int input;
      // returns only if a correct value is given.
      do {
         System.out.print("Please make your choice: ");
         try { // read the integer, parse it and break.
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }//end try
      }while (true);
      return input;
   }//end readChoice

   /*
    * Creates a new user
    **/
   
public static void CreateUser(AirlineManagement esql) {
    try {
        System.out.print("Enter first name: ");
        String firstName = in.readLine();
        System.out.print("Enter last name: ");
        String lastName = in.readLine();
        System.out.print("Enter phone number: ");
        String phoneNum = in.readLine();

        String role = "";
        while (true) {
            System.out.print("Enter role (management/customer/technician/pilot): ");
            role = in.readLine().toLowerCase().trim();
            if (role.equals("customer") || role.equals("management") || role.equals("pilot") || role.equals("technician")) {
                break;
            }
            System.out.println("Invalid role. Please enter one of: customer, management, pilot, technician.");
        }

        String userQuery = String.format(
            "INSERT INTO Users (FirstName, LastName, Phone, Role) VALUES ('%s', '%s', '%s', '%s');",
            firstName, lastName, phoneNum, role
        );
        esql.executeUpdate(userQuery);

        System.out.println("User created with role: " + role);
    } catch (Exception e) {
        System.err.println(e.getMessage());
    }
}

//end CreateUser


   /*
    * Check log in credentials for an existing user
    * @return User login or null is the user does not exist
    **/
   public static String LogIn(AirlineManagement esql){
   try {
      System.out.print("Enter phone number: ");
      String phoneNum = in.readLine();

      String query = String.format(
         "SELECT * FROM Users WHERE phone = '%s';", phoneNum
      );
      int userNum = esql.executeQuery(query);
      if (userNum > 0) {
         System.out.println("You have logged in!");
         return phoneNum;
      } else {
         System.out.println("Wrong phone number!");
         return null;
      }
   }
   catch (Exception e) {
      System.err.println(e.getMessage());
      return null;
   }
}

   //end

// Rest of the functions definition go in here

   public static boolean isManagement(AirlineManagement esql, String login) throws Exception {
      String roleQuery = String.format("SELECT role FROM Users WHERE phone = '%s';", login);
      List<List<String>> roleResult = esql.executeQueryAndReturnResult(roleQuery);
      return (!roleResult.isEmpty() && roleResult.get(0).get(0).equalsIgnoreCase("management"));
   }
   public static boolean isTechnician(AirlineManagement esql, String login) throws Exception {
      String roleQuery = String.format("SELECT role FROM Users WHERE phone = '%s';", login);
      List<List<String>> roleResult = esql.executeQueryAndReturnResult(roleQuery);
      return (!roleResult.isEmpty() && roleResult.get(0).get(0).equalsIgnoreCase("technician"));
   }

   public static boolean isCustomer(AirlineManagement esql, String login) throws Exception {
      String roleQuery = String.format("SELECT role FROM Users WHERE phone = '%s';", login);
      List<List<String>> roleResult = esql.executeQueryAndReturnResult(roleQuery);
      return (!roleResult.isEmpty() && roleResult.get(0).get(0).equalsIgnoreCase("customer"));
   }

   public static boolean isPilot(AirlineManagement esql, String login) throws Exception {
      String roleQuery = String.format("SELECT role FROM Users WHERE phone = '%s';", login);
      List<List<String>> roleResult = esql.executeQueryAndReturnResult(roleQuery);
      return (!roleResult.isEmpty() && roleResult.get(0).get(0).equalsIgnoreCase("pilot"));
   }

   public static String normalizePhone(String phone){
      return phone.replaceAll("\\D+", "");
   }

   public static void viewFlightSchedule(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();
         String query = String.format(
               "SELECT S.DayOfWeek, S.DepartureTime, S.ArrivalTime " +
               "FROM Schedule S WHERE S.FlightNumber = '%s' " +
               "ORDER BY CASE S.DayOfWeek " +
               "WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3 " +
               "WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 " +
               "WHEN 'Saturday' THEN 6 WHEN 'Sunday' THEN 7 ELSE 8 END;", 
               flightNo
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewFlightSeats(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();
         System.out.print("Enter flight date in this format(YYYY-MM-DD): ");
         String flightDate = in.readLine();

         String query = String.format(
               "SELECT FI.FlightNumber, FI.FlightDate, FI.SeatsTotal, FI.SeatsSold, " +
               "(FI.SeatsTotal - FI.SeatsSold) AS SeatsAvailable " +
               "FROM FlightInstance FI WHERE FI.FlightNumber = '%s' AND FI.FlightDate = '%s';",
               flightNo, flightDate
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   
   public static void viewFlightStatus(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();
         System.out.print("Enter flight date in this format(YYYY-MM-DD): ");
         String flightDate = in.readLine();

         String query = String.format(
               "SELECT FI.FlightNumber, FI.FlightDate, FI.DepartedOnTime, FI.ArrivedOnTime " +
               "FROM FlightInstance FI WHERE FI.FlightNumber = '%s' AND FI.FlightDate = '%s';",
               flightNo, flightDate
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewFlightsOfDay(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter date in this format(YYYY-MM-DD): ");
         String flightDate = in.readLine();

         String query = String.format(
               "SELECT FI.FlightNumber, F.DepartureCity, F.ArrivalCity, FI.FlightDate, S.DepartureTime, S.ArrivalTime " +
               "FROM FlightInstance FI " +
               "JOIN Flight F ON FI.FlightNumber = F.FlightNumber " +
               "JOIN Schedule S ON FI.FlightNumber = S.FlightNumber " +
               "WHERE FI.FlightDate = '%s';",
               flightDate
         );
         esql.executeQueryAndPrintResult(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewFullOrderIDHistory(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();
         System.out.print("Enter flight date in this format(YYYY-MM-DD): ");
         String flightDate = in.readLine();

         String query = String.format(
               "SELECT R.ReservationID, C.FirstName, C.LastName, R.Status " +
               "FROM Reservation R " +
               "JOIN FlightInstance FI ON R.FlightInstanceID = FI.FlightInstanceID " +
               "JOIN Customer C ON R.CustomerID = C.CustomerID " +
               "WHERE FI.FlightNumber = '%s' AND FI.FlightDate = '%s';",
               flightNo, flightDate
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewReservationInfo(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter reservation ID: ");
         String reservationID = in.readLine();

         String query = String.format(
               "SELECT C.FirstName, C.LastName, C.Gender, C.DOB, C.Address, C.Phone, C.Zip " +
               "FROM Reservation R " +
               "JOIN Customer C ON R.CustomerID = C.CustomerID " +
               "WHERE R.ReservationID = '%s';", reservationID
         );
         esql.executeQueryAndPrintResult(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewPlaneInfo(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter plane ID: ");
         String planeID = in.readLine();

         String query = String.format(
            "SELECT PlaneID, Make, Model, Year, " +
            "EXTRACT(YEAR FROM AGE(CURRENT_DATE, (Year || '-01-01')::DATE)) AS Age, LastRepairDate " +
            "FROM Plane WHERE PlaneID = '%s';", planeID);
         esql.executeQueryAndPrintResult(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewTechnicianRepairs(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter technician ID: ");
         String techID = in.readLine();

         String query = String.format(
               "SELECT RepairID, PlaneID, RepairCode, RepairDate " +
               "FROM Repair WHERE TechnicianID = '%s' ORDER BY RepairDate DESC;", techID
         );
         esql.executeQueryAndPrintResult(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void viewPlaneRepairs(AirlineManagement esql, String login) {
      try {
         if (!(isManagement(esql, login) || isTechnician(esql, login))) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter plane ID: ");
         String planeID = in.readLine();
         System.out.print("Enter start date in this format(YYYY-MM-DD): ");
         String startDate = in.readLine();
         System.out.print("Enter end date in this format(YYYY-MM-DD): ");
         String endDate = in.readLine();

         String query = String.format(
               "SELECT RepairDate, RepairCode " +
               "FROM Repair WHERE PlaneID = '%s' " +
               "AND RepairDate BETWEEN '%s' AND '%s' ORDER BY RepairDate DESC;",
               planeID, startDate, endDate
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   public static void viewFlightStats(AirlineManagement esql, String login) {
      try {
         if (!isManagement(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();
         System.out.print("Enter start date in this format(YYYY-MM-DD): ");
         String startDate = in.readLine();
         System.out.print("Enter end date in this format(YYYY-MM-DD): ");
         String endDate = in.readLine();

         String query = String.format(
               "SELECT COUNT(*) AS TotalDays, " +
               "SUM(CASE WHEN DepartedOnTime THEN 1 ELSE 0 END) AS DepartedOnTimeCount, " +
               "SUM(CASE WHEN ArrivedOnTime THEN 1 ELSE 0 END) AS ArrivedOnTimeCount, " +
               "SUM(SeatsSold) AS TotalSold, SUM(SeatsTotal - SeatsSold) AS TotalUnsold " +
               "FROM FlightInstance " +
               "WHERE FlightNumber = '%s' " +
               "AND FlightDate BETWEEN '%s' AND '%s';",
               flightNo, startDate, endDate
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void searchFlights(AirlineManagement esql, String login) {
      try {
         if (!isCustomer(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter departure city: ");
         String depCity = in.readLine();
         System.out.print("Enter destination city: ");
         String arrCity = in.readLine();
         System.out.print("Enter flight date in this format(YYYY-MM-DD): ");
         String date = in.readLine();

         String query = String.format(
            "SELECT F.FlightNumber, S.DepartureTime, S.ArrivalTime, " +
            "FI.NumOfStops, " +
            "ROUND(100.0 * SUM(CASE WHEN FI.DepartedOnTime THEN 1 ELSE 0 END)/COUNT(*),2) AS OnTimePercent " +
            "FROM Flight F " +
            "JOIN Schedule S ON F.FlightNumber = S.FlightNumber " +
            "JOIN FlightInstance FI ON F.FlightNumber = FI.FlightNumber " +
            "WHERE F.DepartureCity = '%s' AND F.ArrivalCity = '%s' AND FI.FlightDate = '%s' " +
            "GROUP BY F.FlightNumber, S.DepartureTime, S.ArrivalTime, FI.NumOfStops;",
            depCity, arrCity, date
        );

         int count = esql.executeQueryAndPrintResult(query);
         if (count == 0) {
            System.out.println("No flihhts found");
        }
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void findTicketCost(AirlineManagement esql, String login) {
      try {
         if (!isCustomer(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();

         String query = String.format(
               "SELECT TicketCost FROM FlightInstance WHERE FlightNumber = '%s';", flightNo
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void findAirplaneType(AirlineManagement esql, String login) {
      try {
         if (!isCustomer(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }
         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();

         String query = String.format(
               "SELECT P.Make, P.Model FROM Flight F JOIN Plane P ON F.PlaneID = P.PlaneID WHERE F.FlightNumber = '%s';"
               , flightNo
         );
         esql.executeQueryAndPrintResult(query);
      } 
      catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }
   public static void makeReservation(AirlineManagement esql, String login) {
      try {
         if (!isCustomer(esql, login)) {
               System.out.println("You do not have permission for this feature.");
               return;
         }

         System.out.print("Enter your CustomerID: ");
         String customerID = in.readLine();

         System.out.print("Enter flight number: ");
         String flightNo = in.readLine();
         System.out.print("Enter flight date in this format(YYYY-MM-DD): ");
         String flightDate = in.readLine();

         String instQuery = String.format(
               "SELECT FlightInstanceID, SeatsTotal, SeatsSold FROM FlightInstance WHERE FlightNumber = '%s' AND FlightDate = '%s';",
               flightNo, flightDate
         );
         
         String flightInstanceID = instResult.get(0).get(0);
         int seatsTotal = Integer.parseInt(instResult.get(0).get(1));
         int seatsSold = Integer.parseInt(instResult.get(0).get(2));

         String nextIdQuery = "SELECT COALESCE(MAX(CAST(ReservationID AS INTEGER)), 0) + 1 FROM Reservation;";
         List<List<String>> nextIdResult = esql.executeQueryAndReturnResult(nextIdQuery);
         int nextReservationID = Integer.parseInt(nextIdResult.get(0).get(0));

         String status;
         if (seatsSold < seatsTotal) {
               status = "reserved";
               String resQuery = String.format(
                  "INSERT INTO Reservation (ReservationID, CustomerID, FlightInstanceID, Status) " +
                  "VALUES (%d, %s, %s, '%s');",
                  nextReservationID, customerID, flightInstanceID, status
               );
               esql.executeUpdate(resQuery);

               String updateSeats = String.format(
                  "UPDATE FlightInstance SET SeatsSold = SeatsSold + 1 WHERE FlightInstanceID = '%s';",
                  flightInstanceID
               );
               esql.executeUpdate(updateSeats);

               System.out.println("Reservation worked");
         } else {
               status = "waitlist";
               String waitlistQuery = String.format(
                  "INSERT INTO Reservation (ReservationID, CustomerID, FlightInstanceID, Status) " +
                  "VALUES (%d, %s, %s, '%s');",
                  nextReservationID, customerID, flightInstanceID, status
               );
               esql.executeUpdate(waitlistQuery);
               System.out.println("Flight is full. You have been added to the waitlist.");
         }
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
}
   public static void viewPilotRequests(AirlineManagement esql, String login) {
         try {
            if (!isTechnician(esql, login)) {
                  System.out.println("You do not have permission for this feature.");
                  return;
            }
            System.out.print("Enter pilot ID: ");
            String pilotID = in.readLine();

            String query = String.format(
                  "SELECT MR.RequestID, MR.PlaneID, MR.RepairCode, MR.RequestDate " +
                  "FROM MaintenanceRequest MR WHERE MR.PilotID = '%s' ORDER BY MR.RequestDate DESC;", pilotID
            );
            esql.executeQueryAndPrintResult(query);
         } 
         catch (Exception e) {
            System.err.println(e.getMessage());
         }
   }
   public static void addRepairEntry(AirlineManagement esql, String login) {
         try {
            if (!isTechnician(esql, login)) {
                  System.out.println("You do not have permission for this feature.");
                  return;
            }
            System.out.print("Enter technician ID: ");
            String technicianID = in.readLine();
            System.out.print("Enter plane ID: ");
            String planeID = in.readLine();
            System.out.print("Enter repair code: ");
            String repairCode = in.readLine();
            System.out.print("Enter repair date in this format(YYYY-MM-DD): ");
            String repairDate = in.readLine();

            String nextIdQuery = "SELECT COALESCE(MAX(RepairID), 0) + 1 FROM Repair;";
            List<List<String>> nextIdResult = esql.executeQueryAndReturnResult(nextIdQuery);
            int nextRepairID = Integer.parseInt(nextIdResult.get(0).get(0));
            
            String query = String.format(
               "INSERT INTO Repair (RepairID, PlaneID, RepairCode, RepairDate, TechnicianID) " +
               "VALUES ('%s', '%s', '%s', TO_DATE('%s', 'YYYY-MM-DD'), '%s');",
               nextRepairID, planeID, repairCode, repairDate, technicianID
            );
            esql.executeUpdate(query);
            System.out.println("Repair added");
         } 
         catch (Exception e) {
            System.err.println(e.getMessage());
         }
      }
   public static void addMaintenanceRequest(AirlineManagement esql, String login) {
         try {
            if (!isPilot(esql, login)) {
                  System.out.println("You do not have permission for this feature.");
                  return;
            }
            System.out.print("Enter pilot ID: ");
            String pilotID = in.readLine();
            System.out.print("Enter plane ID: ");
            String planeID = in.readLine();
            System.out.print("Enter requested repair code: ");
            String repairCode = in.readLine();
            System.out.print("Enter request date in this format(YYYY-MM-DD): ");
            String requestDate = in.readLine();

            String nextIdQuery = "SELECT COALESCE(MAX(RequestID), 0) + 1 FROM MaintenanceRequest;";
            List<List<String>> nextIdResult = esql.executeQueryAndReturnResult(nextIdQuery);
            int nextRequestID = Integer.parseInt(nextIdResult.get(0).get(0));

            String query = String.format(
            "INSERT INTO MaintenanceRequest (RequestID, PlaneID, RepairCode, RequestDate, PilotID) " +
            "VALUES ('%s','%s', '%s', TO_DATE('%s', 'YYYY-MM-DD'), '%s');",
            nextRequestID, planeID, repairCode, requestDate, pilotID
            );

            esql.executeUpdate(query);
            System.out.println("Maintenance request worked.");
         } 
         catch (Exception e) {
            System.err.println(e.getMessage());
         }
      }


}//end AirlineManagement

