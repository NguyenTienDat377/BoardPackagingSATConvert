package model;

import com.google.ortools.sat.BoolVar;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Board {
    private int[][] board;
    private BoolVar[][][] x_ijr; // Decision variables
    private BoolVar[][] y_ij;
    private Map<Integer, ArrayList<Position>> A_r; // Possible starting positions for each rectangle
    private Map<Position, Map<Integer, ArrayList<Position>>> B_ijr; // For each position, which rectangles can cover it and their starting positions
    public Map<Integer, ArrayList<Position>> create_A_r(int m, int n, int r, Rectangle[] rectangles) {
        Map<Integer, ArrayList<Position>> A_r = new HashMap<>();
        for (int k = 0; k < r; k++) {
            ArrayList<Position> positions = new ArrayList<>();
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    if (i + rectangles[k].getLength() <= m && j + rectangles[k].getWidth() <= n) {
                        positions.add(new Position(i, j));
                    }
                }
            }
            A_r.put(k, positions);
        }
        this.A_r = A_r;
        return A_r;
    }
    public Map<Position, Map<Integer, ArrayList<Position>>> create_B_ijr(int m, int n, int r, Rectangle[] rectangles) {
        Map<Position, Map<Integer, ArrayList<Position>>> B_ijr = new HashMap<>();

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                Position pos = new Position(i, j);
                B_ijr.put(pos, new HashMap<>());
            }
        }

        for (int k = 0; k < r; k++) {
            for (Position startPos : A_r.get(k)) {
                int startI = startPos.getX();
                int startJ = startPos.getY();

                for (int i = startI; i < startI + rectangles[k].getLength(); i++) {
                    for (int j = startJ; j < startJ + rectangles[k].getWidth(); j++) {
                        Position coveredPos = new Position(i, j);

                        Map<Integer, ArrayList<Position>> rectMap = B_ijr.get(coveredPos);
                        if (!rectMap.containsKey(k)) {
                            rectMap.put(k, new ArrayList<>());
                        }
                        rectMap.get(k).add(startPos);
                    }
                }
            }
        }
        this.B_ijr = B_ijr;
        return B_ijr;
    }
}
