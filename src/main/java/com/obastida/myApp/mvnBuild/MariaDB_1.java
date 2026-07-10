package com.obastida.myApp.mvnBuild;

import java.sql.*;
import java.io.*;

public class MariaDB_1 {
	// Declaring instance fields
	private String rawCSVPath;

	// Constructor to initiate instance field
	public MariaDB_1 (String param) {
		rawCSVPath = param;
	}

	// Method to execute
	public void execute () throws SQLException {
		// Working directory
		String cwd = System.getProperty("user.dir");

		// Database URL
		String dbURL = "jdbc:mariadb://127.0.0.1:3306/medChemDB?user=u0_a171&password=science&allowMultiQueries=true";

		// POTENTIALLY have a Linux command shell initiated here to "turn on"/open MariaDB in order for the database to accept the forthcoming commands

		// Establish connection to the database
		Connection conn = null;
		// Make a 'PreparedStatement' object
		PreparedStatement statement = null;
		try {
			// Connect to the database
			conn = DriverManager.getConnection(dbURL);
			
			// Disable 'AutoCommit' in order to send batch, or, 'transaction' SQL commands
			conn.setAutoCommit(false);
			System.out.println("\n\n\nConnected.\n\n\n");

// START SQL CODE
//****************************************************************************************************************************
			// Individual SQL commands - to make debugging and making sense of the code easier
			String createUserSpecificTable = "DROP TABLE IF EXISTS myTable;CREATE TABLE myTable(1H VARCHAR(500), 2H VARCHAR(500), 3H VARCHAR(500), 4H VARCHAR(500), 5H VARCHAR(500), 6H VARCHAR(500), 7H VARCHAR(500), 8H VARCHAR(500), 9H VARCHAR(500), 10H VARCHAR(500), 11H VARCHAR(500), 12H VARCHAR(500), 13H VARCHAR(500), 14H VARCHAR(500), 15H VARCHAR(500), 16H VARCHAR(500), 17H VARCHAR(500), 18H VARCHAR(500), 19H VARCHAR(500), 20H VARCHAR(500), 21H VARCHAR(500), 22H VARCHAR(500), 23H VARCHAR(500), 24H VARCHAR(500), 25H VARCHAR(500), 26H VARCHAR(500), 27H VARCHAR(500), 28H VARCHAR(500), 29H VARCHAR(500), 30H VARCHAR(500), 31H VARCHAR(500), 32H VARCHAR(500), 33H VARCHAR(500), 34H VARCHAR(500), 35H VARCHAR(500));";
			String loadActualDataFromCSV = "LOAD DATA INFILE '" + rawCSVPath + "' INTO TABLE myTable FIELDS TERMINATED BY '|' LINES TERMINATED BY '\\n';";
			String addUniqueColumnToMyTable = "DROP INDEX IF EXISTS u ON myTable;ALTER IGNORE TABLE myTable ADD UNIQUE INDEX u(5H);"; // 'myTable' is the user-provided SQL table; column '5H' contains the chemical names and these must be unique
			String dropUnnecessaryColumns = "ALTER TABLE myTable DROP COLUMN 1H, DROP COLUMN 2H, DROP COLUMN 3H, DROP COLUMN 4H;ALTER TABLE myTable DROP COLUMN 6H, DROP COLUMN 7H, DROP COLUMN 8H, DROP COLUMN 9H, DROP COLUMN 10H, DROP COLUMN 11H, DROP COLUMN 12H, DROP COLUMN 13H, DROP COLUMN 15H, DROP COLUMN 16H, DROP COLUMN 17H, DROP COLUMN 18H, DROP COLUMN 19H, DROP COLUMN 20H, DROP COLUMN 21H, DROP COLUMN 22H, DROP COLUMN 23H, DROP COLUMN 24H, DROP COLUMN 25H, DROP COLUMN 26H, DROP COLUMN 27H, DROP COLUMN 28H, DROP COLUMN 29H, DROP COLUMN 30H, DROP COLUMN 31H, DROP COLUMN 32H, DROP COLUMN 33H, DROP COLUMN 34H, DROP COLUMN 35H;"; // NOTE: I didn't drop column 5H or 14H since it contains the compound name and the actual response variable data I'm after respectively

			// Trying to convert scientific notation entries into "normal" number format
			//String convertDataColumnToNumberType = "ALTER TABLE myTable MODIFY 14H DECIMAL(50,7);";

			// Now that user-provided table has been trimmed and reduced to only 2 columns (chemical name and delta T), time to write this to a CSV file for downstream chemical property acquisition via my 'scraper' custom class
			String nameAndDeltaTOnlyCSVWriter = "SELECT * FROM myTable INTO OUTFILE '" + cwd + File.separator + "myTableForArchive.csv" + "' FIELDS TERMINATED BY '|' LINES TERMINATED BY '\\n';";

			/* !!! THIS WILL BE ONE OF THE LAST STEPS THAT WILL GO IN 'scraper.java' THAT WILL BE DONE ONCE ALL PHYICAL AND CHEMICAL PROPERTIES HAVE BEEN ACQUIRED: String pasteElimDuplAndExport = "DROP INDEX IF EXISTS i ON compoundInfo;REPLACE INTO compoundInfo(Compound,deltaT) SELECT * FROM myTable;ALTER IGNORE TABLE compoundInfo ADD UNIQUE INDEX i(Compound);DROP TABLE myTable;";*/
//****************************************************************************************************************************
// END SQL CODE

			// Command for inserting data from a csv file into Mariadb
			String sqlCommandPackage = createUserSpecificTable + loadActualDataFromCSV + addUniqueColumnToMyTable +dropUnnecessaryColumns + nameAndDeltaTOnlyCSVWriter;
			// Now I need to wrap the above string that contains the actual SQL commands into something that SQL can directly process
			statement = conn.prepareStatement(sqlCommandPackage);
	
			// Now actually execute the sql command prepared above
			statement.executeUpdate();

			// The 'commit' method finally submits all of the above bundled SQL commands to MariaDB
			conn.commit();
// END of reading and loading the file into MariaDB **************************************************************************
			//System.out.println(sqlCommandPackage);
			System.out.println("Disconnected.\n\n\n");
		} // END of 'try' block for load execution
		catch (SQLException e){
			System.out.println("\n\n\nNot connected.");

			e.printStackTrace();
			
			// If any of the SQL commands should fail for whatever reason, abort all commands and 'rollback' to the database's previous state
			conn.rollback();

			e.printStackTrace();
		}
		// Do not need this exception since I'm not readig a file via Java but instead making use of the 'INFILE' command
		/*catch (IOException ex) {
			ex.printStackTrace();
		}*/
		finally { // Remember, anything in the 'finally' block is ALWAYS executed, so it serves as a 'cleanup code' repository for closing connections and the such whether an exception was triggered or not
			// Disconnect from the database
			statement.close(); // Closes the 'PreparedStatement' object
			conn.setAutoCommit(true);
			conn.close();
		}
	} // END method 'execute'

} // END class 'MariaDB_1'
