package com.lollipopga.config;

import java.nio.file.Path;

import de.siegmar.fastcsv.reader.NamedCsvRecord;

/**
 * Record untuk menyimpan konfigurasi untuk digunakan genetic algorithm
 * 
 * @author Kumara Ivan Anuraga
 */
public record Options(
		ChromosomeType chromosomeType,
		SelectionMethod selectionMethod,
		CrossoverMethod crossoverMethod,
		MutationMethod mutationMethod,
		int population,
		int generations,
		double pcrossover,
		double pmutation,
		double pelitism,
		int runs,
		boolean batchRun,
		String batchOutputDir,
		int batchThreads,
		Path filepath) {
	public Options(NamedCsvRecord csvRecord, Options oldOptions) {
		this(
				ChromosomeType.BITSTRING,
				SelectionMethod.valueOf(csvRecord.getField("selectionMethod").toUpperCase()),
				CrossoverMethod.valueOf(csvRecord.getField("crossoverMethod").toUpperCase()),
				MutationMethod.valueOf(csvRecord.getField("mutationMethod").toUpperCase()),
				Integer.parseInt(csvRecord.getField("population")),
				Integer.parseInt(csvRecord.getField("generations")),
				Double.parseDouble(csvRecord.getField("pcrossover")),
				Double.parseDouble(csvRecord.getField("pmutation")),
				Double.parseDouble(csvRecord.getField("pelitism")),
				Integer.parseInt(csvRecord.getField("runs")),
				oldOptions.batchRun(),
				oldOptions.batchOutputDir(),
				oldOptions.batchThreads(),
				Path.of(csvRecord.getField("file")));
	}
}
