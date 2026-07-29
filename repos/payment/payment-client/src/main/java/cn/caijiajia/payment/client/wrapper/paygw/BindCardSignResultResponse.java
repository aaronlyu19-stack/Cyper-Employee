package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Data;

/**
 * 绑卡签约结果响应
 * @version 1.0.0
 * @date 2021/11/4
 */
@Data
public class BindCardSignResultResponse implements IBaseResult {
    /**
     * code
     */
    private String code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 卡片验证结果
     */
    private String status;

    /**
     * 协议号
     */
    private String contractNo;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 银行卡号
     */
    private String cardNo;

    /**
     * 发卡行code
     */
    private String bankCode;

    /**
     * 卡类型
     */
    private String cardType;

    /**
     * 信用卡有效期，格式为年月YYMM
     */
    private String validDate;

    /**
     * 信用卡安全认证码，格式为三位数字
     */
    private String cvv2;
}
