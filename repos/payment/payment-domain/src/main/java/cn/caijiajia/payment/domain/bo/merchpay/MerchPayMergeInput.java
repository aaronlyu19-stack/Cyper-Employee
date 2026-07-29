package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 代付合并出款
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchPayMergeInput {

    /**
     * 交易渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 交易流水号
     */
    private String merchSerial;

    /**
     * 合并出款商户号
     */
    private String merchId;

    /**
     * 商户信息
     */
    private MerchantIdInfo merchantIdInfo;

    /**
     * 业务场景
     */
    private String bizCode;

    /**
     * 金额
     */
    private Long amount;

    /**
     * 备注信息
     */
    private String remark;

    private String uid;

    /**
     * 合并出款账号
     */
    private String cardNo;

    /**
     * 合并交易明细
     */
    private List<String> paymentTransOrderNoDetailList;

    /**
     * 出款申请信息
     */
    private MerchPayApplyInput merchPayApplyInput;

}
