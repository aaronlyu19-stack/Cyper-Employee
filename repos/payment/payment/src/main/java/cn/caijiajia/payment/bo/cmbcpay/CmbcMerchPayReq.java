package cn.caijiajia.payment.bo.cmbcpay;

import cn.caijiajia.payment.bo.bizflow.MerchPayBo;
import cn.caijiajia.payment.common.configuration.entity.PaymentCMBCPayInfoVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author GengZhuozhuo
 * @date 2020-12-28
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CmbcMerchPayReq {

    private MerchPayBo merchPayBo;

    /**
     * 配置信息
     */
    private PaymentCMBCPayInfoVo cmbcPayInfoConfig;

}
