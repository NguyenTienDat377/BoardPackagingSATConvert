package encoding.constraint;

import com.google.ortools.sat.BoolVar;
import com.google.ortools.sat.CpModel;
import com.google.ortools.sat.LinearExpr;
import com.google.ortools.sat.LinearExprBuilder;
import encoding.Constraints;
import model.Board;
import model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NegativeRewardCells implements Constraints {
    @Override
    public void post(CpModel model, Board board) {
        int[][] boardArray = board.getBoard();
        Map<Position, Map<Integer, ArrayList<Position>>> B_ijr = board.getB_ijr();
        int R = board.getA_r().size(); // Number of rectangles

        for (int i = 0; i < boardArray.length; i++) {
            for (int j = 0; j < boardArray[i].length; j++) {
                if (boardArray[i][j] >= 0) continue; //Skip positive reward cells
                Position pos = new Position(i, j);
                Map<Integer, ArrayList<Position>> rectMap = B_ijr.get(pos);
                if (rectMap.isEmpty()) continue; // No rectangles can cover this position

                // Collect all x_uvr variables that can cover position (i,j)
                List<BoolVar> vars = new ArrayList<>();
                for (Integer k : rectMap.keySet()) {
                    for (Position p : rectMap.get(k)) {
                        vars.add(board.getX_ijr()[p.getX()][p.getY()][k]);
                    }
                }

                // PB constraint: |R| * y_ij <= sum of x_uvr
                // Rearranged: sum of x_uvr >= |R| * y_ij
                if (!vars.isEmpty()) {
                    // Build: sum(x_uvr) - |R| * y_ij >= 0
                    LinearExprBuilder builder = LinearExpr.newBuilder();

                    // Add all x_uvr with coefficient +1
                    for (BoolVar var : vars) {
                        builder.addTerm(var, 1);
                    }

                    // Add -|R| * y_ij
                    builder.addTerm(board.getY_ij()[i][j], -R);

                    // Constraint: builder >= 0
                    model.addGreaterOrEqual(builder, 0);
                }
            }
        }
    }
}
