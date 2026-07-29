package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * 逾期阶段
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum OverDueStage {
    /**
     * 未过首个到期还款日
     */
    M0(Integer.MIN_VALUE, 0),
    /**
     * 逾期天数< =30天，分期逾期期数为1
     */
    M1(1, 30),
    /**
     * "30<逾期天数< =60天，分期逾期期数为2
     */
    M2(31, 60),
    /**
     * 60<逾期天数< =90天，分期逾期期数为3
     */
    M3(61, 90),
    /**
     * 90<逾期天数< =120天，分期逾期期数为4
     */
    M4(91, 120),
    /**
     * 120<逾期天数<=150天，分期逾期期数为5
     */
    M5(121, 150),
    /**
     * 150<逾期天数< =180天，分期逾期期数为6
     */
    M6(151, 180),
    /**
     * 180<逾期天数，分期逾期期数为7
     */
    M7(180, Integer.MAX_VALUE),
    ;

    private final int min;
    private final int max;

    /**
     * 计算逾期阶段
     *
     * @param overDueDays
     * @return
     */
    public static OverDueStage calOverDueStage(Integer overDueDays) {
        return Arrays.stream(OverDueStage.values())
                .filter(overDueStage -> overDueDays >= overDueStage.min && overDueDays <= overDueStage.max)
                .findFirst()
                .orElse(M0);
    }

    public static OverDueStage valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return OverDueStage.valueOf(indicator);
    }

    public static String safeName(OverDueStage overDueStage) {
        return overDueStage == null ? null : overDueStage.name();
    }

//    public static int compareTo(OverDueStage o1, OverDueStage o) {
//        return o.getMin() - o1.getMin() > 0 ? 1 : o.getMin() - o1.getMin() == 0 ? 0 : -1;
//    }

}
