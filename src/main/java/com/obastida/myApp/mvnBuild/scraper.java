/* LAST EDITED: 10-07-2020 by Oscar Bastidas */

/* NEED TO:
 1) fix 'main' method so 'DMSO' (first chemical in master list) is included in 'OUTPUT' lists */
package com.obastida.myApp.mvnBuild;


import java.net.HttpURLConnection;                                                                                             import java.net.URL;                                                                                                           //import java.net.URLConnection;
import java.util.regex.*;
import java.io.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Paths;

public class scraper {

	// Declare instance field/variable: in this case, that's the file named 'myTableForArchive.csv'
	private String csvInputFile;

	// Constructor to initialize value of instance field
	public scraper(String paramForScraper) {
		csvInputFile = paramForScraper;
	}
// This static method formats the chemical compound names in a way that Java's URL class can use
// ***************************************************************************************************************************
	public static void chemName (String cwd, String compound, PrintWriter forDataBaseWriter, PrintWriter forNotFoundWriter, PrintWriter forNoLogPWriter, PrintWriter forPropsFoundAndNotFound) throws Exception { // 'compound' is chemical name read from 'myTableForArchive.csv' file

		// DIAGNOSTIC
		System.out.println("\n\n\n\nNOW ANALYZING: " + compound);

		try { // 'try' block for 'MalformedURLException'
			// I will need to format the compound name slightly differently for later use downstream so I'll make a copy of 'compound' right now for that later usage; 'compound2' is what's actually searched for in the synonyms section
			String compound2 = compound;
			// At the end of this processing, I'll need the raw/unformatted name to pass to the final static method; this won't be needed until further downstream, but I need to start passing it at this point
			String compoundRawName = compound;

			// Remove 'Â ' from string IF it is the last 2 characters of the string; 'compound' is what yields the CID list search
			if (compound.substring(compound.length() - 2, compound.length()).contains("Â ")) {
				compound = compound.substring(0, compound.length() - 2);
			}

			// Replace spaces in compound names with '%20', delete 'Â' character so Java can correctly send it to API and eliminate '(+/-)'
			char [] compoundAsChar = compound.toCharArray();

			String subString1 = null;
			String subString2 = null;
			for (int i = 0 ;i < compoundAsChar.length;i++){
				if (compoundAsChar[i] == ' ') {
					subString1 = compound.substring(0, i);
					subString2 = compound.substring((i+1), compound.length());
					compound = subString1 + "%20" + subString2;
					compoundAsChar = compound.toCharArray();
				}

				if (compoundAsChar[i] == 'Â') {

					// DIAGNOSTIC
					System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! IN A HAT !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

					subString1 = compound.substring(0, i);                                                                                         subString2 = compound.substring((i+1), compound.length());
                                        compound = subString1 + subString2;
					compoundAsChar = compound.toCharArray();

					// DIAGNOSTIC
					System.out.println("****************************************************" +  compound + "****************************************************");
				}

				if ((compoundAsChar[i] == '(') && (compoundAsChar[i + 1] == '+') && (compoundAsChar[i + 2] == '/') && (compoundAsChar[i + 3] == '-') && (compoundAsChar[i + 4] == ')') && (compoundAsChar[i + 5] == '-')) {
					subString1 = "";
					subString2 = compound.substring((i + 6), compound.length());
					compound = subString1 + "" + subString2;
					compoundAsChar = compound.toCharArray();
                        	}
			}

			compound = String.valueOf(compoundAsChar); // This 'compound' will be used to obtain the CID output data stream which lists CIDs of all compounds that have the chemical name as part of their synonyms

			// Now modify compound name to ONLY get rid of 'Â' so that I can pass it to the individual 'individualCIDChecker' static method to search for it in the 'synonyms' section of JSON output stream
			char [] compoundAsChar2 = compound2.toCharArray();
			String subString3 = null;
			String subString4 = null;
			for (int i = 0 ;i < compoundAsChar2.length;i++){
				if (compoundAsChar2[i] == 'Â') {
					subString3 = compound2.substring(0, i);
					subString4 = compound2.substring((i+1), compound2.length());
                        		compound2 = subString3 + subString4;
					compoundAsChar2 = compound2.toCharArray();
				}

				if ((compoundAsChar2[i] == '(') && (compoundAsChar2[i + 1] == '+') && (compoundAsChar2[i + 2] == '/') && (compoundAsChar2[i + 3] == '-') && (compoundAsChar2[i + 4] == ')') && (compoundAsChar2[i + 5] == '-')) {
					subString3 = "";
					subString4 = compound2.substring((i + 6), compound2.length());
					compound2 = subString3 + "" + subString4;
					compoundAsChar2 = compound2.toCharArray();
                        	}
			} // END 'for' loop to cycle through each letter in a given compound name in the 'myTableForArchive.csv' file
			
			// Convert compound name to lowercase for uniformity when I execute my search in the JSON page which only needs the 'Â' character eliminated, not the spaces turned to '%20'
			compound2 = String.valueOf(compoundAsChar2).toLowerCase();

			// Deleting trailing spaces that might be left after above processing for 'compound2' for searching synonyms section
			// DIAGNOSTIC
			System.out.println("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW '" + compound2 + "' WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW");
			System.out.println("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW '" + compound2.substring(compound2.length() -1, compound2.length()) + "' WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW");
			char c = compound2.substring(compound2.length() -1, compound2.length()).charAt(0);
			int ascii = (int) c;
			System.out.println("TTTTTTTTTTTTTTTTTTTTTTTTTTT: " + ascii);
			//if (compound2.substring(compound2.length() -1, compound2.length()).matches(" ")) {
			if (ascii == 160) {
				compound2 = compound2.substring(0, compound2.length() - 1);
			}
			//}

			System.out.println("WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW '" + compound2 + "' WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW");

			// DIAGNOSTIC
			//System.out.println(compound);

			// Site URL for first API to obtain the XML list (if it is a list) of the CIDs that may bear the name of the compound in question (this HTTP connection is to generate the 'Output.html' file)
			URL siteUrl = new URL("https://pubchem.ncbi.nlm.nih.gov/rest/pug/compound/name/" + compound.toLowerCase() + "/cids/XML?name_type=word");
			// DIAGNOSTIC
			System.out.println(siteUrl);

			// Preparing connection to first NIH API
			HttpURLConnection conn = (HttpURLConnection) siteUrl.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			conn.setUseCaches (true);
			conn.setDoOutput(true);
			conn.setDoInput(true);
	        	DataOutputStream out = new DataOutputStream(conn.getOutputStream());
	
			// Send data to web/net
			//out.writeBytes(content); // Commented since I'm not submitting any form data to their server
			out.flush();
        		out.close();

			try { // 'try' block for IOException for reading data from URL connection data stream and writing files
				// Processing the resulting response data (reading the HTML page connection data stream)
	        		BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        
				// Make a 15 index array in order to set forthcoming static method results to it
				String [] dataToPrint = new String [15];
				
				// 'while' loop to read each CID from the URL connection which will be sent one by one to the static method that will check if it matches the chemical bame I'm interested in
				String line = "";
				outer: while((line=in.readLine())!=null) {	
					if (line.contains("<CID>")) {
						try { // 'try' block for static method that has potential to throw exception; 'line' is CID, 'compound2' is chemical name fixed for searching and 'compoundRawName' is chemical name as-is from Excel
							
							// Sleep/pause the process for 4 msec to prevent triggering error 503
							try{
								Thread.sleep(4);
								
								// DIAGNOSTIC: print out the current CID being processed
								System.out.println(line);
							}
							catch (InterruptedException ex){
								ex.printStackTrace();
							}

	
							// 'line' contains 'CID', 'compound2' is parsed chemical name, 'compoundRawName' is chemical's unparsed name from user-supplied Excel sheet
							dataToPrint = scraper.individualCIDChecker(line, compound2, compoundRawName);

							// DIAGNOSTIC
							//System.out.println("CID sent: " + line + " compound2 sent: " + compound2 + " compoundRawName sent: " + compoundRawName + " @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");

							// Print chemical to 'chemicalFound' file if all props are found
							if (dataToPrint[0].contains("true") && !(dataToPrint[7].contains("NA"))) {

								line = dataToPrint[0];

								// Stringing up all found properties into one line
								for (int i = 1;i <= 14;i++) {
									line = line + "|" + dataToPrint[i];
								} // END 'for' loop to prepare chemical properties in one line

								forDataBaseWriter.println(line);

								// Print to file that has all chemicals regardless of what's missing
                                                                forPropsFoundAndNotFound.println(line);

								// DIAGNOSTIC
								System.out.println(line + " @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");
								
								// 'break' to exit loop so that I don't read unnecessary CIDs after I've found my target CID
								break outer;
							} // END 'if' block to print chemical properties to file for found chemicals

							// Print chemical to 'noLogP' file if logP isn't found
							if (dataToPrint[0].contains("true") && (dataToPrint[7].contains("NA"))) {
								
								line = dataToPrint[0];
								
								// Stringing up all found properties into one line
								for (int i = 1;i <= 14;i++) {
									line = line + "|" + dataToPrint[i];
								} // END 'for' loop to prepare chemical properties in one line

								forNoLogPWriter.println(line);

								// Print to file that has all chemicals regardless of what's missing
								forPropsFoundAndNotFound.println(line);

								break outer;
							} // END 'if' block to print chemical properties to file for 'noLogP'

						} // END 'try' block for calling static method that can throw exceptions
						catch (Exception ex) {
							System.out.println("individualCIDChecker has thrown an exception");
							ex.printStackTrace();
                                		}
                                	} // END 'if' block for testing present CID with the static method

				} // END 'while' loop 'outer' for writing 'foundChemical' or 'noLogP' files

				// Write chemical not found to 'notFound' file
				if (dataToPrint[0].contains("false")) {
					forNotFoundWriter.println(dataToPrint[0] + "|" + dataToPrint[1]);
				} // END 'if' block

				// Close buffered reader for URL connection stream and file writers for 'chemicalFound' and 'chemicalNotFound' files
				in.close();

			} // END 'try' block for IOException for reading and writing files
        		catch (IOException ex) {
                		System.out.println("Unable to write to file");
				ex.printStackTrace();

				// Print out chemicals that trigger 'page not found' exception to 'not found' file
				forNotFoundWriter.println("false|" + compoundRawName);
	        	}
		} // END 'try' block for malformed URL exception
		catch (Exception ex) {
			System.out.println("Having trouble connecting");
			ex.printStackTrace();
		}
		
	} // END 'chemName' static method
// ****************************************************************************************************************************

// Static method for reading each CID of the first API search results and issuing a URL search of it and searching the resulting JSON page to see if the name of the present compound being analyzed (that yielded the potential list of CIDs in the first place) is found in the 'synonyms' section EXACTLY AS IS; if it is, call another static method to take the data I'm after, if not, exit the static method and and return to the static method that called it to search the next CID in the 'Ouput.html' file
// ****************************************************************************************************************************
	public static String[] individualCIDChecker (String fileLine, String compound2Name, String compoundRawName) throws Exception { // 'fileLine' is CID number that I need to call via the next API whose synonyms will be compared against my target compound name ('compound2Name') and 'compoundRawName' is the raw name as it appears on the Excel file; this static method obtains from 'fileLine' AKA the CID currently being looked at, a JSON file that corresponds to the chemical for that CID and then this static method goes through all synonyms listed therein to see if any match verbatim with the 'compound2Name' as explained above

		// Obtain working directory
		String cwd = System.getProperty("user.dir");

		// DIAGNOSTIC
		//System.out.println(fileLine + " " + compound2Name + " " + compoundRawName);
		
		// Convert 'fileLine' string into a character array in order to cycle through each character
		char [] cidAsChar = fileLine.toCharArray();
		String subString = null;

		for (int i = 7;i < cidAsChar.length;i++){ // Starting the loop counter at 8 since that is when the actual CID number is guaranteed to begin in the JSON output data stream
			if (cidAsChar[i] == '<') {
				subString = fileLine.substring(7, i);
			}
		} // END 'for' loop to parse line just to obtain the CID number

		// Array to be returned to calling static method containing data to be written
		String [] dataToPrint = new String [15]; // Where:
		// dataToPrint[0] = boolean (is chemical I want found?) !CODED
		// dataToPrint[1] = compoundRawName !CODED
		// dataToPrint[2] = CID being analyzed (AKA 'subString' variable) !CODED
		// dataToPrint[3] = SMILES !CODED
		// dataToPrint[4] = PSA !CODED
		// dataToPrint[5] = HBDonor !CODED
		// dataToPrint[6] = HBAcceptor !CODED
		// dataToPrint[7] = LogP !CODED
		// dataToPrint[8] = MW !CODED
		// dataToPrint[9] = NumPhe
		// dataToPrint[10] = NumDouble
		// dataToPrint[11] = NumChlo
		// dataToPrint[12] = NumFluo
		// dataToPrint[13] = NumOxyg
		// dataToPrint[14] = NumNitr

		// LogP boolean flag
		boolean isXLogPFound = false;

		// Incorporate the above generated parsed CID into the URL to access the PUG API for the JSON formatting for the entry of the CID in question
		try { // 'try' block for malformed URL exception
			// Site URL for CID
			URL siteUrl = new URL("https://pubchem.ncbi.nlm.nih.gov/rest/pug_view/data/compound/" + subString + "/JSON");

			// Preparing connection to first NIH API
			HttpURLConnection conn = (HttpURLConnection) siteUrl.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			conn.setUseCaches (true);
			conn.setDoOutput(true);
			conn.setDoInput(true);
	        	DataOutputStream out = new DataOutputStream(conn.getOutputStream());
	
			// Send data to web/net
			//out.writeBytes(content); // Commented since I'm not submitting any form data to their server
			out.flush();
        		out.close();

			// Reading the URL connection that returns the JSON content for the CID currently under analysis; goal with this reading is to see if my compound name is found in the 'synonym's section
			try { // 'try' block for IOException for reading the URL connection data stream
				// Sleep/delay data stream requests to prevent triggering 503 error
				/*try {
					Thread.sleep(20);
				}
				catch (InterruptedException ex) {
					ex.printStackTrace();
				}*/

				// Buffered reader to read URL connection data stream
				BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));

				// Writer for writing successful synonym finds to a file for future integration into living MariaDB DB and for writing unsuccessful finds to another file for manual curation
				PrintWriter writerForSuccessful = new PrintWriter(cwd + File.separator + "successfulNIHFinds.txt", "UTF-8");
				PrintWriter writerForUnsuccessful = new PrintWriter(cwd + File.separator + "unsuccessfulNIHFinds.txt", "UTF-8");

				String line = null;

				// Boolean switch to activate when to begin comparing JSON content to method-supplied compound name - !!! I MIGHT GET RID OF THIS !!!
				//boolean mySwitch = false;	

				// Ultimate variable to return to calling static method to indicate if chemical in user-provided list was found in the whole of NIH's PubChemndatabase; initializing default boolean value as string
				dataToPrint[0] = "false";

				// Storing chemical name in my array
				dataToPrint[1] = compoundRawName;
				// Storing CID currently under analysis (remember this whole static method is called iteratively as part of a loop)
				dataToPrint[2] = subString;

				// Eliminate extra trailing spaces from chemical names to search in synonyms section
				/*while (compound2Name.substring(compound2Name.length() -1, compound2Name.length()).contains(" ")) {
					compound2Name = compound2Name.substring(0, compound2Name.length() - 1);
				}*/

				// 'while' loop to read each line of returned JSON data and see if any of the synonyms match
				while ((line = in.readLine()) != null) {

					// 'if' block for searching for 'Canonical SMILES' section; in spite of fetching this, there is a chance the chemical might not even exist in this present search static method
					if (line.toLowerCase().contains("canonical smiles")) {
	
						int SMILESCounter = 0;

						// 'while' loop for going through the lines of this SMILES specific region
						while (((line = in.readLine()) != null) && SMILESCounter < 13) {
							SMILESCounter = SMILESCounter + 1;

							if (line.contains("\"String\":")) {
								// Saving SMILES string
								dataToPrint[3] = line.substring(37,(line.length() - 1));

							}
						} // END 'while' loop for acquiring specific SMILES string
					} // END 'if' block for searching for 'Canonical SMILES'

					// 'if' block to search for chemical in synonyms list
					if (line.toLowerCase().contains("depositor-supplied synonyms")){ // there was another condition here that I deleted to get it to work: (!(line = in.readLine()).contains("          ]"))

						// DIAGNOSTIC
						System.out.println("IN SYNONYMS SECTION $$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
						System.out.println(line + " ||| vs " + " CID " + subString + " compound2Name " + "'" + compound2Name + "'");

						// 'while' loop to read synonym section contents
						synonymSection:while (((line = in.readLine()) != null)) {
							//System.out.println("I'M IN THE SYNONYMS SECTION $$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
							//System.out.println(line);
							
							// 'if' block for registering finding the chemical
							if (line.contains("\"String\":") && (line.length() > 37) && line.substring(37, (line.length() - 1)).toLowerCase().equals(compound2Name.toLowerCase())) {
								dataToPrint[0] = "true";

								// DIAGNOSTIC
								System.out.println("---------------!!!!!! I FOUND IT !!!!!!---------");
								System.out.println(line);

								break synonymSection;
							} // END 'if' block for registering finding the chemical

							// 'if' block for exiting synonym's search loop when section ending is reached
							if (line.contains("          ]")) {
								break synonymSection;
							}

						} // END 'while' loop for reading synonyms list

					} // END 'if' block for searching for chemical name in synonyms list

					// Fetching chemical and physical properties if chemical is found in synonyms list
					if (dataToPrint[0] == "true") {
						// 'if' block to get and store molecular weight
						if (line.contains("\"Molecular Weight\",")) {
							molWtLabel:while ((line = in.readLine()) != null) {
								if (line.contains("\"Number\": [")) {
									line = in.readLine();
									dataToPrint[8] = line.substring(24, line.length());

									// DIAGNOSTIC
									System.out.println("Retrieved name: " + dataToPrint[1] + " " + "Retrieved molwt: " + dataToPrint[8] + " *******************************************");
									break molWtLabel;
								}
							} // END 'while' for molecular weight line counter
						} // END 'if' clock for searching for molecular weight

						// 'if' block to get and store 'XLogP3'; this might NOT be available if the compound is ionic - it's potential absence will be handled later
						if (line.contains("\"XLogP3\",")) {
							xlog:while ((line = in.readLine()) != null) {	
								if (line.contains("\"Number\": [")) {
									line = in.readLine();
									dataToPrint[7] = line.substring(24, line.length());
									isXLogPFound = true;
									break xlog;
								}
							} // END 'while' loop for 'XLogP3LineCounter'
						} // END 'if' block for acquiring 'XLogP3'

						// 'if' block to get and store 'PSA'
        	                                if (line.contains("\"Topological Polar Surface Area\",")) {
                	                                PSA:while ((line = in.readLine()) != null) {
                        	                                if (line.contains("\"Number\": [")) {
									line = in.readLine();
									dataToPrint[4] = line.substring(24, line.length());
									break PSA;
								}
							} // END 'while' loop for 'PSALineCounter'
						} // END 'if' block for acquiring 'PSA'

						// 'if' block to get and store 'HBDonor'
						if (line.contains("\"Hydrogen Bond Donor Count\",")) {
							HBDonor:while ((line = in.readLine()) != null) {
								if (line.contains("\"Number\": [")) {
									line = in.readLine();
									dataToPrint[5] = line.substring(24, line.length());
									break HBDonor;
								}
							} // END 'while' loop for 'HBDonorLineCounter'
        	                                } // END 'if' block for acquiring 'HBDonor'

						// 'if' block to get and store 'HBAcceptor'
						if (line.contains("\"Hydrogen Bond Acceptor Count\",")) {
                	                                HBAcceptor:while ((line = in.readLine()) != null) {
								if (line.contains("\"Number\": [")) {
									line = in.readLine();
									dataToPrint[6] = line.substring(24, line.length());
									break HBAcceptor;
								}
							} // END 'while' loop for 'HBAcceptorLineCounter'
      	                			} // END 'if' block for acquiring 'HBAcceptor'
					} // END 'if' block for collecting properties if chemical is found in synonyms list 
	
				} // END 'while' block to read JSON content line by line	

				// Close buffered reader (for URL connection stream, not reading a file) and writer
				in.close();
				writerForSuccessful.close();
				writerForUnsuccessful.close();
			} // END 'try' block for IOException for reading the URL connection data stream
			catch (IOException ex) {
				System.out.println("Having trouble reading the input stream for a given CID");
				ex.printStackTrace();
			}

		} // END 'try' block for malformed URL
		catch (Exception ex) { // Catching malformed URL exception that might be thrown
			System.out.println("Having trouble connecting");
			ex.printStackTrace();
		}

