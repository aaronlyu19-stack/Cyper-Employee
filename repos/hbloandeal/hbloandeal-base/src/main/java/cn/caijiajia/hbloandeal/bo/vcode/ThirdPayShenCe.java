package cn.caijiajia.hbloandeal.bo.vcode;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
public class ThirdPayShenCe {


    private String uid;

    /**
     * 验证码发送场景
     * 包括新绑卡、切换卡、借款、还款、补签协议支付等场景
     */
    private String scene;

    /**
     * ALIPAY
     */
    private String signCardChannelCode;

    /**
     * 结果;INIT SUCCESS
     */
    private String signCardResultCode;

    /**
     * 是否接口抛异常
     */
    private Boolean isException;

    /**
     * 接口抛异常话术
     */
    private String exceptionMsg;

    /**
     * 非接口异常原始话术Code
     */
    private String cardengineExceptionCode;

    /**
     * 非接口异常原始话术来源Cardengine
     */
    private String cardengineExceptionMsg;

    /**
     * 前端映射话术
     */
    private String mappingExceptionMsg;


    /**
     * 对客话术
     */
    private String customerExceptionMsg;

    /**
     * 动码场景，发动码，验动码
     */
    private VCodeScene vCodeScene;

    public enum VCodeScene {
        //发动码
        SEND,
        //验动码
        VERIFIED
    }


    /**
     * 资方
     */
    private String assetBank;

    /**
     * 创建时间
     */
    private Date CreatedAt;


}
