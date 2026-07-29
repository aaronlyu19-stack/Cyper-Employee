package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import lombok.*;

import java.util.Set;

/**
 * @description bizflow计算代付可用渠道请求
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BizFlowCalculateMerchPayChannelBo {

    /**
     * 业务 code
     */
    private String bizCode;

    private String uid;

    /**
     * bizCode支持渠道列表
     */
    private Set<PayChannelEnum> bizCodeSupportPayChannelSet;

}