		// If 'XLogP' does not exist for the current chemical, populate the appropriate array with 'NA'
		if (isXLogPFound == false) {
			dataToPrint[7] = "NA";
		} // I might not need this, depending on how the database prints out 'null' values

		// Now, I need to populate the array fields that correspond to the SMILES string (i.e. how many Phe rings)
		dataToPrint = scraper.SMILES(dataToPrint);
		
		// Finally return the results to the static method that called this static method
		return dataToPrint;

	} // END 'individualCIDChecker' static method
// ****************************************************************************************************************************

// SMILES method
// ****************************************************************************************************************************
	// This method populates indeces 9-14 in the 'dataToPrint' array as they pertain to the SMILES string
	public static String [] SMILES (String [] dataToPrint) {
		/*
XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX BEGIN: COMMENTING OUT NUMBER OF IONS XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
		// Eliminate any duplicate molecular components (dataToPrint[3]) - will yield multiple components if ionic
		// Split SMILES entry according to '.' delimiter
		// Convert 'dataToPrint[3]' to a character array to analyze each character one at a time to search for '.'
		char [] dataToPrint3 = dataToPrint[3].toCharArray();
		int numOfDots = 0;
		for (int j = 0;j < dataToPrint3.length;j++) {
			if (dataToPrint3[j] == '.') {
				numOfDots++;
			}
		} // END 'for' loop for converting 'dataToPrint[3]' to character array

		int numOfIons = numOfDots + 1;

		// How many constituent ions compose the present chemical under analysis
		String [] constituentSpecies = new String[numOfIons];

		// DIAGNOSTIC
		//System.out.println(dataToPrint[1] + " (chem name) " + " has " + constituentSpecies.length + " elements");
		System.out.println("KANGAROO BOYS SMILES: " + String.valueOf(dataToPrint3) + " and " + dataToPrint3.length);
		
		// For reasons I don't know, the 'split' method wasn't working so I had to make my own to split ions
		int j = 0;
		int u = 0;
		for (int i = 0;i < dataToPrint3.length;i++) { // Establishes 1st character in each substring; full SMILES
			// Capturing all ions PRIOR TO the end end of the SMILES string
			if (((dataToPrint[3].contains(".")) && (dataToPrint3[i] == '.'))) {
				constituentSpecies[u] = dataToPrint[3].substring(j, i);
				System.out.println("PASS IN THE LOOP: " + u);
				System.out.println("A constituent species: " + constituentSpecies[u]);
				j = i + 1;
				u++;

			}

			// Capturing the last ion before the end of the SMILES string
			if ((dataToPrint[3].contains(".")) && (i == (dataToPrint3.length - 1))) {
				constituentSpecies[u] = dataToPrint[3].substring(j, i + 1);
				System.out.println("Another constituent species: " + constituentSpecies[u]);
			}

		} // END 'for' loop for splitting ions
		
		System.out.println("----------------------------------- # of ions: " + numOfIons);
		
		// UNLESS binding stoichiometry data's available, don't eliminate duplicate ion species
		// Eliminate any duplicate ions in 'constituentSpecies', if applicable/if there are ions; 'dataToPrint[3]' is the actual SMILES string, 'constituentSpecies[]' is the array containing the pieces of the SMILES' ions, if there are ions
		/*if (dataToPrint[3].contains(".")) {
			for (int p = 0;p < constituentSpecies.length;p++) {
				if (constituentSpecies[0] == constituentSpecies[p]) {
					
				}
			}
		}*/
// XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX END: COMMENTING OUT COUNTING NUMBER OF IONS XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX

		// dataToPrint[9]: acquire number of aromatic rings, if any
		// Phenyl rings:
		String text = dataToPrint[3];
		String regex =  ".*C[0-9]+[\\(\\)]?=C[\\(\\)]?C[\\(\\)]?=C[\\(\\)]?C[\\(\\)]?=C[0-9].+";

		Pattern myPattern = Pattern.compile(regex);
		Matcher myMatcher = myPattern.matcher(text);

		int counter = 0;
		while (myMatcher.find()) {
			counter++;

		} // END 'while' loop that counts how many phenol rings there are
		
		dataToPrint[9] = String.valueOf(counter);

		// DIAGNOSTIC:
		System.out.println("\n\n\nXXXXXXXXXXXXXXXXXXXXXXXX dataToPrint[9]: " + dataToPrint[9] + "\n\n\n");

		// dataToPrint[10]: acquire double bonds - using character array method here for pedagogy
		char [] dataToPrint3_AsArray = dataToPrint[3].toCharArray();
		int numOfDoubleBonds = 0;
		for (int j = 0;j < dataToPrint3_AsArray.length;j++) {
			// number of double bonds:
			if (dataToPrint3_AsArray[j] == '=') {
				numOfDoubleBonds++;
			}	
		} // END 'for' loop to go through each SMILES' character one by one

		dataToPrint[10] = String.valueOf(numOfDoubleBonds);
		
		// DIAGNOSTIC:
                System.out.println("\n\n\nXXXXXXXXXXXXXXXXXXXXXXXX dataToPrint[10]: " + dataToPrint[10] + "\n\n\n");

		// dataToPrint[11]: acquire number of chlorines
		String text2 = dataToPrint[3];
		String regex2 = "Cl";

		Pattern myPattern2 = Pattern.compile(regex2);
		Matcher myMatcher2 = myPattern2.matcher(text2);

		int counter2 = 0;
		while (myMatcher2.find()) {
			counter2++;
		} // END 'while' loop that counts how many chlorines there are

		dataToPrint[11] = String.valueOf(counter2);

		// DIAGNOSTIC:
                System.out.println("\n\n\nXXXXXXXXXXXXXXXXXXXXXXXX dataToPrint[11]: " + dataToPrint[11] + "\n\n\n");

		// dataToPrint[12]: acquire number of fluorines
		String text3 = dataToPrint[3];
		String regex3 = "F";

		Pattern myPattern3 = Pattern.compile(regex3);
		Matcher myMatcher3 = myPattern3.matcher(text3);

		int counter3 = 0;
		while (myMatcher3.find()) {
			counter3++;
		} // END 'while' loop that counts how many fluorines there are

		dataToPrint[12] = String.valueOf(counter3);

		// DIAGNOSTIC:
                System.out.println("\n\n\nXXXXXXXXXXXXXXXXXXXXXXXX dataToPrint[12]: " + dataToPrint[12] + "\n\n\n");

		// dataToPrint[13]: acquire number of oxygens
                String text4 = dataToPrint[3];
                String regex4 = "O";

                Pattern myPattern4 = Pattern.compile(regex4);
                Matcher myMatcher4 = myPattern4.matcher(text4);

                int counter4 = 0;
                while (myMatcher4.find()) {
                        counter4++;
                } // END 'while' loop that counts how many fluorines there are

                dataToPrint[13] = String.valueOf(counter4);

                // DIAGNOSTIC:
                System.out.println("\n\n\nXXXXXXXXXXXXXXXXXXXXXXXX dataToPrint[13]: " + dataToPrint[13] + "\n\n\n");




		// dataToPrint[14]: acquire number of nitrogens
                String text5 = dataToPrint[3];
                String regex5 = "N";

                Pattern myPattern5 = Pattern.compile(regex5);
                Matcher myMatcher5 = myPattern5.matcher(text5);

                int counter5 = 0;
                while (myMatcher5.find()) {
                        counter5++;
                } // END 'while' loop that counts how many fluorines there are

                dataToPrint[14] = String.valueOf(counter5);

                // DIAGNOSTIC:
                System.out.println("\n\n\nXXXXXXXXXXXXXXXXXXXXXXXX dataToPrint[14]: " + dataToPrint[14] + "\n\n\n");




		return dataToPrint;
	} // END 'SMILES' static method
