package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 提现交易信息
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawChannelInfo {
    private String merchId;

    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 商户配置信息
     */
    private MerchantIdInfo merchantIdInfoFullParam;


    //======================以下苏商新增==============
    /**
     * 渠道账户号
     */
    private String channelAccountNo;

    /**
     * 渠道会员号
     */
    private String channelMemberNo;

}
