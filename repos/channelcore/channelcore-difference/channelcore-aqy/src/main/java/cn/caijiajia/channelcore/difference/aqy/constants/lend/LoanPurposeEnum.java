package cn.caijiajia.channelcore.difference.aqy.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LoanPurposeEnum {
    PURPOSE1(1, "装修"),
    PURPOSE2(2, "婚庆"),
    PURPOSE3(3, "旅游"),
    PURPOSE4(4, "教育"),
    PURPOSE5(5, "租房"),
    PURPOSE6(6, "汽车周边"),
    PURPOSE7(7, "电子数码产品"),
    PURPOSE8(8, "医疗");
    private int code;
    private String desc;
}
