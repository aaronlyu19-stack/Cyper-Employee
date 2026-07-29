package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * cmbc合并支付
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CmbcMergePayInput {

    private String merchSerial;

    /**
     * 收款账号
     */
    private String accountNo;

    /**
     * 业务场景
     */
    private String bizCode;

    /**
     * 合并出款配置中商户号
     */
    private String configMerchId;

    /**
     * 金额
     */
    private Long amount;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 合并交易明细
     */
    private List<String> paymentTransOrderNoDetailList;

}