// ****************************************************************************************************************************

// Main method
// ****************************************************************************************************************************
	public void scrape () throws IOException {
		String cwd = System.getProperty("user.dir");	

		// Reading the 'forScraper.csv' CSV file - !!! THIS IS MANUAL UNTIL I DECIDE HOW TO READ THE FILE
		String filename = cwd + File.separator + csvInputFile;
		try {
			String line = null;
			// read text files
			FileReader fileReader = new FileReader(filename);                                                                              // always wrap filereader in buffered reader for some reason
                        BufferedReader bufferedReader = new BufferedReader(fileReader);
			
			// Writer for making TEMP file to record compounds with all properties found
			PrintWriter forDataBaseWriter = new PrintWriter(cwd + File.separator + "TEMP_OUTPUT-allPropsFound.txt", "UTF-8");
			// Writer for making file to record compounds not found at all in NIH database
			// This file is not 'TEMP' since it will not be amended later on, it is final as is
			PrintWriter forNotFoundWriter = new PrintWriter(cwd + File.separator + "OUTPUT-notFoundChemicals.txt", "UTF-8");
			// Writer for making TEMP file to record compounds where all properties but LogP were found
			PrintWriter forNoLogPWriter = new PrintWriter(cwd + File.separator + "TEMP_OUTPUT-foundButNoLogP.txt", "UTF-8");
			// Writer for making TEMP file to record found compounds regardless of what compounds were missing
			PrintWriter forPropsFoundAndNotFound = new PrintWriter(cwd + File.separator + "TEMP_OUTPUT-forPropsFoundAndNotFound.txt", "UTF-8");

			// This loop reads the chemical names from the 'myTableForArchive.csv' file and sends each individual name to the static method called 'chemName' to format the name in a way that Java's URL connection class can use
			while ((line = bufferedReader.readLine()) != null) {
				// The static method I want to use here can throw two exceptions: 1) IO or 2) MalformedURL
				try {
					// Truncate the line to ONLY contain the chemical name since the complete line contains both the chemical name and delta T
					char [] nameOnly = line.toCharArray();
					for (int i = 0;i < nameOnly.length;i++){
						if (nameOnly[i] == '|') {
							line = line.substring(0, i);
						}
					}

					scraper.chemName(cwd, line, forDataBaseWriter, forNotFoundWriter, forNoLogPWriter, forPropsFoundAndNotFound); // 'line' is the raw chemical name being read, 'cwd' is the current working directory, 'forDataBaseWriter' is the PrintWriter object so that found chemicals can be printed to the 'foundChemicals' file when ALL properties are found, 'forNotFoundWriter' is the PrintWriter object object so that chemicals NOT FOUND can be written to the 'notFoundChemicals' file, 'forPropsFoundAndNotFound' is the PrintWriter object so that chemicals that are found BUT MIGHT have a missing property (namely LogP) can be written to the 'forPropsFoundAndNotFound' file and 'forNoLogPWriter' is the PrintWriter object for writing chemicals with NO LOGP to the 'noLogPFound' file

					// !!! TEMP FILES ARE POPULATED AT THIS POINT !!!

				} // END 'try' block for my potentially throwing static method
				catch (Exception ex) {
					System.out.println("Either the IO or the URL exception was thrown");
					ex.printStackTrace();
				} 

			} // END 'while' loop 

			// Close PrintWriter, FileReader and BufferedReader objects
			fileReader.close(); // Verify this doesn't screw up the performance
			forDataBaseWriter.close();
			forNotFoundWriter.close();
			forNoLogPWriter.close();
			forPropsFoundAndNotFound.close();
			bufferedReader.close();

			// Re-read 'myTableForArchive.csv' and append delta T data to the right chemical names' lines in the 3 generated files ('not found file' doesn't count since its contents don't exist on the NIH database); this will entail reading the above 'TEMP' files and writing a new amended - and final - 'OUTPUT' file
			// Line for reading 'myTableForArchive.csv'
			String line2 = null;
			// Line for reading 'TEMP_OUTPUT-allPropsFound.txt'
			String line3 = null;
			// Line for reading 'TEMP_OUTPUT-foundButNoLogP.txt'
			String line4 = null;
			// Line for reading 'TEMP_OUTPUT-forPropsFoundAndNotFound.txt'
			String line5 = null;

			// Lines for concatenating strictly numerical indeces (4-15) for ML analyses by parent class
			// Line for concatenating 'allPropsFound' indeces 4-15 consecutively
			String line_FORML_allPropsFound = null;
			// Line for concatenating 'FORML_foundButNoLogP' indeces 4-6, 8-15 (handled downstream)
			String line_FORML_foundButNoLogP = null;
			// Line for concatenating 'forPropsFoundAndNotFound' indeces 4-6, 8-15 (handled downstream)
			String line_FORML_forPropsFoundAndNotFound = null;

                	// Read 'myTableForArchive.csv'
                	FileReader fileReaderA = new FileReader(filename);
                	// always wrap filereader in buffered reader for some reason
                        BufferedReader bufferedReaderA = new BufferedReader(fileReaderA);

			// Read "TEMP_OUTPUT-allPropsFound.txt"
			String filenameB = cwd + File.separator + "TEMP_OUTPUT-allPropsFound.txt";
			FileInputStream finB = new FileInputStream(filenameB);
			//FileReader fileReaderB = new FileReader(filenameB);
			//BufferedReader bufferedReaderB = new BufferedReader(fileReaderB);
			BufferedReader bufferedReaderB = new BufferedReader(new InputStreamReader(finB));

			// Read "TEMP_OUTPUT-foundButNoLogP.txt"
			String filenameC = cwd + File.separator + "TEMP_OUTPUT-foundButNoLogP.txt";
			FileInputStream finC = new FileInputStream(filenameC);
			BufferedReader bufferedReaderC = new BufferedReader(new InputStreamReader(finC));

			// Read "TEMP_OUTPUT-forPropsFoundAndNotFound.txt"
			String filenameD = cwd + File.separator + "TEMP_OUTPUT-forPropsFoundAndNotFound.txt";
			FileInputStream finD = new FileInputStream(filenameD);
        		BufferedReader bufferedReaderD = new BufferedReader(new InputStreamReader(finD));

			
			// Create printwriter objects for amended files with delta Ts (for user to look at)
// XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
			// Writer for making final file to record compounds with all properties found
			PrintWriter forDataBaseWriter1 = new PrintWriter(cwd + File.separator + "OUTPUT-allPropsFound.txt", "UTF-8");

			// Writer for making final file to record compounds with no LogP found
                        PrintWriter forDataBaseWriter2 = new PrintWriter(cwd + File.separator + "OUTPUT-foundButNoLogP.txt", "UTF-8");

			// Writer for making final file to record compounds with both properties found and properties not found
			PrintWriter forDataBaseWriter3 = new PrintWriter(cwd + File.separator + "OUTPUT-forPropsFoundAndNotFound.txt", "UTF-8");
// XXXXXXXXXXXXXXXXXXXXXXXXXX END MAKING PRINTWRITERS FOR AMENDED OUTPUT FILES FOR USER TO VIEW XXXXXXXXXXXXXXXXXXXXXXXXXXXXXX


			// Create printwriter objects for output files 2B actually used in ML
// XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
			// Making file containing chemicals that had ALL properties found
			PrintWriter writerForML_allPropsFound = new PrintWriter(cwd + File.separator + "FORML_allPropsFound.txt", "UTF-8");
			// Making file containing chemicals that had all properties EXCEPT LogP found
			PrintWriter writerForML_foundButNoLogP = new PrintWriter(cwd + File.separator + "FORML_foundButNoLogP.txt", "UTF-8");
			// Making file containing chemicals with BOTH LogP found and not found
			PrintWriter writerForML_forPropsFoundAndNotFound = new PrintWriter(cwd + File.separator + "FORML_forPropsFoundAndNotFound.txt", "UTF-8");

// XXXXXXXXXXXXXXXXXXXXXXXXXXXXX END MAKING PRINTWRITER OBJECTS FOR OUTPUT FILES FOR ML XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX


			// Variable array holder for splitting 'myTableForArchive.csv'
			String [] splitLine = new String [2];

			// This loop pairs up each delta T with its corresponding chemical name in each of the above 4 files; this loop reads 'myTableForArchive.csv'
			while ((line2 = bufferedReaderA.readLine()) != null) {
				// In 'myTableForArchive.csv' separate chemical name from corresponding delta T value
				splitLine = line2.split("\\|", 2);

				// Pairing up delta Ts for 'OUTPUT-allPropsFound.txt' by reading 'TEMP_OUTPUT-allPropsFound.txt' using 'line3'

				// Recall, 'line3' reads 'TEMP_OUTPUT-allPropsFound.txt'
				while ((line3 = bufferedReaderB.readLine()) != null) {

					// Split up current 'line3' from 'TEMP_OUTPUT-allPropsFound.txt' & isolate chem name
					Pattern pattern = Pattern.compile("\\|", Pattern.CASE_INSENSITIVE);
					String [] splitLine3 = pattern.split(line3); // Here, it should've automatically made an array with 15 indices

					// Now see if 'myTableForArchive.csv' from 'splitLine[0]' is found in 'TEMP_OUTPUT-allPropsFound.txt''s 'splitLine3[1]'; both are the chemical's name, looking to see if they match
					// Recall 'splitLine[0]' is the chemical name from 'myTableForArchive.csv'
					if (splitLine3[1].equals(splitLine[0])) {

						// 1-DIAGNOSTIC PRINT FILE SETUP FOR WHY 1ST CHEM AINT PRINTING
// DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD
						//System.out.println("TEMP_OUTPUT-allPropsFound's splitLine3[1]: " + splitLine3[1] + " and myTableForArchive.csv's splitLine[0]: " + splitLine[0]);

						// 1-DIAGNOSTIC printwriter file object for 1st chem aint printing
						/*PrintWriter diagnosticFile = new PrintWriter(cwd + File.separator + "DIAGNOSTIC-firstChemAintPrinting", "UTF-8");
	
						diagnosticFile.println(line3 + "|" + splitLine[1]);
						// Close 1-DIAGNOSTIC file
						diagnosticFile.close();*/
// DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD

						// Write 'TEMP_OUTPUT-allPropsFound.txt''s line with 'myTableForArchive.csv' delta T data amended ('splitLine[1]')-writing amendment to 'OUTPUT-allPropsFound.txt'
						forDataBaseWriter1.println(line3 + "|" + splitLine[1]);

						// Concatenating 'splitLine3' array's indeces 4-15 and print to 'FORML_allPropsFound.txt'
						line_FORML_allPropsFound = splitLine3[4];

						for (int q = 5;q < splitLine3.length;q++) {
							line_FORML_allPropsFound = line_FORML_allPropsFound + "|" + splitLine3[q];
							
							if (q == (splitLine3.length -1)) {
								line_FORML_allPropsFound = line_FORML_allPropsFound + "|" + splitLine[1];
							}
						}

						// Printing numerical data to 'line_FORML_allPropsFound.txt'
						writerForML_allPropsFound.println(line_FORML_allPropsFound);
					}
				} // END 'while' for reading 'line3' which goes with 'TEMP_OUTPUT-allPropsFound.txt'

				// Reset buffered reader to beginning of file when I need to check for a new chemical
				if ((line3 = bufferedReaderB.readLine()) == null) {
					finB.getChannel().position(0);
					bufferedReaderB = new BufferedReader(new InputStreamReader(finB));
				}



				// Pairing up delta Ts with 'TEMP_OUTPUT-foundButNoLogP.txt' by reading 'TEMP_OUTPUT-foundButNoLogP.txt' using 'line4'
				while ((line4 = bufferedReaderC.readLine()) != null) {
					// Split up current 'line4' from 'TEMP_OUTPUT-foundButNoLogP.txt' & isolate chem name
					Pattern pattern = Pattern.compile("\\|", Pattern.CASE_INSENSITIVE);
					String [] splitLine4 = pattern.split(line4); // Here, it should've automatically made an array with 15 indices

					// Now see if 'myTableForArchive.csv' 'splitLine[0]' is found in 'TEMP_OUTPUT-foundButNoLogP.txt' 'splitLine4[1]'
					if (splitLine4[1].equals(splitLine[0])) {
						// Write 'TEMP_OUTPUT-foundButNoLogP.txt''s line with 'myTableForArchive.csv' delta T data amended
						forDataBaseWriter2.println(line4 + "|" + splitLine[1]);

						// Concatenating 'splitLine4' array's indeces 4-15 and print to 'FORML_foundButNoLogP.txt'
                                                line_FORML_foundButNoLogP = splitLine4[4];
                                                for (int q = 5;q < splitLine4.length;q++) {
							// Skip 'splitLine4[7]' since it contains 'logP' & its presence is variable
							if (q == 7) {
								q++;
							}

							line_FORML_foundButNoLogP = line_FORML_foundButNoLogP + "|" + splitLine4[q];	

							if (q == (splitLine4.length -1)) {
								line_FORML_foundButNoLogP = line_FORML_foundButNoLogP + "|" + splitLine[1];
							}
						}
                                		// Printing numerical data to 'line_FORML_allPropsFound.txt'
						writerForML_foundButNoLogP.println(line_FORML_foundButNoLogP);

					}
				}

				// Reset buffered reader to beginning of file when I need to check for a new chemical
				if ((line4 = bufferedReaderC.readLine()) == null) {
					finC.getChannel().position(0);
                                        bufferedReaderC = new BufferedReader(new InputStreamReader(finC));
				}



				// Pairing up delta Ts with 'TEMP_OUTPUT-forPropsFoundAndNotFound.txt' by reading 'TEMP_OUTPUT-forPropsFoundAndNotFound.txt' using 'line5'
				while ((line5 = bufferedReaderD.readLine()) != null) {
					// Split up current 'line5' from 'TEMP_OUTPUT-forPropsFoundAndNotFound.txt' & isolate chem name
					Pattern pattern = Pattern.compile("\\|", Pattern.CASE_INSENSITIVE);
					String [] splitLine5 = pattern.split(line5); // Here, it should've automatically made an array with 15 indices
                                        
					// Now see if 'myTableForArchive.csv' 'splitLine[0]' is found in 'TEMP_OUTPUT-forPropsFoundAndNotFound.txt' 'splitLine5[1]'
                                        if (splitLine5[1].equals(splitLine[0])) {                                                                                              // Write 'TEMP_OUTPUT-forPropsFoundAndNotFound.txt''s line with 'myTableForArchive.csv' delta T data amended
						forDataBaseWriter3.println(line5 + "|" + splitLine[1]);





						// Concatenating 'splitLine5' array's indeces 4-15 and print to 'FORML_forPropsFoundAndNotFound.txt'
                                                line_FORML_forPropsFoundAndNotFound = splitLine5[4];
						for (int q = 5;q < splitLine5.length;q++) {
							// Skip 'splitLine5[7]' since it contains 'logP' & its presence is variable
                                                        if (q == 7) {
								q++;
                                                	}
                                                        
							line_FORML_forPropsFoundAndNotFound = line_FORML_forPropsFoundAndNotFound + "|" + splitLine5[q];

							if (q == (splitLine5.length -1)) {
                                                                line_FORML_forPropsFoundAndNotFound = line_FORML_forPropsFoundAndNotFound + "|" + splitLine[1];
							}
						}
                                                // Printing numerical data to 'line_FORML_allPropsFound.txt'
						writerForML_forPropsFoundAndNotFound.println(line_FORML_forPropsFoundAndNotFound);
                                	}
				}
				// Reset buffered reader to beginning of file when I need to check for a new chemical
				if ((line5 = bufferedReaderD.readLine()) == null) {
					finD.getChannel().position(0);
					bufferedReaderD = new BufferedReader(new InputStreamReader(finD));
				}
			} // END 'while' loop for amending delta Ts

			// Closing file readers, buffered readers and file writers
			fileReaderA.close();
			bufferedReaderA.close();
			bufferedReaderB.close();
			bufferedReaderC.close();
			forDataBaseWriter1.close();
			forDataBaseWriter2.close();
			forDataBaseWriter3.close();
			writerForML_allPropsFound.close();
			writerForML_foundButNoLogP.close();
			writerForML_forPropsFoundAndNotFound.close();

			// Delete 'TEMP-OUTPUT' files
			try {
				Files.delete(Paths.get(filenameB));
				Files.delete(Paths.get(filenameC));
				Files.delete(Paths.get(filenameD));
			}
			catch (Exception ex) {
				ex.printStackTrace();
			}

        	} // END 'try' block
		catch (FileNotFoundException ex){                                                                                                      System.out.println("Unable to open file '" + filename + "'");                                                          } // End 'FileNotFoundException'

	} // END 'main' method
// ****************************************************************************************************************************
} // END class
