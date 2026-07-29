package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.JointMerchPayPartyCodeEnum;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 联合贷参与方商户信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "联合贷参与方商户信息")
public class JointMerchPayConfigInfo {
    /**
     * 付款方，组合代付场景必填
     */
    private JointMerchPayPartyCodeEnum merchPayPartyCodeEnum;

    /**
     * 付款商户号
     */
    private String merchantId;
}