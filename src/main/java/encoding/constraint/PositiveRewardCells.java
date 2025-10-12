package encoding.constraint;

import com.google.ortools.sat.CpModel;
import com.google.ortools.sat.Literal;
import encoding.Constraints;
import model.Board;
import model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PositiveRewardCells implements Constraints {
    @Override
    public void post(CpModel model, Board board) {
        Map<Integer, ArrayList<Position>> A_r = board.getA_r();
        Map<Position, Map<Integer, ArrayList<Position>>> B_ijr = board.getB_ijr();
        int[][] boardArray = board.getBoard();
        for (int i = 0; i < boardArray.length; i++) {
            for (int j = 0; j < boardArray[i].length; j++) {
                if (boardArray[i][j] < 0) continue; //Skip negative reward cells
                Position pos = new Position(i, j);
                Map<Integer, ArrayList<Position>> rectMap = B_ijr.get(pos);
                if (rectMap.isEmpty()) continue; // No rectangles can cover this position
                for (Integer k : rectMap.keySet()) {
                    List<Literal> clause = new ArrayList<>();
                    for (Position p : rectMap.get(k)) {
                        clause.add(board.getX_ijr()[p.getX()][p.getY()][k]);
                    }
                    clause.add(board.getY_ij()[i][j].not());
                    model.addBoolOr(clause.toArray(new Literal[0]));
                    for  (Position p : rectMap.get(k)) {
                        model.addImplication(board.getX_ijr()[p.getX()][p.getY()][k], board.getY_ij()[i][j]);
                    }
                }
            }
        }
    }
}
