package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 绑卡交易状态
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum TransStatus {
    /**
     * 受理成功
     */
    INIT("受理成功"),
    ABORT("绑卡提交失败"),
    PROCESSING("处理中"),
    SUCCESS("绑卡成功"),
    FAILURE("绑卡失败");

    private final String caption;

}
