package cn.caijiajia.channelcore.difference.tckj.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * <pre>
 * 绑卡状态
 * bindStatus=0 绑卡成功；
 * bindStatus=1 绑卡失败；
 * bindStatus=2 需要发送验证码
 * bindStatus=3 绑卡处理中
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum CardBindStatus {
    /**
     * 绑卡成功
     */
    BIND_SUCCESS(0),
    /**
     * 绑卡失败
     */
    BIND_FAILED(1),
    /**
     * 需要发送验证码
     */
    SEND_CODE(2),
    /**
     * 绑卡处理中
     */
    BIND_PROCESSING(3),
    ;
    private final Integer code;

}
