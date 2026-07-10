package com.obastida.myApp.mvnBuild;

import java.io.FileNotFoundException;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import static java.lang.System.exit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.util.logging.Level;                                                                                                import java.util.logging.Logger;

import org.apache.commons.math3.stat.descriptive.*; //-> beyond "descriptive" are the classes I actually need to appeal to
//import org.apache.commons.math3.fitting.PolynomialCurveFitter; maven build couldn't find this class but worked w/'-cp' method
import org.apache.commons.math3.fitting.*; //-> beyond "fitting" are the classes I actually need to appeal to
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.apache.commons.math3.linear.*;

public class MathTester {

	// Static method to create a 2-D matrix
	public static double[][] create2DdoubleMatrixFromFile(Path path) throws IOException {
        	return Files.lines(path)
                	.map((l) -> l.trim().split("\\|"))
        		.map((sa) -> Stream.of(sa).mapToDouble(Double::parseDouble).toArray())
                	.toArray(double[][]::new);
	} // END static method 'create2DdoubleMatrixFromFile'
// ***********************************************************************************************************************

	public static void main (String[] args) throws IOException {
		// Establishing working directory
		String cwdFilePath = System.getProperty("user.dir");

		// Error trapping/catching an exception of sorts if the user doesn't provide an input file
		if (args.length < 1) {
            		Logger.getLogger(MathTester.class.getName()).log(Level.SEVERE, "Missing input file", "MathTester datafilename");
			exit(1);
        	}

		// Acquiring input file from the command line prompt - CHANGE 'args[0]' BELOW TO CSV OUTPUT FROM APACHE POI WORK
		// THIS IS WHAT WAS INITIALLY HERE: String fileName = args[0]; -> INITIALLY REFERS TO INPUT CSV FILE
		// NEW CODE TO ACCOMODATE APACHE POI'S EXCEL-TO-CSV WORK:
		// Call input Excel file:
		String fileName = args[0];
		// Create dedicated variable for holding Excel file location:
		String xlFilePath = cwdFilePath + File.separator + fileName;
		// Declare and activate object to convert Excel file to csv file:
		xl2csv fileToConvert = new xl2csv(xlFilePath, cwdFilePath);
		fileToConvert.convert(); // Converts Excel file to csv file

		// Load newly-made csv file (newly made from above's 'xl2csv' custom class) into MariaDB to eliminate column headings I don't care about, eliminate duplicate records, print out a csv file with only the pertinent scientific data (what's going to be number crunched below) and modify a table with the desired column headings; newly made file is called 'csvData.csv'
		MariaDB_1 myDB = new MariaDB_1(cwdFilePath + File.separator + "csvData.csv");		
		try { // The following 'execute' method throws a 'SQLException' and so it must be in a 'try' block even when the method is summoned as it is here
			myDB.execute();
		}
		catch (Exception e) {
			System.out.println("\n\n\nSQLException thrown for 'execute' method.\n\n\n");

			e.printStackTrace();
		}

		// Retrieving data from PubChem NIH database
		// My object and method call is: scraper_object.scrape()
		scraper myScraper = new scraper("myTableForArchive.csv");
		try { // 'scraper' class triggers an 'IOException' so I need this 'try' block
			myScraper.scrape();
		}
		catch (IOException ex) {
			System.out.println("\n\n\n\n\n!!! TROUBLE WITH LINKING SCRAPER !!!\n\n\n\n\n");
		}

		// Creating output name template; 1st parameter is user-specified output name, but if user doesn't provide such a name, the program will assign the generic name of "output"
		String outPrefix = args.length > 1 ? args[1] : "out";

		// Make summary output file
		PrintWriter outputSummary = new PrintWriter(cwdFilePath + File.separator + "OUTPUT-summary_info.txt", "UTF-8");

		// Acquire regression-ready files (provided by 'scraper' class at this point) and their directory paths for use downstream
		String allPropsFound = cwdFilePath + File.separator + "FORML_allPropsFound.txt";
		String forPropsFoundAndNotFound = cwdFilePath + File.separator + "FORML_forPropsFoundAndNotFound.txt";
		String foundButNoLogP = cwdFilePath + File.separator + "FORML_foundButNoLogP.txt";

		// Defining terms for each of the above data sets (recall, some are missing 'LogP')
		outputSummary.println("allPropsFound:\n1ST TERM COEFFICIENT: CST\n2ND TERM COEFFICIENT: PSA\n3RD TERM COEFFICIENT: H-BOND DONOR\n4TH TERM COEFFICIENT: H-BOND ACCEPTOR\n5TH TERM COEFFICIENT: LOGP\n6TH TERM COEFFICIENT: MW\n7TH TERM COEFFICIENT: # Phe RINGS\n8TH TERM COEFFICIENT: # DOUBLE BONDS\n9TH TERM COEFFICIENT: # Cl\n10TH TERM COEFFICIENT: # Fl\n11TH TERM COEFFICIENT: # O\n12TH TERM COEFFICIENT: # N\n\nforPropsFoundAndNotFound and foundButNoLogP:\n1ST TERM COEFFICIENT: CST\n2ND TERM COEFFICIENT: PSA\n3RD TERM COEFFICIENT: H-BOND DONOR\n4TH TERM COEFFICIENT: H-BOND ACCEPTOR\n5TH TERM COEFFICIENT: MW\n6TH TERM COEFFICIENT: # Phe RINGS\n7TH TERM COEFFICIENT: # DOUBLE BONDS\n8TH TERM COEFFICIENT: # Cl\n9TH TERM COEFFICIENT: # Fl\n10TH TERM COEFFICIENT: # O\n11TH TERM COEFFICIENT: # N\n\n");


		// Print each data set's (allPropsFound, forPropsFoundAndNotFound ...) equation to summary file; recall the coefficients exists as a 2D array
		/*outputSummary.println(MathTester.regression(allPropsFound));
		outputSummary.println(MathTester.regression(forPropsFoundAndNotFound));
		outputSummary.println(MathTester.regression(foundButNoLogP));*/
		// Printing 'allPropsFound' coefficients:
		String equationAllPropsFound = "FRET = " + MathTester.regression(allPropsFound)[0][0] + " + ";
		outputSummary.println("'allPropsFound' equation:");
		for (int q = 1; q < 11; q++) { // Cycling through 2D array's rows
			equationAllPropsFound = equationAllPropsFound + "(" + MathTester.regression(allPropsFound)[q][0] + ")x" + q  + " + ";
		}

		equationAllPropsFound = equationAllPropsFound + "(" + MathTester.regression(allPropsFound)[11][0] + ")x11\n\n";

		// Print 'allPropsFound' equation to output summary file
		outputSummary.println(equationAllPropsFound);

		// Close outputSummary file writer
		outputSummary.close();
		
	} // END of 'main'

// ***************************************************************************************************************************

