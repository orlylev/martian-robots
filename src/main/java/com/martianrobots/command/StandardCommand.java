package com.martianrobots.command;

import com.martianrobots.domain.Grid;
import com.martianrobots.domain.RobotState;

/**
 * Built-in standard movement and rotation commands (L, R, F).
 */
public enum StandardCommand implements Command {

    LEFT {
        @Override
        public RobotState apply(RobotState current, Grid grid) {
            return current.isLost() ? current : current.withOrientation(current.orientation().turnLeft());
        }
    },

    RIGHT {
        @Override
        public RobotState apply(RobotState current, Grid grid) {
            return current.isLost() ? current : current.withOrientation(current.orientation().turnRight());
        }
    },

    FORWARD {
        @Override
        public RobotState apply(RobotState current, Grid grid) {
            if (current.isLost()) {
                return current;
            }
            Grid.MoveResult result = grid.attemptMove(current.coordinate(), current.orientation());
            return switch (result.type()) {
                case MOVED -> current.withCoordinate(result.coordinate());
                case IGNORED_DUE_TO_SCENT -> current;
                case LOST -> current.asLost();
            };
        }
    }
}
