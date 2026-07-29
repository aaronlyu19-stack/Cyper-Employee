package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by huangshimin on 2021-07-13.
 */
@Getter
@AllArgsConstructor
public enum  SignStatusEnum {

    UN_SIGN("未签约"),
    SIGN_SUCCESS("签约成功"),
    SIGN_EXPIRE("签约过期"),
    SIGN_FAIL("签约失败"),

    ;

    private String desc;
}
