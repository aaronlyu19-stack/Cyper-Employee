package cn.caijiajia.repayengine.service.constants.rebatebill;

import lombok.Getter;

@Getter
public enum RebateBillStepEnum {
    APPLY("优惠返现申请"),
    PAY("优惠返现打款"),
    ;

    private String desc;

    RebateBillStepEnum(String desc) {
        this.desc = desc;
    }
}
