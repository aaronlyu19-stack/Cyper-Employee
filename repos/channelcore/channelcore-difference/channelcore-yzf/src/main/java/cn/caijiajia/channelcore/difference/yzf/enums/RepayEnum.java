package cn.caijiajia.channelcore.difference.yzf.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RepayEnum {

    INIT("待处理"),

    PROCESSING ("处理中"),

    COMPLETE("已完成"),


    FAIL("还款失败"),

    APPLYFAIL("APPLYFAIL"),

    SUCCESS("还款成功"),

    REPAYING("还款中");

    private String desc;
}
