package edu.nxu.dorm.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 得分与等级计算（F13）：
 * 最终得分 = 基准分 100 − 扣分合计（最低 0 分）；
 * 等级 A ≥ 90，B 80—89.99，C 70—79.99，D < 70。所有结果保留两位小数。
 */
public final class ScoreCalculator {

    private ScoreCalculator() {
    }

    public static BigDecimal computeFinal(BigDecimal baseScore, BigDecimal deductTotal) {
        BigDecimal finalScore = baseScore.subtract(deductTotal).setScale(2, RoundingMode.HALF_UP);
        return finalScore.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO.setScale(2) : finalScore;
    }

    public static String gradeOf(BigDecimal finalScore) {
        if (finalScore.compareTo(new BigDecimal("90")) >= 0) {
            return "A";
        }
        if (finalScore.compareTo(new BigDecimal("80")) >= 0) {
            return "B";
        }
        if (finalScore.compareTo(new BigDecimal("70")) >= 0) {
            return "C";
        }
        return "D";
    }
}
