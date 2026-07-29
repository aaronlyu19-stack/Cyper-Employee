package cn.caijiajia.channelcoreapi.domain.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * PE返回绑卡记录
 *
 * @author wuqingwu
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardTransBO {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 绑卡id
     */
    private String cardId;
    /**
     * 资方银行
     */
    private String assetBank;
    /**
     * 资方id
     */
    private String assetId;
    /**
     * 银行编号
     */
    private String bankCode;
    /**
     * 协议号
     */
    private String contractNo;
    /**
     * 支付通道
     */
    private String payChannel;
    /**
     * 签约渠道
     */
    private String transChannel;

}
