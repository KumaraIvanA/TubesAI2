package com.lollipopga.algorithm;

import com.lollipopga.utility.Map;

public class Game {
    private Map initialCondition;
    private Chromosome solutionChromosome;
    private char[] solution;
    private char[][] mapSolution;
    private int[][] numberedLollipop;
    private int row;
    private int column;

    public Game(Map initialCondition, Chromosome solutionChromosome) {
        this.initialCondition = initialCondition;
        this.solutionChromosome = solutionChromosome;
        this.solution = solutionChromosome.decode();
        this.mapSolution = initialCondition.getMap();
        this.row = mapSolution.length;
        this.column = mapSolution[0].length;
        this.numberedLollipop = new int[row][column];
    }

    public char[][] mergeMapChromosome() {
        int chromosomeIndex = 0;

        for (int i = 0; i < row; i++) {
            for (int j = 0; j < column; j++) {
                if (mapSolution[i][j]=='.') {
                    mapSolution[i][j] = solution[chromosomeIndex];
                    chromosomeIndex++;
                }
            }
        }

        return mapSolution;
    }

    public int[][] numberingLollipop() {
        
    }

    public int countNeighbor() {

    }

    public int countSame() {

    }

    public int countSingle() {

    }

    public int countLollipop() {

    }

    public double countHeuristic() {

    }

    public double countFitness() {

    }
}
