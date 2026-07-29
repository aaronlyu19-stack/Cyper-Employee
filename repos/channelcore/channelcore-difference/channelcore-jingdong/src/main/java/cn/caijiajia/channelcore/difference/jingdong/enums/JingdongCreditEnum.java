package cn.caijiajia.channelcore.difference.jingdong.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JingdongCreditEnum {

    /**授信额度变更类型 */
    AMOUNT_ONLY("只回传额度信息"),
    RATE_ONLY("只回传利率信息,包含利率和支持期数)"),
    AMOUNT_AND_RATE("回传额度和利率信息,包含额度，利率，期数"),

    /**额度状态字典 */
    NORMAL("正常"),
    FROZEN("冻结"),
    INVALID(" 失效(过期)"),
    CANCEL_ACCOUNT("销户");


    private String desc;


}
