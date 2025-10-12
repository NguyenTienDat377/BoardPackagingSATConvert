package encoding.constraint;

import com.google.ortools.sat.CpModel;
import com.google.ortools.sat.IntVar;
import encoding.Constraints;
import model.Board;
import model.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NegativeRewardCells implements Constraints {
    @Override
    public void post(CpModel model, Board board) {
        int[][] boardArray = board.getBoard();
        Map<Position, Map<Integer, ArrayList<Position>>> B_ijr = board.getB_ijr();
        for (int i = 0; i < boardArray.length; i++) {
            for (int j = 0; j < boardArray[i].length; j++) {
                if (boardArray[i][j] >= 0) continue; //Skip positive reward cells
                Position pos = new Position(i, j);
                Map<Integer, ArrayList<Position>> rectMap = B_ijr.get(pos);
                if (rectMap.isEmpty()) continue; // No rectangles can cover this position
                List<IntVar> vars = new ArrayList<>();
                List<Integer> coeffs = new ArrayList<>();
                for (Integer k : rectMap.keySet()) {
                    for (Position p : rectMap.get(k)) {


                    }
                }
            }
        }
    }
}
