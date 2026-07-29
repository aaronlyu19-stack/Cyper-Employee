package cn.caijiajia.channelcoreapi.constants.repay;

import lombok.Getter;

/**
 * 还款试算状态
 *
 * @author: wuqingwu
 * @create: 2025/02/14 15:27
 */
@Getter
public enum RepayTrialStatusEnum {

    SUCCESS("成功"),
    FAILED("失败");


    private String message;

    RepayTrialStatusEnum(String message) {
        this.message = message;
    }
}
