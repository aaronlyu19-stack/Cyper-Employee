package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetUserPayToolInfoInput {

    /**
     * uid 不能为空
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 银行卡类型, example = "CardTypeEnum.CREDIT-信用卡，CardTypeEnum.DEBIT-储蓄卡"
     */
    private CardTypeEnum cardTypeEnum;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 支付金额
     */
    private int amount;

    /**
     * 业务场景 code 码
     */
    private String bizCode;

    /**
     * 外部指定支付渠道，扣款渠道列表从列表中选择
     */
    private List<ThirdPartyChannel> supportPayChannelList;

    /**
     * 资金方id
     */
    private String bankId;

    /**
     * 资金包id
     */
    private String assetId;

    /**
     * 订单所属渠道，类似京东经融
     */
    private String orderChannel;

    /**
     * 客户账订单号
     */
    private String stageOrderNo;

}
