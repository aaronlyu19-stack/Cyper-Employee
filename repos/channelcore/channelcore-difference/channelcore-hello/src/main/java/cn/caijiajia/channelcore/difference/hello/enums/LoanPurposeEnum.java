package cn.caijiajia.channelcore.difference.hello.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname LoanPurposeEnum
 * @Description 借款用途
 * @Date 2020/9/23 11:46
 * @Created by lizhongbao
 */
@Getter
@AllArgsConstructor
public enum LoanPurposeEnum {
    PURPOSE1(1, "手机游戏"),
    PURPOSE2(2, "旅游"),
    PURPOSE3(3, "装修"),
    PURPOSE4(4, "教育"),
    PURPOSE5(5, "婚庆"),
    PURPOSE6(6, "租房"),
    PURPOSE7(7, "家具家居"),
    PURPOSE8(8, "健康医疗"),
    PURPOSE9(9, "其他消费"),
    PURPOSE10(10, "家用电器");
    private int code;
    private String desc;
}
