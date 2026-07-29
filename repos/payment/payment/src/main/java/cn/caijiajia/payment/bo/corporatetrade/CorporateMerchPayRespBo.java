package cn.caijiajia.payment.bo.corporatetrade;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author limingliang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateMerchPayRespBo {

    /**
     * 支付状态
     */
    private PayStatus payStatus;

    /**
     * 金额
     */
    private String payDesc;
}
