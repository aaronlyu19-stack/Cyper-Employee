package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.SmsSender;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 绑卡申请返回resp
 *
 * @author 黄士民
 * @date 2025/1/22 19:28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardSubmitBO {

    /**
     * 还呗响应码
     */
    private Integer hbCode;
    /**
     * 返回描述
     */
    private String message;
    /**
     * 签约受理流水号
     */
    private String transSerial;
    /**
     * 状态 参考 TransStatus
     *
     * @see cn.caijiajia.paymentengine.common.enums.TransStatus
     */
    private String transStatus;
    /**
     * 动码发送方
     */
    private SmsSender smsSender;
}
