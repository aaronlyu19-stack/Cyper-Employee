package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizCodeConfigInfoBo {

    private Long id;

    private String bizCode;

    /**
     * 支付渠道
     */
    private PayChannelEnum payChannel;

    /**
     * 商户号
     */
    private String merchantId;

    /**
     * 分账商户信息
     */
    private BizCodeConfig.ShareMerchInfos shareMerchInfos;

    /**
     * BizCodeConfig to BizCodeConfigInfoBo
     * @param bizCodeConfig
     * @return
     */
    public static BizCodeConfigInfoBo mapBizCodeConfig2This(BizCodeConfig bizCodeConfig) {
        BizCodeConfigInfoBo bizCodeConfigInfoBo = new BizCodeConfigInfoBo();

        bizCodeConfigInfoBo.setId(bizCodeConfig.getId());
        bizCodeConfigInfoBo.setBizCode(bizCodeConfig.getBizCode());
        bizCodeConfigInfoBo.setMerchantId(bizCodeConfig.getMerchantId());
        bizCodeConfigInfoBo.setPayChannel(bizCodeConfig.getPayChannel());
        bizCodeConfigInfoBo.setShareMerchInfos(bizCodeConfig.getShareMerchInfos());

        return bizCodeConfigInfoBo;
    }
}
