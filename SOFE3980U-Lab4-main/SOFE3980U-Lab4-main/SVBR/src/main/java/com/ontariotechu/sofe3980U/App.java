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

		double bce = 0.0;
		int tp = 0, tn = 0, fp = 0, fn = 0;
		int positiveCount = 0, negativeCount = 0;
		double epsilon = 1e-10;

		for (String[] row : allData) {
			int yTrue = Integer.parseInt(row[0]);
			double yPred = Double.parseDouble(row[1]);

			// BCE
			if (yTrue == 1) {
				bce += Math.log(yPred + epsilon);
				positiveCount++;
			} else {
				bce += Math.log(1.0 - yPred + epsilon);
				negativeCount++;
			}

			// Prediction threshold = 0.5
			int yHat = (yPred >= 0.5) ? 1 : 0;

			if (yHat == 1 && yTrue == 1) tp++;
			else if (yHat == 1 && yTrue == 0) fp++;
			else if (yHat == 0 && yTrue == 0) tn++;
			else if (yHat == 0 && yTrue == 1) fn++;
		}

		int n = allData.size();
		bce = -bce / n;

		double accuracy = (double)(tp + tn) / (tp + tn + fp + fn);
		double precision = (tp + fp == 0) ? 0 : (double)tp / (tp + fp);
		double recall = (tp + fn == 0) ? 0 : (double)tp / (tp + fn);
		double f1 = (precision + recall == 0) ? 0 : 2 * precision * recall / (precision + recall);

		// AUC-ROC
		double[] x = new double[101];
		double[] y = new double[101];

		for (int i = 0; i <= 100; i++) {
			double th = i / 100.0;
			int TP = 0, FP = 0;

			for (String[] row : allData) {
				int yTrue = Integer.parseInt(row[0]);
				double yPred = Double.parseDouble(row[1]);

				if (yTrue == 1 && yPred >= th) TP++;
				if (yTrue == 0 && yPred >= th) FP++;
			}

			double TPR = (positiveCount == 0) ? 0 : (double)TP / positiveCount;
			double FPR = (negativeCount == 0) ? 0 : (double)FP / negativeCount;

			y[i] = TPR;
			x[i] = FPR;
		}

		double auc = 0.0;
		for (int i = 1; i <= 100; i++) {
			auc += (y[i - 1] + y[i]) * Math.abs(x[i - 1] - x[i]) / 2.0;
		}

		System.out.println("Results for " + filePath);
		System.out.println("BCE = " + bce);
		System.out.println("Confusion Matrix:");
		System.out.println("      y=1   y=0");
		System.out.println("y^=1  " + tp + "     " + fp);
		System.out.println("y^=0  " + fn + "     " + tn);
		System.out.println("Accuracy = " + accuracy);
		System.out.println("Precision = " + precision);
		System.out.println("Recall = " + recall);
		System.out.println("F1 Score = " + f1);
		System.out.println("AUC = " + auc);
		System.out.println();
	}
}

