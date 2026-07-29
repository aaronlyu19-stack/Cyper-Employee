package cn.caijiajia.payment.domain.bo.common.recon;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 差异明细
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReconDiffDetailBo {

    private String merchSerial;

    private TransResultStatus channelStatus;

    private Long channelAmount;

    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 差异原因
     */
    private String diffReason;
}
