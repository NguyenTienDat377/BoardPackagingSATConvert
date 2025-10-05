package encoding.constraint;

import com.google.ortools.sat.BoolVar;
import com.google.ortools.sat.Constraint;
import com.google.ortools.sat.CpModel;
import com.google.ortools.sat.Literal;
import encoding.Constraints;
import model.Board;
import model.Position;

import java.util.ArrayList;
import java.util.Map;

public class AMOPlacementPerRec implements Constraints {
    @Override
    public void post(CpModel model, Board board) {
        Map<Integer, ArrayList<Position>> A_r = board.getA_r();
        for (int k = 0; k < A_r.size(); k++) {
            ArrayList<Position> pos = A_r.get(k);
            for (int i = 0; i < pos.size(); i++) {
                for (int j = i + 1; j < pos.size(); j++) {
                    Position Pos1 = pos.get(i);
                    Position Pos2 = pos.get(j);
                    BoolVar var1 = board.getX_ijr()[Pos1.getX()][Pos1.getY()][k];
                    BoolVar var2 = board.getX_ijr()[Pos2.getX()][Pos2.getY()][k];
                    model.addBoolOr(new Literal[]{var1.not(), var2.not()});
                }
            }
        }
    }
}
