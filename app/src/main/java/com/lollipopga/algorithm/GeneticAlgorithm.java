package com.lollipopga.algorithm;

import java.util.Arrays;
import java.util.List;

import com.lollipopga.utility.Point;

/**
 * Kelas yang berfungsi untuk menjalankan <i>genetic algorithm</i>
 * 
 * @author Natasya Keisya Hartono
 */
public class GeneticAlgorithm<C extends Chromosome<C>> {
	private Environment env;
	private Population<C> population;

	public GeneticAlgorithm(Environment env) {
		this.env = env;
		this.population = new Population<>(env);
		population.populateRandomly();
	}

	public GeneticAlgorithmResult run() {
		for (int generation = 1; generation < env.generations(); generation++) {
			// buat populasi baru
			Population<C> newPopulation = population.getNewPopulationWithElit();

			while (!newPopulation.isFull()) {
				// Pilih 2 parent
				List<Individual<C>> parents = population.selectParents();
				Individual<C> parent1 = parents.get(0);
				Individual<C> parent2 = parents.get(1);

				// kalau probabilitas masuk untuk dilakukan crossover
				if (env.random().nextDouble() < env.pcrossover()) {
					List<Individual<C>> childrens = parent1.crossover(parent2, env.crossoverMethod());

					// kalau probabilitas masuk untuk dilakukan mutasi untuk anak pertama
					if (env.random().nextDouble() < env.pmutation()) {
						childrens.get(0).mutate(env.mutationMethod());
					}

					// kalau probabilitas masuk untuk dilakukan mutasi untuk anak kedua
					if (env.random().nextDouble() < env.pmutation()) {
						childrens.get(1).mutate(env.mutationMethod());
					}

					// tambahkan individu ke populasi baru
					newPopulation.addIndividual(childrens.get(0));
					newPopulation.addIndividual(childrens.get(1));
				} else {
					// Kalau tidak dilakukan crossover, masukkan kedua parent langsung ke populasi baru
					newPopulation.addIndividual(parent1);
					newPopulation.addIndividual(parent2);
				}
			}

			population = newPopulation;
		}

		Individual<C> bestIndividual = population.getBestIndividual();
		Point[] fireStations = Arrays.stream(bestIndividual.getFireStations())
				.mapToObj(cell -> env.map().cellToPoint(cell))
				.toArray(Point[]::new);
		return new GeneticAlgorithmResult(fireStations, bestIndividual.getCost());
	}
}
