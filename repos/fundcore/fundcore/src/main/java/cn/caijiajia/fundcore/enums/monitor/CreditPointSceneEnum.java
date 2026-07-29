package cn.caijiajia.fundcore.enums.monitor;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @desc ：授信异常场景
 * @auth ：majc
 * @date ：2023/4/11
 **/
@Getter
@AllArgsConstructor
public enum CreditPointSceneEnum {

    CREDIT_CHECK_WARN("1001", "授信检查异常"),
    CREDIT_FETCH_WARN("1002", "授信取数异常"),
    CREDIT_NOT_FETCH_WARN("1003", "授信取数缺失"),

    ;
    private String code;
    private String desc;
}
