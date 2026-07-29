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
public enum EquitGrayRatioEnum {

    UID("UID类型"),
    RATIO("灰度比例"),
    ;
    private String desc;
}
