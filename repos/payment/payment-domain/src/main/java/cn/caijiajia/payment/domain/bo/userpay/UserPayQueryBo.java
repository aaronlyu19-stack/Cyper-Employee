package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * user pay交易结果查询请求
 *
 * @date 2021-09-17 17:29
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayQueryBo {

    /**
     * 交易流水号
     */
    private String bizSerial;

    /**
     * 支付渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 带有业务类型含义渠道标识
     */
    private ThirdPartyChannel realChannel;

    /**
     * 代收渠道信息
     */
    private ChannelInfoBo channelInfoBoFullParam;

    /**
     * 交易信息
     */
    private TransInfoBo transInfoBo;

}
