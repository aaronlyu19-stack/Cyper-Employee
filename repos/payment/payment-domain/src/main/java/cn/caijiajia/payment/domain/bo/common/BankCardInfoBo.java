package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.bo.UserPaySignContractInfoBo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 银行卡信息
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BankCardInfoBo {

    private String cardNo;

    private CardTypeEnum cardType;

    /**
     * 银行名称，外部传入时使用此值
     */
    private String bankName;

    /**
     * 银行名称
     */
    private String bankNameFullParam;

    /**
     * 支付渠道银行编码
     */
    private String bankCodeFullParam;

    /**
     * 卡 bin 信息
     */
    private CardBinBo cardInfoFullParam;

    /**
     * 银行预留手机号
     * 联合贷场景中由上游传入
     */
    private String mobileFullParam;

    /**
     * card ID
     */
    private String cardIdFullParam;

    /**
     * 协议签约成功渠道列表
     */
    private List<ThirdPartyChannel> signContractSuccessChannelListFullParam;

    /**
     * 签约协议信息,联合贷代扣时上游会传入
     */
    private List<UserPaySignContractInfoBo> userPaySignContractInfoBos;

}