	public static double [][] regression(String csvFileName) {

		// Variables needed for working with the downstream generated 2-D matrices that make up the data
		int maxfields = 0;
        	double[][] data = null;
        	
		try {
            		// Calling static method (belongs to this very home class) to turn data file into a 2-D array
			data = create2DdoubleMatrixFromFile(Paths.get(csvFileName));
		}
		catch (IOException ex) {
			Logger.getLogger(MathTester.class.getName()).log(Level.SEVERE, null, ex);
		}

		// Above 2-D array neeeds to be modified: here I keep the same array dimensions (rows as well as columns) but I need to populate the first column with '1's and the remaining columns are to be populated wih the predictor variables values
		// DIAGNOSTIC
		// Prints out the number of rows in the 2-D array
		//System.out.println("Number of rows: " + data.length);
		// Prints out the number of columns in the 2-D array
		//System.out.println("Number of columns: " + data[0].length);


		// 2-D array corresponding to the 'X' matrix (note, you haven't made any matrix objects at this point yet):
		double [][] XArray = new double [data.length][data[0].length];
		
		// Populate the above array with the '1's in the 1st column only, other columns are populated with '0's
		for (int i = 0; i < data.length; i++){
			XArray [i][0] = 1;
		}	

		// Read select/offset data from original data 2D array and populate to XArray that presently only contains 1s
		for (int k = 0; k < data.length; k++){
			for (int t = 0; t < (data[0].length - 1); t++){
				XArray [k][t + 1] = data [k][t];
			}
		}

		// Creating Apache Commons Math matrix object of original data
		RealMatrix m = new Array2DRowRealMatrix(data);

		// Creating Apache Commons Math matrix object of XArray
		RealMatrix XArray_matrix_object = new Array2DRowRealMatrix(XArray);
		RealMatrix XArray_transpose_matrix_object = new Array2DRowRealMatrix();

		// DIAGNOSTIC
		/*System.out.println("\nOriginal data matrix: " + m);*/
		//System.out.println("X matrix aka XArray matrix: " + XArray_matrix_object);
		XArray_transpose_matrix_object = XArray_matrix_object.transpose();
		//System.out.println("X' aka Transpose of XArray: " + XArray_transpose_matrix_object);
		//System.out.println("\n");

		// Multiply X' and X together - yes, order of multiplication does matter!
		RealMatrix X_and_XTranspose_product_matrix_object = new Array2DRowRealMatrix();
		X_and_XTranspose_product_matrix_object = XArray_transpose_matrix_object.multiply(XArray_matrix_object);

		// DIAGNOSTIC
		//System.out.println("Product of X' and X - multiplication order is important: " + X_and_XTranspose_product_matrix_object);

		// Obtain inverse of X' and X
		RealMatrix X_and_XTranspose_product_inverse_matrix_object = new Array2DRowRealMatrix();
		X_and_XTranspose_product_inverse_matrix_object = new LUDecomposition(X_and_XTranspose_product_matrix_object).getSolver().getInverse();

		// DIAGNOSTIC
		//System.out.println("X' and X product's inverse: " + X_and_XTranspose_product_inverse_matrix_object);

		// Obtain the Y matrix (really it's just a 1D array) containing the response variables
		// First make a 1D array containing rhe values
		double [] YArray= new double [data.length];
		// Now populate the YArray with the actual response variable values
		for (int u = 0; u < data.length; u++){
                        YArray [u] = data [u][data[0].length - 1];
		}

		RealMatrix YArray_matrix_object = new Array2DRowRealMatrix(YArray);

		// DIAGNOSTIC
		/*System.out.println("Y matrix: " + YArray_matrix_object);
		System.out.println("\n");*/

		// Now multiply X'X inverse with X' - the order is important
		RealMatrix XTranspose_and_X_product_inversed_times_XArray_matrix_object = X_and_XTranspose_product_inverse_matrix_object.multiply(XArray_transpose_matrix_object);
		// Next multiply the above immediate matrix dot product with the Y matrix
		RealMatrix coefficients = XTranspose_and_X_product_inversed_times_XArray_matrix_object.multiply(YArray_matrix_object);

		// Convert 'coefficients' RealMatrix object defined immediately above to a 1D array
		double [][] coefficientsAsArray = coefficients.getData();

		return coefficientsAsArray;

		// DIAGNOSTIC
		//System.out.println("Coefficients: " + coefficients);

	} // END static method 'regression'

} // END of class
