package cn.caijiajia.fundcore.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/8/30
 * @desc 通用响应码
 **/
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum CommonRespCode {

    SUCCESS(0, "成功"),
    NOT_EXIST(1001, "不存在"),
    PARAM_ERROR(2001, "参数检查异常"),

    FLOW_ERROR(9001, "流程异常中断"),
    ;

    private int code;

    private String msg;

}
