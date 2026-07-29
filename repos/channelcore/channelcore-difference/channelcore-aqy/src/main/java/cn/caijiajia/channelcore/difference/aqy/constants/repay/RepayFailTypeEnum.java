package cn.caijiajia.channelcore.difference.aqy.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:54
 */
@Getter
@AllArgsConstructor
public enum RepayFailTypeEnum {

    /**
     * 单日交易金额超限
     */
    CODE_1(1, "单日交易金额超限"),
    /**
     * 单笔交易金额超限
     */
    CODE_2(2, "单笔交易金额超限"),
    /**
     * 账户余额不足
     */
    CODE_3(3, "账户余额不足"),
    /**
     * 交易金额超限
     */
    CODE_4(4, "交易金额超限"),
    /**
     * 银行卡异常
     */
    CODE_5(5, "银行卡异常"),
    /**
     * 其他原因
     */
    CODE_6(6, "其他原因"),
    /**
     * 不传
     */
    CODE_7(7, "不传"),
    /**
     * 银行卡没有可以支持的支付通道，请稍后重试或换卡操作
     */
    CODE_8(8, "银行卡没有可以支持的支付通道，请稍后重试或换卡操作"),
    /**
     * 银行卡未鉴权或鉴权关系已失效，请重新绑卡
     */
    CODE_9(9, "银行卡未鉴权或鉴权关系已失效，请重新绑卡"),

    ;
    private final Integer code;
    private final String desc;
}
