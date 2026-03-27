package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

public class App {

	public static void main(String[] args) {
		List<String[]> allData;

		try {
			FileReader filereader = new FileReader("model.csv");
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading file");
			return;
		}

		double ce = 0.0;
		double epsilon = 1e-10;

		int[][] confusion = new int[5][5];

		for (String[] row : allData) {
			int yTrue = Integer.parseInt(row[0]); // 1–5

			double[] probs = new double[5];
			for (int i = 0; i < 5; i++) {
				probs[i] = Double.parseDouble(row[i + 1]);
			}

			// Cross Entropy
			ce += Math.log(probs[yTrue - 1] + epsilon);

			// Predicted class (argmax)
			int predicted = 0;
			double max = probs[0];

			for (int i = 1; i < 5; i++) {
				if (probs[i] > max) {
					max = probs[i];
					predicted = i;
				}
			}

			confusion[predicted][yTrue - 1]++;
		}

		ce = -ce / allData.size();

		System.out.println("Cross Entropy = " + ce);
		System.out.println("Confusion Matrix:");

		System.out.println("\t\ty=1 y=2 y=3 y=4 y=5");

		for (int i = 0; i < 5; i++) {
			System.out.print("y^=" + (i + 1) + "\t");
			for (int j = 0; j < 5; j++) {
				System.out.print(confusion[i][j] + "   ");
			}
			System.out.println();
		}
	}
}
