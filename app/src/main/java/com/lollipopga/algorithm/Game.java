package com.lollipopga.algorithm;

import javax.swing.text.SmallAttributeSet;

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
        //hitung di setiap baris vertikal dan horizontal adakah yang sama elemennya(?)  tanpa ada penghalang
        int cntSame = 0;
        //looping cek setiap baris dan kolom 
        //apakah pada baris ada c sama c, h sama h, v sama v tanpa penghalang
        //begitu juga cek untuk setiap kolom

        //cek baris
        for(int i = 0; i < row; i++){
            for(int j = 0; j < colomn; j++){
                char pertama =mapSolution[i][j];
                if (!isTarget(current)) continue;
                for (int k = j + 1; k < colomn; k++) {
                char next = mapSolution[i][k];
                if (next == '.') continue;       // kosong, terus cek sampai habis
                if (next != current) break;      // terhalang c/h/v lain
                cntSame++;
                }
            }
        }
        
        //Cek setiap kolom
        for (int j = 0; j < colomn; j++) {
            for (int i = 0; i < row; i++) {
                char current = mapSolution[i][j];
                if (!isTarget(current)) continue;

                for (int k = i + 1; k < row; k++) {
                    char next = mapSolution[k][j];
                    if (next == '.') continue;       // kosong, terus cek sampai habis
                    if (next != current) break;      // terhalang c/h/v lain
                    cntSame++;
                }
            }
        }
        return cntSame;
    }
    private boolean isTarget(char c) { //boolean untuk cek ketemu elemen yang sama 
    return c == 'c' || c == 'h' || c == 'v';
    }

    public int countSingle() { //yang not lollipop
        //di loop -> cari yang -1 dari numbering lollipop
        int cntSingle = 0;
        for(int i =0;i< row;i++){
            for(int j = 0; j<colomn; j++){
                if(numberedLollipop[i][j] == -1){
                    cntSingle++;
                }
            }
        }
        return cntSingle;
    }

    public int countLollipop() { //yang lollipop 
        //dari numbering lollipop yang ada angkanya selain -1
        //ada berapa pasang(?)
        //cari angka max
        int maxLollipop = 0;
        for(int i =0;i< row;i++){
            for(int j = 0; j<colomn; j++){
                int curr = numberedLollipop[i][j];
                if(maxLollipop < curr){
                    maxLollipop = curr;
                }
            }
        }
        return maxLollipop;
    }

    public double countHeuristic() {
        //ambil dari merge map
        //H(s)=100(Neighbor + Same + NotLollipop) + Lollipop

        int Neighbor = countNeighbor(); //jumlah tetangga
        int Same = countSame(); //jumlah yang sama 
        int Notlollipop = countSingle(); //yang angkanya -1
        int lollipop = countLollipop(); //jumlah lollipop

        //rumus heuristic
        double heuristic = 100.0 *(Neighbor + Same + Notlollipop) + lollipop; 
        return heuristic; //mengembalikan nilai heuristic
    }

    public double countFitness() {
        //ambil dari heuristic 
        double heuristic = countHeuristic(); //memanggil nilai heuristic dari method di atas
        return 1.0 / (heuristic + 1.0); // rumus fitness
    }
}
