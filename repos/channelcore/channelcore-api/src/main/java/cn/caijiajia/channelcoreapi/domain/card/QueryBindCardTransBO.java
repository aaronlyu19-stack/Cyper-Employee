package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.TransStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 查询绑卡交易记录
 *
 * @author wuqingwu
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class QueryBindCardTransBO {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 卡号
     */
    private String bankCardNo;
    /**
     * 资产银行
     */
    private String assetBank;
    /**
     * 资产id
     */
    private String assetId;
    /**
     * 绑卡交易状态
     */
    private TransStatus transStatus;


}
