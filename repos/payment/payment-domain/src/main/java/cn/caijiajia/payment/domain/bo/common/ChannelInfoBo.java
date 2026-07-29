package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 渠道信息
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ChannelInfoBo {

    /**
     * 交易渠道
     */
    private PayChannelEnum payChannelEnumFullParam;

    /**
     * 渠道code，比如 ALLINPAY
     */
    private ThirdPartyChannel thirdPartyChannelFullParam;

    /**
     * 带有业务场景的渠道code，比如 ALLINPAY 渠道下细分为通联代扣(ALLINPAY)，通联协议支付(ALLINCONTRACTPAY)
     */
    private ThirdPartyChannel realChannelFullParam;

    /**
     * 渠道代收费率
     */
    private BigDecimal hbCost;

    /**
     * 商户号，流程过程中组装的参数
     */
    private String merchIdFullParam;

    /**
     * 商户配置信息
     */
    private MerchantIdInfo merchantIdInfoFullParam;

    /**
     * bizCode 下 分账商户配置信息
     */
    private List<MulShareInfo> mulShareInfosConfigFullParam;

    /**
     * 联合付款付款方商户号配置信息
     */
    private List<JointMerchPayConfigInfo> jointMerchPayConfigInfoListFullParam;

    /**
     * 代付渠道对应的bizCode 配置信息
     */
    private BizCodeConfigInfoBo bizCodeConfigInfoBoFullParam;

    /**
     * 需要开户：true：需要，false：不需要
     */
    private boolean needOpenAccountFullParam = false;

}
