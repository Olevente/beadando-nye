
package hu.egyetem.rushhour.model;

/**
 * Ellenőrzi a generált játéktáblák érvényességét.
 */
public final class BoardValidator {

    private BoardValidator() {
        throw new UnsupportedOperationException("Segédosztály.");
    }

    /**
     * Ellenőrzi, hogy mindkét céljármű elérheti-e a kijáratát.
     *
     * @param board az ellenőrizendő játéktábla
     * @return igaz, ha mindkét kijárati út szabad
     */
    public static boolean isPlayable(final Board board) {
        if (board == null) {
            return false;
        }

        Vehicle humanTarget = findTarget(
                board, PlayerType.HUMAN);
        Vehicle computerTarget = findTarget(
                board, PlayerType.COMPUTER);

        if (humanTarget == null || computerTarget == null) {
            return false;
        }

        if (!humanTarget.isHorizontal()
                || !computerTarget.isHorizontal()) {
            return false;
        }

        return isExitClear(board, humanTarget, true)
                && isExitClear(board, computerTarget, false);
    }

    private static Vehicle findTarget(
            final Board board, final PlayerType playerType) {
        if (board.getTargetVehicleId(playerType).isEmpty()) {
            return null;
        }

        char targetId = board.getTargetVehicleId(playerType)
                .orElseThrow();

        return board.getVehicle(targetId).orElse(null);
    }

    private static boolean isExitClear(
            final Board board,
            final Vehicle target,
            final boolean exitRight) {

        for (Vehicle vehicle : board.getVehicles()) {
            if (vehicle.getId() == target.getId()) {
                continue;
            }

            for (int i = 0; i < vehicle.getLength(); i++) {
                int occupiedRow = vehicle.getRow();
                int occupiedColumn = vehicle.getColumn();

                if (vehicle.isHorizontal()) {
                    occupiedColumn += i;
                } else {
                    occupiedRow += i;
                }

                if (occupiedRow != target.getRow()) {
                    continue;
                }

                if (exitRight
                        && occupiedColumn >= target.getColumn()
                        + target.getLength()) {
                    return false;
                }

                if (!exitRight
                        && occupiedColumn < target.getColumn()) {
                    return false;
                }
            }
        }

        return true;
    }
}
