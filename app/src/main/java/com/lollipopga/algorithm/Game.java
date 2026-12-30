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
        int index = 1; //index untuk nomor Lollipop
        numberedLollipop = new int[row][column];

        //cek setiap elemen dalam map
        for (int r = 0; r < row; r++) {
            for (int c = 0; c < column; c++) {
                char currentElement = mapSolution[r][c];
                
                //kalau dia titik, buat jadi 0 di numbermap
                if (currentElement=='.') {
                    numberedLollipop[r][c] = 0;
                }

                //cek apakah dia v/h 
                if (currentElement=='v' || currentElement=='h') {
                    if (numberedLollipop[r][c]==0) {
                        numberedLollipop[r][c] = -1;
                    }
                }

                //klaau ketemu circle
                if (currentElement=='c') {
                    boolean haveNeighbor = false; // untuk memastikan dia sudah punya 1 tetangga
                    int res = 0;
                    //cek apakah tetangga sudah ada nomor
                    //cek tetangga atas bawah
                    if (r>=1 && numberedLollipop[r-1][c]<=0 && mapSolution[r-1][c]=='v') {
                        res = validationNeighbor(haveNeighbor, r, c, index);
                        if (res!=-1) {
                            haveNeighbor = true;
                            index++;
                        }
                        numberedLollipop[r-1][c] = res;
                    }
                    if (r+1<row && numberedLollipop[r+1][c]<=0 && mapSolution[r+1][c]=='v') {
                        res = validationNeighbor(haveNeighbor, r, c, index);
                        if (res!=-1) {
                            haveNeighbor = true;
                            index++;
                        }
                        numberedLollipop[r+1][c] = res;
                    }
                    //cek tetangga kiri kanan
                    if (c>=1 && numberedLollipop[r][c-1]<=0 && mapSolution[r][c-1]=='h') {
                        res = validationNeighbor(haveNeighbor, r, c, index);
                        if (res!=-1) {
                            haveNeighbor = true;
                            index++;
                        }
                        numberedLollipop[r][c-1] = res;
                    }
                    if (c+1<column && numberedLollipop[r][c+1]<=0 && mapSolution[r][c+1]=='h') {
                        res = validationNeighbor(haveNeighbor, r, c, index);
                        if (res!=-1) {
                            haveNeighbor = true;
                            index++;
                        }
                        numberedLollipop[r][c+1] = res;
                    }

                    //kalo gapunya tetangga, anggap circle itu bukan lollipop
                    if(!haveNeighbor) {
                        numberedLollipop[r][c] = -1;
                    }
                }
            }
        }

        return numberedLollipop;
    }

    public int validationNeighbor(boolean haveNeighbor, int r, int c, int index) {
        // r dan c merupakan index circle
        //kalo udh punya tetangga langsung keluarkan -1
        if (haveNeighbor) {
            return -1;
        }

        //kalau belm punya tetangga, ubah index circle juga
        numberedLollipop[r][c] = index;      
        return index;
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
