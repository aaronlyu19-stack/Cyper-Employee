package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import lombok.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @description 代付渠道
 * @date 2021-11-10
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalculateMerchPayChannelResultBo {

    /**
     * 可用渠道列表
     */
    private Set<PayChannelEnum> availableMerchPayChannelSet;

    /**
     * 可用渠道对应的策略码信息
     */
    private Map<PayChannelEnum, BizCodeConfig> payChannelEnumBizCodeConfigMap;

}
