package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.DefaultCardType;
import cn.caijiajia.channelcoreapi.constants.card.SetDefaultCardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 设置默认卡对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindDefaultDebitCardBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 还呗uid
     */
    private String uid;

    /**
     * 流水号
     */
    private String changeDefaultCardSerial;

    /**
     * 授信流水号
     * cuid/channelCreditSerial有一个不能为空
     */
    private String channelCreditSerial;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 默认卡类型
     */
    private DefaultCardType defaultCardType;

    /**
     * 设置默认卡状态
     * S：成功
     * F：失败
     */
    private SetDefaultCardStatus changeDefaultCardStatus;

    /**
     * 响应code
     */
    private Integer code;

    /**
     * 响应描述
     */
    private String msg;
}
