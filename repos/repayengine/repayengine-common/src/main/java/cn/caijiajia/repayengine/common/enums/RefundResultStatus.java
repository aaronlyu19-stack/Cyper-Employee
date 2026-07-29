package cn.caijiajia.repayengine.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 退款结果状态（外部API响应 + MQ消息）
 */
@Getter
@AllArgsConstructor
public enum RefundResultStatus {

    PROCESSING("处理中"),
    SUCCESS("退款成功"),
    FAILURE("退款失败");

    private final String caption;
}