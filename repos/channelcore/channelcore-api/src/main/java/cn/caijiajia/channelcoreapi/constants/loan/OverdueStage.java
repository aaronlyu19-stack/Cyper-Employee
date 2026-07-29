package cn.caijiajia.channelcoreapi.constants.loan;

/**
 * <pre>
 * 逾期阶段
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/5
 */
public enum OverdueStage {

    /**
     * 未逾期
     */
    M0,
    /**
     * 逾期
     */
    M1,
    M2,
    M3,
    M4,
    M5,
    M6,
    M7,
    ;

    /**
     * 判断是否逾期
     *
     * @param overdueStatus 逾期状态
     * @return boolean
     */
    public static boolean isOverdue(String overdueStatus) {
        return M1.name().equals(overdueStatus)
                || M2.name().equals(overdueStatus)
                || M3.name().equals(overdueStatus)
                || M4.name().equals(overdueStatus)
                || M5.name().equals(overdueStatus)
                || M6.name().equals(overdueStatus)
                || M7.name().equals(overdueStatus);
    }
}
