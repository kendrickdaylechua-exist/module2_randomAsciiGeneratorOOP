package exercise;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

class FileIO {
	private String[] args;
	private Scanner scanner = new Scanner(System.in);
	private String input;
	private List<List<Element>> tableData = new ArrayList<>();
	private String trueFile;

	public FileIO(String[] args) {
		this.args = args;
	}

	public List<List<Element>> getTable() {
		return this.tableData;
	}

	public void checkArgs() {
		boolean fileComplete = false;

		if(args.length == 1) {
			fileComplete = readFile(args[0]);
		} else if(args.length == 0) {
			System.out.println("No provided arguments");
		} else {
			System.out.println("Only 1 file at a time!");
		}

		while(!fileComplete) {
			inputFileName();
			fileComplete = readFile(input);
		}
	}

	public boolean readFile(String fileName) {
		try {
			File file = new File(fileName);
			Scanner reader = new Scanner(file);
			String dataLine;
			while(reader.hasNextLine()) {
				dataLine = reader.nextLine();
				analyzeFile(dataLine, '(', ',', ')');
			}
			reader.close();
			trueFile = fileName;
			System.out.println("File read successfully!");
			return true;

		} catch(FileNotFoundException e) {
			System.out.println("File not found. Please try again...");

		} catch(Exception e) {
			System.out.println("Something went wrong with the file. Please try again...");
			e.printStackTrace();
		}
		return false;
	}

	private void inputFileName() {
		System.out.print("Please input valid filename: ");
		input = scanner.nextLine();
	}

	private void analyzeFile(String dataLine, char delimiterStart, char delimiterChop, char delimiterEnd){
		int i = 0;
		List<Element> innerList = new ArrayList<>();

        while (i < dataLine.length()) {
            if (dataLine.charAt(i) == delimiterStart) {
            	int start = i + 1;
            	int end = dataLine.indexOf(delimiterEnd, start); //indexOf(searchString, fromIndex)

            	while (end != -1) { 										//while ')' is found
            		String content = dataLine.substring(start, end);
            		int commaIndex = content.lastIndexOf(delimiterChop);

            		if (commaIndex != -1) { 								//if ',' is  found
            			String key = content.substring(0, commaIndex);
            			String value = content.substring(commaIndex + 1);
            			Element map = new Element(key, value);
            			innerList.add(map);
            			break;
            		} else { 											//if ',' is not found
            			int nextEnd = dataLine.indexOf(delimiterEnd, end + 1);
                        if (nextEnd == -1) {
	            			String key = content;
	            			String value = "";
	            			Element map = new Element(key, value);
	            			innerList.add(map);
	            			break;
	            		} else {
	            			end = nextEnd; 								// Try next ')'
	            		}
            		} 
            	}
            	i = (end != -1) ? end + 1 : dataLine.length();
            } else {
            	i++;													//starting char is not '(', then disregard
            }													
        }
        tableData.add(innerList);
	}
	public void writeFile(List<List<Element>> tableData) {
		this.tableData = tableData;
		try {
			FileWriter writer = new FileWriter(trueFile);
			for (String text : processText()) {
				writer.write(text + "\n");
			}
			writer.close();
			System.out.println("File successfully written!"); 
			
		} catch(IOException e) {
			System.out.println("Cannot find filename");
		}
	}
	private ArrayList<String> processText() {
		String key;
		String value;
		ArrayList<String> texts = new ArrayList<>();
		for (int i = 0; i < tableData.size(); i++) {
			texts.add("");
			for (int j = 0; j < tableData.get(i).size(); j++) {
				String tempText = texts.get(i);
				key = tableData.get(i).get(j).getKey();
				value = tableData.get(i).get(j).getValue();
				tempText = tempText.concat("(" + key + "," + value + ")");
				texts.set(i, tempText);
			}
		}
		return texts;
	}
}