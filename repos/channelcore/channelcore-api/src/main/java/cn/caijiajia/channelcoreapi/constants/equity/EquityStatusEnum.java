package cn.caijiajia.channelcoreapi.constants.equity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 渠道权益状态枚举
 * @author xiayu
 * @date 2022/11/4 16:09
 */
@Getter
@AllArgsConstructor
public enum EquityStatusEnum {
    INIT("开通中"),
    OPEN("已开通"),
    REFUNDING("退款中"),
    REFUND("已退款"),
    CLOSED("已关闭"),
    EXPIRED("已过期"),
    CANCEL("已取消")
    ;
    private String desc;
}
