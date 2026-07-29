package cn.caijiajia.channelcoreapi.constants.equity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权益支付信息状态
 * @author xiayu
 * @date 2022/11/4 16:09
 */
@Getter
@AllArgsConstructor
public enum EquityPayStatusEnum {

    SUCCESS("支付成功"),
    FAILED("支付失败"),
    UNKNOWN("处理中"),
    ;
    private String desc;
}
