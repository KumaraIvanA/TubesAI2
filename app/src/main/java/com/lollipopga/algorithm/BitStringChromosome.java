package com.lollipopga.algorithm;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Kelas chromosome yang menggunakan konsep bitstring.
 * 
 * @author Kumara Ivan Anuraga
 */
public class BitStringChromosome extends Chromosome<BitStringChromosome> {
	private char[] bitString;
	private Environment env;
	// daftar elemen yang dapat dimasukkan ke dalam array bitString, bisa berupa kosong, garis horizontal,garis vertikal, atau bulat
	private static final char[] ALLEL = {'.','h','v','c'};

	//untuk mencetak isi kromosom
	public void print() {
		for (char b : bitString) {
			System.out.print(b);
		}
		System.out.println();
	}

	public BitStringChromosome(char[] bitString, Environment env) {
		this.bitString = bitString;
		this.env = env;
	}

	//Buat individu awal secara acak
	public BitStringChromosome(Environment env) {
		//panjang kromosom = banyak sel kosong pada peta
		this.bitString = new char[env.map().getNEmptyCells()];
		this.env = env;
		//setiap sel akan diisi dengan satu elemen acak dari ALLEL
		for (int i = 0; i < bitString.length; i++) {
			bitString[i] = ALLEL[env.random().nextInt(ALLEL.length)];
		}
	}

	public BitStringChromosome[] crossoverSingle(BitStringChromosome other) {
		// Menentukan titik potong jika kromosom tidak kosong
		int cutoff = 0;
		if (bitString.length > 0) {
			cutoff = env.random().nextInt(bitString.length);
		}

		// Membuat array untuk dua anak
		char[] childBits1 = new char[bitString.length];
		char[] childBits2 = new char[bitString.length];

		// Sebelum titik potong, anak pertama mendapat gen induk pertama
		// dan anak kedua mendapat gen induk kedua
		for (int i = 0; i < cutoff; i++) {
			childBits1[i] = bitString[i];
			childBits2[i] = other.bitString[i];
		}

		// Mulai dari titik potong, anak pertama mendapat gen induk kedua
		// dan anak kedua mendapat gen induk pertama
		for (int i = cutoff; i < bitString.length; i++) {
			childBits1[i] = other.bitString[i];
			childBits2[i] = bitString[i];
		}

		// Array untuk menyimpan dua kromosom anak baru
		BitStringChromosome[] childrens = new BitStringChromosome[2];

		// Bungkus setiap anak menjadi kromosom dan masukkan ke dalam array
		childrens[0] = new BitStringChromosome(childBits1, env);
		childrens[1] = new BitStringChromosome(childBits2, env);
		return childrens;
	}

	public BitStringChromosome[] crossoverUniform(BitStringChromosome other) {
		// Membuat array untuk dua anak 
		char[] childBits1 = new char[bitString.length];
		char[] childBits2 = new char[bitString.length];

		for (int i = 0; i < bitString.length; i++) {
			//Secara acak tentukan induk mana yang akan memberikan gen untuk anak pertama dan anak kedua
			if (env.random().nextBoolean()) {
				childBits1[i] = bitString[i];
				childBits2[i] = other.bitString[i];
			} 
			//Hanya menukar gen induk yang akan didapatkan oleh anak
			//Misal anak 1 jadi mendapat gen induk kedua, dan anak 2 jadi mendapat gen induk pertama
			else {
				childBits1[i] = other.bitString[i];
				childBits2[i] = bitString[i];
			}
		}

		//Array untuk menyimpan dua kromosom anak baru
		BitStringChromosome[] childrens = new BitStringChromosome[2];

		//Bungkus setiap anak menjadi kromosom dan dimasukkan ke dalam array 
		childrens[0] = new BitStringChromosome(childBits1, env);
		childrens[1] = new BitStringChromosome(childBits2, env);
		return childrens;
	}

	public BitStringChromosome mutateType1() {
		//Buat salinan dari kromosom asli 
		char[] newBitString = bitString.clone();

		// Kalau peta tidak memiliki sel kosong, sehingga panjang kromosom 0  
		if (newBitString.length == 0) {
			return new BitStringChromosome(newBitString, env);
		}

		//Pilih 1 sel acak untuk dilakukan mutasi 
		int idx = env.random().nextInt(newBitString.length);

		//Untuk mengambil elemen2 yang dapat menjadi pilihan mutasi
		List<Character> pilihanElemen = new ArrayList<Character>();
		for (char a : ALLEL) {
			//Ambil elemen-elemen yang berbeda dari elemen lama yang akan di mutasi 
			if (a != newBitString[idx]) {
				pilihanElemen.add(a);
			}
		}

		//ganti isi elemen lama dengan elemen baru secara acak berdasarkan daftar yang tadi sudah dibuat
		newBitString[idx] = pilihanElemen.get(env.random().nextInt(pilihanElemen.size()));

		return new BitStringChromosome(newBitString, env);
	}

	public BitStringChromosome mutateType2() {
		// Buat salinan dari kromosom asli
		char[] newBitString = bitString.clone();
		char[][] map = env.map().getMap();

		// Menyimpan indeks gen yang masih kosong
		List<Integer> kandidat = new ArrayList<Integer>();
		for (int i = 0; i < newBitString.length; i++) {
			if (newBitString[i] == '.') {
				kandidat.add(i);
			}
		}

		// Mengacak urutan kandidat mutasi
		Collections.shuffle(kandidat, env.random());

		for (int idx : kandidat) {
			// Mencari posisi baris dan kolom pada peta
			int posisi = env.map().getEmptyCells().get(idx);
			int r = posisi / env.map().getCols();
			int c = posisi % env.map().getCols();

			// Jika terdapat lingkaran di atas atau bawah
			if ((r > 0 && map[r-1][c] == 'c') ||
				(r < map.length-1 && map[r+1][c] == 'c')) {
				newBitString[idx] = 'v';
			}
			// Jika terdapat lingkaran di kiri atau kanan
			else if ((c > 0 && map[r][c-1] == 'c') ||
					 (c < map[0].length-1 && map[r][c+1] == 'c')) {
				newBitString[idx] = 'h';
			}
			// Jika terdapat batang vertikal di atas atau bawah
			else if ((r > 0 && map[r-1][c] == 'v') ||
					 (r < map.length-1 && map[r+1][c] == 'v')) {
				newBitString[idx] = 'c';
			}
			// Jika terdapat batang horizontal di kiri atau kanan
			else if ((c > 0 && map[r][c-1] == 'h') ||
					 (c < map[0].length-1 && map[r][c+1] == 'h')) {
				newBitString[idx] = 'c';
			}
			// Jika tidak ada tetangga yang sesuai, cek kandidat berikutnya
			else {
				continue;
			}

			return new BitStringChromosome(newBitString, env);
		}

		// Jika tidak ada kandidat yang sesuai, kromosom tetap sama
		return new BitStringChromosome(newBitString, env);
	}

	public char[] decode() {
		// Membuat salinan kromosom sebagai hasil solusi
		char[] result = bitString.clone();

		return result;
	}

	public char[] getBitString() {
		return bitString;
	}

}
