package cn.caijiajia.channelcore.openapi.constant.lxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 乐享借授信拒绝原因码
 *
 */
@Getter
@AllArgsConstructor
public enum LxjReasonCode {

    SYSTEM_ERROR("C1010", "内部处理失败"),
    DATA_LACK("C1011", "资料缺失"),
    RISK_REJECT("C1021", "风控审核拒绝"),
    FUND_REJECT("C1022", "资方审核拒绝"),
    OTHER("C2001", "其他"),

    ;


    private final String code;
    private final String msg;
}
