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

	//INI DIBENERIN SAMA SASA
	public BitStringChromosome[] crossoverSingle(BitStringChromosome other) {
		int cutoff = env.random().nextInt(bitString.length);

		boolean[] childBits1 = new boolean[bitString.length];
		boolean[] childBits2 = new boolean[bitString.length];
		for (int i = 0; i < cutoff; i++) {
			childBits1[i] = bitString[i];
			childBits2[i] = other.getBitString()[i];
		}

		for (int i = cutoff; i < bitString.length; i++) {
			childBits1[i] = other.getBitString()[i];
			childBits2[i] = bitString[i];
		}

		repair(childBits1);
		repair(childBits2);

		BitStringChromosome[] childrens = new BitStringChromosome[2];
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

	//INI DIBENERIN SAMA SASA
	public BitStringChromosome mutateType2() {
		// Return awal jika semua petak berisi FS.
		if (bitString.length == env.nFireStations()) {
			return new BitStringChromosome(bitString, env);
		}

		List<Integer> froms = new ArrayList<Integer>();
		for (int i = 0; i < bitString.length; i++) {
			if (bitString[i]) {
				froms.add(i);
			}
		}

		Collections.shuffle(froms, env.random());

		for (int from : froms) {
			int direction = env.random().nextBoolean() ? 1 : -1;
			int[] tos = { from + direction, from - direction };

			for (int to : tos) {
				if (to < 0 || to >= bitString.length) {
					continue;
				}

				if (bitString[to]) {
					continue;
				}

				boolean[] newBitString = bitString.clone();
				newBitString[from] = false;
				newBitString[to] = true;

				return new BitStringChromosome(newBitString, env);
			}
		}

		return new BitStringChromosome(bitString, env);
	}

	//INI DIBENERIN SAMA SASA
	public char[] decode() {
		int[] result = new int[env.nFireStations()];

		int resultCounter = 0;
		for (int i = 0; i < bitString.length; i++) {
			if (bitString[i]) {
				result[resultCounter] = i;
				resultCounter++;
			}
		}

		return result;
	}

	//INI DIKOMEN DULU AWALNYA INI BUAT BENERIN ISI ARRAY KALAU GA SESUAI SAMA ATURAN GAMESNYA (TP INI MASIH VERSI FIRESTATION)
	// private void repair(boolean[] bits) {
	// 	int ones = 0;
	// 	for (boolean bit : bits) {
	// 		if (bit) {
	// 			ones++;
	// 		}
	// 	}

	// 	while (ones > env.nFireStations()) {
	// 		int i = env.random().nextInt(bits.length);
	// 		if (bits[i]) {
	// 			bits[i] = false;
	// 			ones--;
	// 		}
	// 	}

	// 	while (ones < env.nFireStations()) {
	// 		int i = env.random().nextInt(bits.length);
	// 		if (!bits[i]) {
	// 			bits[i] = true;
	// 			ones++;
	// 		}
	// 	}
	// }

	public char[] getBitString() {
		return bitString;
	}

}
