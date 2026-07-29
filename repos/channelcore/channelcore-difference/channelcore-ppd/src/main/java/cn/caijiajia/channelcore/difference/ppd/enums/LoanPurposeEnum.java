package cn.caijiajia.channelcore.difference.ppd.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LoanPurposeEnum {
    PURPOSE1(1, "日常消费"),
    PURPOSE2(2, "旅游"),
    PURPOSE3(3, "装修"),
    PURPOSE4(4, "医疗");
    private int code;
    private String desc;
}
