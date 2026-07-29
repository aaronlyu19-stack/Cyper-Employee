package cn.caijiajia.channelcoreapi.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人工扣款结果状态
 *
 * @author liuchenglong
 * @date 2025-05-07 13:32
 */
@Getter
@AllArgsConstructor
public enum DeductTagEnum {
    /**
     * 结清部分
     */
    A("结清查询"),
    /**
     * 逾期部分
     */
    O("逾期查询");

    /**
     * 描述
     */
    private final String desc;
}
