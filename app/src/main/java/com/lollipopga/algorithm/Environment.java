package com.lollipopga.algorithm;

import java.util.Random;

import com.lollipopga.config.ChromosomeType;
import com.lollipopga.config.CrossoverMethod;
import com.lollipopga.config.MutationMethod;
import com.lollipopga.config.SelectionMethod;
import com.lollipopga.utility.Map;

/**
 * Kelas yang menumpan atribut-atribut yang menjelaskan lingkungan masalah fire
 * station.
 *
 * @author Kumara Ivan Anuraga
 */
public record Environment(
		ChromosomeType chromosomeType,
		SelectionMethod selectionMethod,
		CrossoverMethod crossoverMethod,
		MutationMethod mutationMethod,
		int maxPopulationSize,
		int generations,
		double pcrossover,
		double pmutation,
		double pelitism,
		Random random,
		Map map,
		int nFireStations) {
}
