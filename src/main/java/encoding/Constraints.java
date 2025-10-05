package encoding;

import com.google.ortools.sat.CpModel;
import model.Board;

public interface Constraints {
    void post(CpModel model, Board board);
}
