package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库类型
 * 1.手机号码MD5加密;
 * 2.身份证号MD5加密;
 * 3. MD5(手机号+身份证)加密;
 * 4.MD5(手机号+身份证+真实姓名)加密;
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdAccessType {
    /**
     * 手机号码MD5加密
     */
    MOBILE_MD5("1", "手机号码MD5加密"),
    /**
     * 身份证号MD5加密
     */
    IDENTITY_MD5("2", "身份证号MD5加密"),
    /**
     * MD5(手机号+身份证)加密
     */
    MOBILE_IDENTITY_MD5("3", "MD5(手机号+身份证)加密"),
    /**
     * MD5(手机号+身份证+真实姓名)加密
     */
    MOBILE_IDENTITY_NAME_MD5("4", "MD5(手机号+身份证+真实姓名)加密"),

    ;
    private final String code;
    private final String msg;
}
