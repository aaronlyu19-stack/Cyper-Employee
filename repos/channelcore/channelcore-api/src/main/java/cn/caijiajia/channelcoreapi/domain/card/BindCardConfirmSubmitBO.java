package cn.caijiajia.channelcoreapi.domain.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 绑卡验证返回
 *
 * @author 黄士民
 * @date 2025/2/11 14:19
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BindCardConfirmSubmitBO {

    private Integer hbCode;

    private String message;
    /**
     * 状态 参考 TransStatus
     * {@link cn.caijiajia.paymentengine.common.enums.TransStatus}
     */
    private String transStatus;
    /**
     * 卡id
     */
    private String cardId;
}
