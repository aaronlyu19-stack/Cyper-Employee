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
public enum DxmPlanStatus {

    NORMAL(1, "正常 "),
    OVERDUE(2, "逾期"),
    CANCEL(3, "已冲正（撤销）"),
    PAY_OFF(4, "已结清"),

    ;

    private final Integer code;
    private final String msg;
}
