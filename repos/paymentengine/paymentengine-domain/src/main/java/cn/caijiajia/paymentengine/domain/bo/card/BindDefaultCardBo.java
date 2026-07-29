package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import lombok.*;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/04/06 13:43
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindDefaultCardBo {

    private String uid;

    /**
     * 银行卡ID
     */
    private String cardId;

    /**
     * 交易类型
     */
    private TransTypeEnum transType;

    /**
     * 资金方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 所属渠道,默认BALANCE_TRANSFER
     */
    private Function cardChannel;

    /**
     * 业务类型，默认BALANCE_TRANSFER
     */
    private BusinessTypeEnum busiType;

    /**
     * 请求来源
     */
    private String requestSource;


    /**
     * 签约渠道
     */
    private TransChannelEnum transChannel;

    private String cardNo;
}
