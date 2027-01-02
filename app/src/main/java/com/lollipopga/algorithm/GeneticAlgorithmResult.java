package com.lollipopga.algorithm;

/**
 * Record untuk menyimpan hasil dari perjalanan <i>genetic algorithm</i>
 *
 * @author Kumara Ivan Anuraga
 */
public record GeneticAlgorithmResult(long time, long generations, double cost) {
	@Override
	public String toString() {
		return String.format("%.5f - %d generations (%d ms)", cost, generations, time);
	}
}
