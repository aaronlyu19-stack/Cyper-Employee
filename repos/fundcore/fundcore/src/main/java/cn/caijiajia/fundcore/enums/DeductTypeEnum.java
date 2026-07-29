package cn.caijiajia.fundcore.enums;

public enum DeductTypeEnum {
    //自动扣款（批扣）,主动还款（客户自己还）,人工全量/部分扣款（催收扣款）
    AUTO_DEDUCT("批扣"),
    MANUAL_REPAY("主动还款"),
    MANUAL_DEDUCT_ALL("催收全额补扣"),
    MANUAL_PARTIAL_DEDUCT("催收部分扣款"),
    OFFLINE_REPAY("缴款补入账"),
    REFUND("退货"),
    PACK_REPAY("打包还款"),
    LOOP_SPLIT_DEDUCT("逾期多卡拆分扣款"),
    INSURE_PAY("保费支付"),
    VIP_PAY("会费支付");

    private String description;

    DeductTypeEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
