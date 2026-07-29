package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 解绑卡对象
 *
 * @author: wuqingwu
 * @create: 2024/12/18 14:09
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnBindCardBo {

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * 用户标识
     */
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
     * 所属渠道
     */
    private Function cardChannel;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 是否校验默认卡,默认false
     */
    private Boolean checkDefaultCard;

    /**
     * 扩展域,不可随意传值,需下游确认
     */
    private Map<String,Object> reqExtInfo;


    /*********************以下为非请求参数，流程需要*****************************/


    /**
     *交易流水号
     */
    private String transSerial;

    /**
     * 场景码
     */
    private SceneCodeEnum sceneCode;

    /**
     * 资金方
     */
    private BankEnum assetBank;

    /**
     * 签约渠道
     */
    private TransChannelEnum transChannel;

    /**
     * 状态
     */
    private TransStatus transStatus;


    /**
     * 银行卡类型
     */
    private CardTypeEnum cardType;


    /**
     * 未结清订单
     */
    private List<UnSettleOrderBo> unSettleOrders;




}
