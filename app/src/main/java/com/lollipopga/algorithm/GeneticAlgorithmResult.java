package com.lollipopga.algorithm;

import com.lollipopga.utility.Point;

/**
 * Kelas yang berisi hasil dari perjalanan <i>genetic algorithm</i>
 *
 * @author Kumara Ivan Anuraga
 */
public class GeneticAlgorithmResult {
	private Point[] lollipop;
	private double cost;
	
	public GeneticAlgorithmResult(Point[] lollipop, double cost) {
		this.lollipop = lollipop;
		this.cost = cost;
	}

	public double getCost() {
		return cost;
	}

	@Override
	public String toString() {
		StringBuilder str = new StringBuilder();

		str.append(lollipop.length)
			.append(' ')
			.append(String.format("%.5f", cost));
		for (Point p : lollipop) {
			str.append('\n')
				.append(p.r)
				.append(' ')
				.append(p.c);
		}

		return str.toString();
	}
}
