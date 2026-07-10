package com.obastida.myApp.mvnBuild;

import java.io.FileOutputStream;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import java.util.*;
import java.nio.file.Files;                                                                                                    import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.*;
import java.lang.StringBuilder;

public class xl2csv {
	// Establishing instance fields
	private String xlFileName; // Excel file directory path and actual file name together
	private String cwd; // Current working directory

	// Constructor to intialize 
	public  xl2csv(String param1, String param2){
		xlFileName = param1;
		cwd = param2;
	} // END constructor

	// Method to execute the Excel to csv conversion
	public void convert () {
		File inputFile = new File(xlFileName);
		File outputFile = new File(cwd + File.separator + "csvData.csv");
		StringBuilder data = new StringBuilder();
		try {
			FileOutputStream fos = new FileOutputStream(outputFile);
			// Get the workbook object for XLSX file
			XSSFWorkbook wBook = new XSSFWorkbook(new FileInputStream(inputFile));
			// Get first sheet from the workbook
			XSSFSheet sheet = wBook.getSheetAt(0);
			Row row;
			Cell cell;
			// Iterate through each rows from first sheet
			Iterator<Row> rowIterator = sheet.iterator();

			while (rowIterator.hasNext()) {
				row = rowIterator.next();

				// For each row, iterate through each columns
				Iterator<Cell> cellIterator = row.cellIterator();
				
				while (cellIterator.hasNext()) {

					cell = cellIterator.next();

					switch (cell.getCellType()) {	
						case BOOLEAN:data.append(cell.getBooleanCellValue() + "|");
						break;
                    				case NUMERIC:data.append(cell.getNumericCellValue() + "|");
						break;
						case STRING:data.append(cell.getStringCellValue() + "|");
						break;
						case BLANK:data.append(" " + "|");
						break;
						default:data.append(cell + "|");

                			} // END of 'switch' block
                		} // END 'while' loop for column iterator
				
				// Need to insert row break between each row read otherwise output is just one long line
				data.append('\n');

            		} // END 'while' loop for row iterator

			fos.write(data.toString().getBytes());
			fos.close();

        	} // END 'try' block

		catch (Exception ioe) {
			ioe.printStackTrace();
		}
	} // END 'convert' method
} // END 'xl2csv' class
