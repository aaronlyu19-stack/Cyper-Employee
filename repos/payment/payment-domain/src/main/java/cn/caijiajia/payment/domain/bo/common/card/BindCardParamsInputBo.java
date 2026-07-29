package cn.caijiajia.payment.domain.bo.common.card;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 绑卡交易参数入参
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BindCardParamsInputBo {
    /**
     * 商户号
     */
    private String merchId;

    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 绑卡类型
     */
    private SignCardTypeEnum bindType;

    /**
     * 绑卡渠道
     */
    private PayChannelEnum payChannel;

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 用户真实姓名
     */
    private String userName;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 身份证号
     */
    private String certificateNo;

    /**
     * 银行预留手机号
     */
    private String bankMobile;

    /**
     * 发卡行code
     */
    private String bankCode;

    /**
     * 卡类型
     */
    private String cardType;

    /**
     * 前台返回地址
     */
    private String pageUrl;

    /**
     * 扩展域
     */
    private Map<String, Object> extInfo;
}
