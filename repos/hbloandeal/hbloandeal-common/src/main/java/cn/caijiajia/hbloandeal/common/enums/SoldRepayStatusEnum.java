package cn.caijiajia.hbloandeal.common.enums;

/**
 * 出让订单还款状态枚举
 * <p>
 * 负责 repayengine 还款状态 → 前端展示状态的映射
 *
 * @author hh~~
 * @date 2026-03-20
 */
public enum SoldRepayStatusEnum {

    /** 还款成功 */
    REPAY_SUCCESS("SUCCESS", "REPAY_SUCCESS", "还款成功"),

    /** 还款失败 */
    REPAY_FAILED("FAILURE", "REPAY_FAILED", "还款失败"),

    /** 还款处理中（默认兜底状态） */
    REPAY_PAYING(null, "REPAY_PAYING", "还款处理中");

    /**
     * repayengine 返回的状态值
     */
    private final String engineStatus;

    /**
     * 前端展示的状态值
     */
    private final String frontStatus;

    /**
     * 中文描述
     */
    private final String description;

    SoldRepayStatusEnum(String engineStatus, String frontStatus, String description) {
        this.engineStatus = engineStatus;
        this.frontStatus = frontStatus;
        this.description = description;
    }

    public String getEngineStatus() {
        return engineStatus;
    }

    public String getFrontStatus() {
        return frontStatus;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据 repayengine 状态值映射为前端状态
     *
     * @param engineStatus repayengine 返回的状态
     * @return 对应的前端状态字符串，未匹配时返回 REPAY_PAYING
     */
    public static String mapToFrontStatus(String engineStatus) {
        if (engineStatus == null) {
            return REPAY_PAYING.frontStatus;
        }
        for (SoldRepayStatusEnum status : values()) {
            if (engineStatus.equals(status.engineStatus)) {
                return status.frontStatus;
            }
        }
        return REPAY_PAYING.frontStatus;
    }
}
