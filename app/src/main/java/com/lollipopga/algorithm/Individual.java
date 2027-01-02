package com.lollipopga.algorithm;

import java.util.ArrayList;
import java.util.List;

import com.lollipopga.config.CrossoverMethod;
import com.lollipopga.config.MutationMethod;

/**
 * Kelas yang merepresentasikan sebuah individu dengan sebuah kromosom
 *
 * @author Clarisa Helena
 */
public class Individual<C extends Chromosome<C>> implements Comparable<Individual<C>> {
	private C chromosome;
	private Environment env;
	private double cost;
	private double fitness;

	public Individual(C chromosome, Environment env) {
		this.chromosome = chromosome;
		this.env = env;
		setFitness();
	}

	public static <C extends Chromosome<C>> Individual<C> createRandom(Environment env) {
		switch (env.chromosomeType()) {
			case BITSTRING:
				return (Individual<C>) new Individual<BitStringChromosome>(new BitStringChromosome(env), env);
			default:
				return null;
		}
	}

	public List<Individual<C>> crossover(Individual<C> other, CrossoverMethod crossoverMethod) {
		C[] childrens;
		switch (crossoverMethod) {
			case SINGLE:
				childrens = chromosome.crossoverSingle(other.chromosome);
				break;
			case UNIFORM:
				childrens = chromosome.crossoverUniform(other.chromosome);
				break;
			default:
				throw new IllegalArgumentException(
						String.format("Unknown crossover method: %s", crossoverMethod.toString()));
		}

		List<Individual<C>> newIndividuals = new ArrayList<Individual<C>>();
		newIndividuals.add(new Individual<>(childrens[0], env));
		newIndividuals.add(new Individual<>(childrens[1], env));
		return newIndividuals;
	}

	public void mutate(MutationMethod mutationMethod) {
		switch (mutationMethod) {
			case TYPE1:
				this.chromosome = chromosome.mutateType1();
				break;
			case TYPE2:
				this.chromosome = chromosome.mutateType2();
				break;
			default:
				throw new IllegalArgumentException(
						String.format("Unknown mutation method: %s", mutationMethod.toString()));
		}
		this.setFitness();
	}

	private void setFitness() {
		Game game = new Game(env.map(), chromosome);
		this.cost = game.countHeuristic();
		this.fitness = 1.0 / (cost + 1.0);
	}

	@Override
	public int compareTo(Individual<C> other) {
		if (this.fitness > other.fitness) {
			return -1;
		} else if (this.fitness < other.fitness) {
			return 1;
		} else {
			return 0;
		}
	}

	public double getCost() {
		return cost;
	}

	public double getFitness() {
		return fitness;
	}
}
