package solver;

import com.google.ortools.sat.*;
import encoding.Constraints;
import encoding.constraint.AMOPlacementPerRec;
import model.Board;
import model.Position;
import model.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SolverRunner {
    private final Board board;
    private final Rectangle[] rectangles;
    private final List<Constraints> constraints = new ArrayList<>(){};
    private CpModel model;

    public SolverRunner(Board board, Rectangle[] rectangles, List<Constraints> constraints) {
        this.board = board;
        this.rectangles = rectangles;
        this.constraints = constraints;
    }



    /**
     * Build the CP model with all constraints and objective
     */
    private void buildModel(int objectiveBound, boolean isUpperBound) {
        model = new CpModel();


        // Add all constraints to the model
        for (Constraints constraint : constraints) {
            constraint.post(model, board);
        }

        // Build objective: minimize total cost or maximize reward
        LinearExprBuilder objectiveBuilder = LinearExpr.newBuilder();

        // Add cost of rectangles used
        for (int k = 0; k < rectangles.length; k++) {
            for (int i = 0; i < board.getBoard().length; i++) {
                for (int j = 0; j < board.getBoard()[i].length; j++) {
                    if (board.getX_ijr()[i][j][k] != null) {
                        objectiveBuilder.addTerm(board.getX_ijr()[i][j][k], rectangles[k].getCost());
                    }
                }
            }
        }

        // Add/subtract rewards from cells
        int[][] boardArray = board.getBoard();
        for (int i = 0; i < boardArray.length; i++) {
            for (int j = 0; j < boardArray[i].length; j++) {
                if (board.getY_ij()[i][j] != null) {
                    // Negative coefficient for rewards (we want to maximize rewards = minimize negative rewards)
                    objectiveBuilder.addTerm(board.getY_ij()[i][j], -boardArray[i][j]);
                }
            }
        }

        LinearExpr objective = objectiveBuilder.build();

        // Add objective bound constraint
        if (isUpperBound) {
            model.addLessOrEqual(objective, objectiveBound);
        } else {
            model.addGreaterOrEqual(objective, objectiveBound);
        }

        // Set as minimization objective
        model.minimize(objective);
    }

    /**
     * Solve with a specific objective bound
     */
    public SolutionResult solveWithBound(int objectiveBound, boolean isUpperBound, double timeLimit) {
        buildModel(objectiveBound, isUpperBound);

        CpSolver solver = new CpSolver();
        solver.getParameters().setMaxTimeInSeconds(timeLimit);
        solver.getParameters().setLogSearchProgress(true);

        CpSolverStatus status = solver.solve(model);

        return new SolutionResult(status, solver.objectiveValue(), solver.wallTime(), solver.numBranches());
    }

    /**
     * Binary search from LB to UB to find optimal solution
     */
    public OptimizationResult optimizeBinarySearch(int lowerBound, int upperBound, double timeLimitPerRun) {
        System.out.println("Starting binary search optimization from LB=" + lowerBound + " to UB=" + upperBound);

        int bestObjective = upperBound;
        CpSolverStatus bestStatus = CpSolverStatus.UNKNOWN;
        int iterations = 0;

        while (lowerBound <= upperBound) {
            iterations++;
            int mid = lowerBound + (upperBound - lowerBound) / 2;

            System.out.println("\n--- Iteration " + iterations + " ---");
            System.out.println("Trying objective bound: " + mid);

            SolutionResult result = solveWithBound(mid, true, timeLimitPerRun);

            System.out.println("Status: " + result.status);
            if (result.status == CpSolverStatus.OPTIMAL || result.status == CpSolverStatus.FEASIBLE) {
                System.out.println("Objective value: " + result.objectiveValue);
                bestObjective = (int) result.objectiveValue;
                bestStatus = result.status;
                upperBound = mid - 1; // Try to find better solution
            } else {
                lowerBound = mid + 1; // Infeasible, need higher bound
            }
        }

        return new OptimizationResult(bestStatus, bestObjective, iterations);
    }

    /**
     * Linear search from LB to UB
     */
    public OptimizationResult optimizeLinearSearch(int lowerBound, int upperBound, double timeLimitPerRun) {
        System.out.println("Starting linear search optimization from LB=" + lowerBound + " to UB=" + upperBound);

        int bestObjective = upperBound;
        CpSolverStatus bestStatus = CpSolverStatus.UNKNOWN;

        for (int bound = lowerBound; bound <= upperBound; bound++) {
            System.out.println("\n--- Testing bound: " + bound + " ---");

            SolutionResult result = solveWithBound(bound, true, timeLimitPerRun);

            System.out.println("Status: " + result.status);
            if (result.status == CpSolverStatus.OPTIMAL || result.status == CpSolverStatus.FEASIBLE) {
                System.out.println("Objective value: " + result.objectiveValue);
                bestObjective = (int) result.objectiveValue;
                bestStatus = result.status;
            } else {
                break; // Stop if infeasible
            }
        }

        return new OptimizationResult(bestStatus, bestObjective, upperBound - lowerBound + 1);
    }

    /**
     * Result of a single solve
     */
    public static class SolutionResult {
        public final CpSolverStatus status;
        public final double objectiveValue;
        public final double wallTime;
        public final long numBranches;

        public SolutionResult(CpSolverStatus status, double objectiveValue, double wallTime, long numBranches) {
            this.status = status;
            this.objectiveValue = objectiveValue;
            this.wallTime = wallTime;
            this.numBranches = numBranches;
        }
    }

    /**
     * Result of optimization run
     */
    public static class OptimizationResult {
        public final CpSolverStatus status;
        public final int bestObjective;
        public final int iterations;

        public OptimizationResult(CpSolverStatus status, int bestObjective, int iterations) {
            this.status = status;
            this.bestObjective = bestObjective;
            this.iterations = iterations;
        }

        @Override
        public String toString() {
            return "OptimizationResult{" +
                    "status=" + status +
                    ", bestObjective=" + bestObjective +
                    ", iterations=" + iterations +
                    '}';
        }
    }
}
