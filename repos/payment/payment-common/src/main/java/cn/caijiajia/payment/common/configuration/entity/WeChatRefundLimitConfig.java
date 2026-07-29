package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * Name: WeChatRefundLimitConfig<br>
 * Date: 2018/3/22<br>
 * Time: 下午3:03<br>
 *
 * @author yaocheng
 */
@NoArgsConstructor
@Data
public class WeChatRefundLimitConfig {
    /**
     * 一天最多的退款数
     */
    private Integer oneDayMaxRefundNumber = 10;
    /**
     * 发送告警邮件的间隔分钟数
     */
    private Integer emailGapInMinutes = 30;
    /**
     * 退款开放起始时间「格式 H:mm」
     */
    private String refundOpenTimeStart;
    /**
     * 退款开放截止时间「格式 H:mm」
     */
    private String refundOpenTimeEnd;
    /**
     * 告警的 email
     */
    private List<String> weChatRefundLimitAlertEmails = Collections.emptyList();

}
