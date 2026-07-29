package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * DecisionResultEnum
 *
 * @author huangchengkang
 * @date 2020/9/29 1:26 下午
 */
public enum DecisionResultEnum {
    ACCEPT("通过"),
    REJECT("拒绝");

    @Getter
    private String msg;

    DecisionResultEnum(String msg){

    }
}
