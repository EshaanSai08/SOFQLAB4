package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

public class App {

	public static void main(String[] args) {
		evaluateModel("model_1.csv");
		evaluateModel("model_2.csv");
		evaluateModel("model_3.csv");
	}

	public static void evaluateModel(String filePath) {
		List<String[]> allData;

		try {
			FileReader filereader = new FileReader(filePath);
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading file: " + filePath);
			return;
		}

		double mse = 0.0;
		double mae = 0.0;
		double mare = 0.0;
		double epsilon = 1e-10;

		for (String[] row : allData) {
			double yTrue = Double.parseDouble(row[0]);
			double yPred = Double.parseDouble(row[1]);

			double error = yTrue - yPred;

			mse += error * error;
			mae += Math.abs(error);
			mare += Math.abs(error) / (Math.abs(yTrue) + epsilon);
		}

		int n = allData.size();

		mse /= n;
		mae /= n;
		mare /= n;

		System.out.println("Results for " + filePath);
		System.out.println("MSE = " + mse);
		System.out.println("MAE = " + mae);
		System.out.println("MARE = " + mare);
		System.out.println();
	}
}
