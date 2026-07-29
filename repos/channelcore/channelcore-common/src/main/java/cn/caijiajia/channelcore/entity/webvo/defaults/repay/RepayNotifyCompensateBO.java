package cn.caijiajia.channelcore.entity.webvo.defaults.Repay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 还款通知补偿任务参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2026/01/29
 */
@Getter
@Setter
@ToString
public class RepayNotifyCompensateBO {

    /**
     * 渠道编码
     */
    private String channel;

    /**
     * 还款流水号
     */
    private String repaySerial;
}
