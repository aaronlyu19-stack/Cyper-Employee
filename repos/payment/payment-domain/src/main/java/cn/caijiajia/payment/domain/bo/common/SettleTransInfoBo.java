package cn.caijiajia.payment.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 结算交易信息
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SettleTransInfoBo {

    /**
     * 结算交易 payment_trans.orderNo
     */
    private String paymentTransOrderNoFullParam;

    /**
     * trans_log transSerial，如果出现轮训则记录的是最近一次bizSerial
     */
    private String currentTransLogTransSerial;

}
