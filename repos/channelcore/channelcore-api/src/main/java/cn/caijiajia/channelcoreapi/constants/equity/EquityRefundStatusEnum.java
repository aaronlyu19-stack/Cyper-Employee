package cn.caijiajia.channelcoreapi.constants.equity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 渠道权益退款状态枚举
 * @author xiayu
 * @date 2022/11/4 16:09
 */
@Getter
@AllArgsConstructor
public enum EquityRefundStatusEnum {

    SUCCESS("退款成功"),
    FAILED("退款失败"),
    UNKNOWN("处理中"),
    ;
    private String desc;
}
