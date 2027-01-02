package com.lollipopga;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.lollipopga.algorithm.Chromosome;
import com.lollipopga.algorithm.Environment;
import com.lollipopga.algorithm.GeneticAlgorithm;
import com.lollipopga.algorithm.GeneticAlgorithmResult;
import com.lollipopga.cli.CLIParser;
import com.lollipopga.cli.InvalidArgumentException;
import com.lollipopga.config.Options;
import com.lollipopga.utility.Map;

import de.siegmar.fastcsv.reader.CsvReader;
import de.siegmar.fastcsv.reader.NamedCsvRecord;
import de.siegmar.fastcsv.writer.CsvWriter;

public class Main {
	public static void main(String[] args) {
		// Membaca argumen CLI
		Options options;
		try {
			options = CLIParser.parseArgs(args);
		} catch (InvalidArgumentException e) {
			System.err.println(e.getMessage());
			System.exit(-1);
			return;
		}

		if (!options.batchRun()) {
			GATask task = new GATask(0, options);
			task.run();
		} else {
			batchRun(options);
		}
	}

	private static void batchRun(Options options) {
		Path file = options.filepath();
		try (CsvReader<NamedCsvRecord> csv = CsvReader.builder().ofNamedCsvRecord(file);
				ExecutorService es = Executors.newFixedThreadPool(options.batchThreads())) {
			int taskNumber = 1;

			for (NamedCsvRecord r : csv) {
				System.out.printf("Running task #%d with parameters: %s\n", taskNumber, String.join(", ", r.getFields()));
				es.execute(new GATask(taskNumber++, new Options(r, options)));
			}
			es.shutdown();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static class GATask implements Runnable {
		private int taskNumber;
		private Options options;

		public GATask(int taskNumber, Options options) {
			this.taskNumber = taskNumber;
			this.options = options;
		}

		public void run() {
			// Membaca peta
			char[][] mapArray;
			try (Scanner sc = new Scanner(options.filepath())) { // membaca file
				System.out.println(options.filepath());
				int rows = sc.nextInt(); // membaca banyaknya baris
				int cols = sc.nextInt(); // membaca banyaknya kolom

				mapArray = new char[rows][cols]; // peta sebesar baris x kolom

				for (int i = 0; i < mapArray.length; i++) {
					mapArray[i] = sc.next().toCharArray();
				}
			} catch (Exception e) {
				e.printStackTrace();
				System.exit(-1);
				return;
			}

			// Panggil Map untuk mendapatkan isi map
			Map map = new Map(mapArray);

			// Buat sejumlah seed tergatung dengan jumlah percobaan
			int npm_ketua = 24045;
			Random randomTmp = new Random(npm_ketua);
			int bound = 1 << 16;

			int[] seeds = new int[options.runs()];
			for (int i = 0; i < seeds.length; i++) {
				seeds[i] = randomTmp.nextInt(bound);
			}

			int runs = options.runs();

			double timeAvg = 0;
			double generationAvg = 0;
			double costAvg = 0;
			GeneticAlgorithmResult[] results = new GeneticAlgorithmResult[runs];
			for (int i = 0; i < runs; i++) {
				Environment env = new Environment(
						options.chromosomeType(),
						options.selectionMethod(),
						options.crossoverMethod(),
						options.mutationMethod(),
						options.population(),
						options.generations(),
						options.pcrossover(),
						options.pmutation(),
						options.pelitism(),
						new Random(seeds[i]),
						map);

				results[i] = runGA(env);
				timeAvg += results[i].time();
				generationAvg += results[i].generations();
				costAvg += results[i].cost();
			}

			timeAvg /= runs;
			generationAvg /= runs;
			costAvg /= runs;

			if (!options.batchRun()) {
				if (runs == 1) {
					System.out.println(results[0]);
					return;
				}

				int runCounter = 0;
				for (GeneticAlgorithmResult result : results) {
					System.out.printf("Run %d: %s\n", ++runCounter, result);
				}

				System.out.printf("Averages out of %d runs:\n", runs);
				System.out.printf("  time: %.5f", timeAvg);
				System.out.printf("  generations: %.5f", generationAvg);
				System.out.printf("  cost: %.5f", costAvg);
				return;
			}

			Path outputDirectory = Path.of(options.batchOutputDir());
			try {
				Files.createDirectories(outputDirectory);
			} catch (IOException e) {
				System.out.printf("Failed to create directory \"%s\"\n", options.batchOutputDir());
				e.printStackTrace();
			}

			Path outputFile = outputDirectory.resolve(String.format("Task_%d_Result.csv", taskNumber));
			try (CsvWriter csv = CsvWriter.builder().build(outputFile)) {
				csv.writeRecord("time (ms)", "generations", "cost");
				for (GeneticAlgorithmResult result : results) {
					csv.writeRecord(
							Long.toString(result.time()),
							Long.toString(result.generations()),
							Double.toString(result.cost()));
				}
			} catch (IOException e) {
				System.out.printf("Failed to write results to file \"%s\"\n", outputFile);
				e.printStackTrace();
			}

			System.out.printf("Finished running task #%d\n", taskNumber);
		}

	}

	private static <C extends Chromosome<C>> GeneticAlgorithmResult runGA(Environment env) {
		GeneticAlgorithm<C> ga = new GeneticAlgorithm<C>(env);
		return ga.run();
	}
}
