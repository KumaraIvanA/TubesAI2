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
        int notLollipop = 0;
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
                        notLollipop--;
                        numberedLollipop[r][c] = notLollipop;
                    }
                }

                //klaau ketemu circle
                if (currentElement=='c') {
                    boolean haveNeighbor = false; // untuk memastikan dia sudah punya 1 tetangga
                    int res = 0;
                    //cek apakah tetangga sudah ada nomor
                    //cek tetangga atas bawah
                    if (r>=1 && numberedLollipop[r-1][c]<=0 && mapSolution[r-1][c]=='v') {
                        res = validationNeighbor(haveNeighbor, r, c, index, notLollipop);
                        if (res>=0) {
                            haveNeighbor = true;
                            index++;
                        } else {
                            notLollipop=res;
                        }
                        numberedLollipop[r-1][c] = res;
                    }
                    if (r+1<row && numberedLollipop[r+1][c]<=0 && mapSolution[r+1][c]=='v') {
                        res = validationNeighbor(haveNeighbor, r, c, index, notLollipop);
                        if (res>=0) {
                            haveNeighbor = true;
                            index++;
                        } else {
                            notLollipop=res;
                        }
                        numberedLollipop[r+1][c] = res;
                    }
                    //cek tetangga kiri kanan
                    if (c>=1 && numberedLollipop[r][c-1]<=0 && mapSolution[r][c-1]=='h') {
                        res = validationNeighbor(haveNeighbor, r, c, index, notLollipop);
                        if (res>=0) {
                            haveNeighbor = true;
                            index++;
                        } else {
                            notLollipop=res;
                        }
                        numberedLollipop[r][c-1] = res;
                    }
                    if (c+1<column && numberedLollipop[r][c+1]<=0 && mapSolution[r][c+1]=='h') {
                        res = validationNeighbor(haveNeighbor, r, c, index, notLollipop);
                        if (res>=0) {
                            haveNeighbor = true;
                            index++;
                        } else {
                            notLollipop=res;
                        }
                        numberedLollipop[r][c+1] = res;
                    }

                    //kalo gapunya tetangga, anggap circle itu bukan lollipop
                    if(!haveNeighbor) {
                        notLollipop--;
                        numberedLollipop[r][c] = notLollipop;
                    }
                }
            }
        }

        return numberedLollipop;
    }

    public int validationNeighbor(boolean haveNeighbor, int r, int c, int index, int notLollipop) {
        // r dan c merupakan index circle
        //kalo udh punya tetangga langsung keluarkan -1
        if (haveNeighbor) {
            notLollipop--;
            return notLollipop;
        }

        //kalau belm punya tetangga, ubah index circle juga
        numberedLollipop[r][c] = index;      
        return index;
    }

    public int countNeighbor() {
        //cek bawah dan kanan apakah ada ytang sebelahan
        int currentIndex = 0;
        int countNeighbor = 0;
        for (int r = 0; r<row; r++) {
            for (int c = 0; c<column; c++) {
                currentIndex = numberedLollipop[r][c];
                //cek bawah
                if (r+1 < row && numberedLollipop[r+1][c] != currentIndex) {
                    countNeighbor++;
                }
                //cek kanan
                if (c+1 < column && numberedLollipop[r][c+1] != currentIndex) {
                    countNeighbor++;
                }
            }
        }

        return countNeighbor;
    }

    public int countSame() {
        //hitung di setiap baris vertikal dan horizontal adakah yang sama elemennya(?)  tanpa ada penghalang
        int cntSame = 0;
        //looping cek setiap baris dan kolom 
        //apakah pada baris ada c sama c, h sama h, v sama v tanpa penghalang
        //begitu juga cek untuk setiap kolom

        //cek baris
        for(int i = 0; i < row; i++){
            for(int j = 0; j < column; j++){
                char current =mapSolution[i][j];
                if (!isTarget(current)) continue;
                for (int k = j + 1; k < column; k++) {
                char next = mapSolution[i][k];
                if (next == '.') continue;       // kosong, terus cek sampai habis
                if (next != current) break;      // terhalang c/h/v lain
                cntSame++;
                }
            }
        }
        
        //Cek setiap kolom
        for (int j = 0; j < column; j++) {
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

    public int countNotLollipop() { //yang not lollipop
        //di loop -> cari yang negatif dari numbering lollipop
        int cntNotLollipop = 0;
        for(int i =0;i< row;i++){
            for(int j = 0; j<column; j++){
                if(numberedLollipop[i][j] <= 0){
                    cntNotLollipop++;
                }
            }
        }
        return cntNotLollipop;
    }

    public int countLollipop() { //yang lollipop 
        //dari numbering lollipop yang ada angkanya selain -1
        //ada berapa pasang(?)
        //cari angka max
        int maxLollipop = 0;
        for(int i =0;i< row;i++){
            for(int j = 0; j<column; j++){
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
        int Notlollipop = countNotLollipop(); //yang angkanya -1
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
