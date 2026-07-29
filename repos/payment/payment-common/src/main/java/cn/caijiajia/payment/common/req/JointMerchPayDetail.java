package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.JointMerchPayPartyCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多方联合代付，各方代付金额明细
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JointMerchPayDetail {

    /**
     * 付款方，组合代付场景必填
     */
    private JointMerchPayPartyCodeEnum merchPayPartyCodeEnum;

    /**
     * 付款商户号
     */
    private String merchantId;

    /**
     * 付款金额，组合代付场景必填
     */
    private Integer amount;
}
