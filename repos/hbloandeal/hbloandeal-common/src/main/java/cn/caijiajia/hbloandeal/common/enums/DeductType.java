package cn.caijiajia.hbloandeal.common.enums;

import java.util.Objects;

public enum DeductType {
    AUTO_DEDUCT("自动还款"),
    MANUAL_REPAY("主动还款"),
    INSURE_PAY("保费支付"),
    MANUAL_DEDUCT_ALL("催收全额补扣"),
    MANUAL_PARTIAL_DEDUCT("催收部分扣款"),
    OFFLINE_REPAY("缴款补入账"),
    REFUND("退货"),
    PACK_REPAY("打包还款"),
    LOOP_SPLIT_DEDUCT("逾期多卡拆分扣款"),
    VIP_PAY("会费支付")
    ;

    private String description;

    DeductType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

    public static DeductType fromName(String name){
        for(DeductType deductType : DeductType.values()){
            if(Objects.equals(deductType.toString(), name)){
                return deductType;
            }
        }
        return null;
    }
}
