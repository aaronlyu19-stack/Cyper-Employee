package cn.caijiajia.hbloandeal.bo.vcode;

import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class VCodeShenCe {
    /**
     * 动码场景，发动码，验动码
     */
    private VCodeScene vCodeScene;

    private String uid;

    /**
     * 验证码发送场景
     * 包括新绑卡、切换卡、借款、还款、补签协议支付等场景
     */
    private String scene;

    /**
     * 验证码类型
     */
    private SignCardChannelCode signCardChannelCode;

    /**
     * 动码发送结果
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
     * 银行卡ID
     */
    private String cardId;

    /**
     * 银行卡No
     */
    private String cardNo;

    /**
     * 银行卡发卡银行
     */
    private String cardBank;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 动码
     */
    private String vcode;

    public enum VCodeScene {
        //发动码
        SEND,
        //验动码
        VERIFIED
    }


}
