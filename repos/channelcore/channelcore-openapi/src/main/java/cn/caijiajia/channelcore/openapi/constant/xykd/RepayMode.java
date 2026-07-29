package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/15 15:35
 */
@Getter
@AllArgsConstructor
public enum RepayMode {
    N("正常还款"),
    A("提前还当期"),
    S("提前结清"),
    E("逾期还款"),
    P("部分还款"),
    O("线下还款"),
    ;
    private String msg;
}
