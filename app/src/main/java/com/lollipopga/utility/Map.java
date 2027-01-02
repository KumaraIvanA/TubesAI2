package com.lollipopga.utility;

import java.util.ArrayList;
import java.util.List;

/**
 * Kelas yang merepresentasikan lingkungan masalah firestation
 * 
 * @author Natasya Keisya Hartono
 */
public class Map {
	private char[][] map;
	private List<Integer> emptyCells = new ArrayList<Integer>();

	public Map(char[][] map) {
		this.map = map;

		int cellCounter = 0;
		for (char[] row : map) {
			for (char cell : row) {
				if (cell == '.') {
					emptyCells.add(cellCounter);
				}

				cellCounter++;
			}
		}
	}

	public char[][] getMap() {
		return map;
	}

	public int getRows() {
		return map.length;
	}

	public int getCols() {
		return map[0].length;
	}

	public List<Integer> getEmptyCells() {
		return emptyCells;
	}

	public int getNEmptyCells() {
		return emptyCells.size();
	}

	public char getCellAt(int index) {
		int row = index / map[0].length;
		int col = index % map[0].length;
		return map[row][col];
	}
}
