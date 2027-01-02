package com.lollipopga.algorithm;

import java.util.List;

/**
 * Kelas yang berfungsi untuk menjalankan <i>genetic algorithm</i>
 * 
 * @author Natasya Keisya Hartono
 */
public class GeneticAlgorithm<C extends Chromosome<C>> {
	private Environment env;
	private Population<C> population;
	private long generation;
	private long startTime;
	private long endTime;

	private static final double STAGNANT_CUTOFF = 0.50;

	public GeneticAlgorithm(Environment env) {
		this.env = env;
		this.population = new Population<>(env);
		population.populateRandomly();
	}

	public GeneticAlgorithmResult run() {
		startTime = System.currentTimeMillis();

		double bestFitness = Double.MIN_VALUE;
		int stagnationCounter = 0;

		for (generation = 0; generation < env.generations(); generation++) {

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
					// Kalau tidak dilakukan crossover, masukkan kedua parent langsung ke populasi
					// baru
					newPopulation.addIndividual(parent1);
					newPopulation.addIndividual(parent2);
				}

				double currentBestFitness = population.getBestIndividual().getFitness();
				if (currentBestFitness <= bestFitness) {
					stagnationCounter++;
				} else {
					stagnationCounter = 0;
					bestFitness = currentBestFitness;
				}

				// if (stagnationCounter >= env.generations() * STAGNANT_CUTOFF) {
				// 	break;
				// }
			}

			population = newPopulation;
		}

		Individual<C> bestIndividual = population.getBestIndividual();
		endTime = System.currentTimeMillis();
		return new GeneticAlgorithmResult(endTime - startTime, generation, bestIndividual.getCost());
	}
}
