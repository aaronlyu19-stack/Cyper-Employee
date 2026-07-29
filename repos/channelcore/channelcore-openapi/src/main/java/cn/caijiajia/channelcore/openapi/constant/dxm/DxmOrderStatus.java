package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 是否准入
 * 0：否
 * 1：是
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum DxmOrderStatus {

    NORMAL(1, "正常 "),
    PART_REPAY(2, "已部分还款"),
    CANCEL(3, "已冲正（撤销）"),
    PAY_OFF(4, "已结清"),

    ;

    private final Integer code;
    private final String msg;
}
