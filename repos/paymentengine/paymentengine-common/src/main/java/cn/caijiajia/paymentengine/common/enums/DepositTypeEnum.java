package cn.caijiajia.paymentengine.common.enums;

public enum DepositTypeEnum {
    /**
     * 根据交易实时打款
     */
    BY_TRADE,
    /**
     * 根据结算归集打款
     */
    BY_SETTLEMENT_COLLECT,
    /**
     * 根据提交数据打款
     */
    BY_SETTLEMENT_SUBMIT;

    public static boolean isByTrade(String value) {
        return BY_TRADE.equals(DepositTypeEnum.valueOf(value));
    }

    public static boolean isByTrade(DepositTypeEnum value) {
        return BY_TRADE.equals(value);
    }

    public static boolean isBySettlementSubmit(String value) {
        return BY_SETTLEMENT_SUBMIT.equals(DepositTypeEnum.valueOf(value));
    }

    public static boolean isBySettlementSubmit(DepositTypeEnum value) {
        return BY_SETTLEMENT_SUBMIT.equals(value);
    }
}
