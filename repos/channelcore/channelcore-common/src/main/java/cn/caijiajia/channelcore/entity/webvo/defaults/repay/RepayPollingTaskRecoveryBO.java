package cn.caijiajia.channelcore.entity.webvo.defaults.Repay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 还款轮询任务补偿参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2026/01/28
 */
@Getter
@Setter
@ToString
public class RepayPollingTaskRecoveryBO {

    /**
     * 渠道编码
     */
    private String channel;

    /**
     * 还款内部流水号
     */
    private String innerSerial;
}