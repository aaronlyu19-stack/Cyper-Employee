package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

@Setter
@Getter
public class SignContractInput {

    /**
     * 签约渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 支付交易流水号
     * 场景：SDK支付并签约时对应的支付流水号
     */
    private String bizSerial;

    /**
     * 从那个场景引导过来的协议签约
     * 场景：支付宝SDK独立签约（USER_PAY）和SDK支付并签约（SIGN_CONTRACT）
     */
    private TransType fromScene;

    /**
     * 业务code
     */
    private String bizCode;

    /**
     * 商户号
     * 场景：支付宝支付并签约场景中签约商户号和支付商户号一样
     */
    private String thirdPartyMerchId;

    /**
     * 申请时间
     */
    private Date applyDate;

    /**
     * 使用场景
     *  1.支付宝分配给开发者的应用ID
     */
    private String thirdPartyAppId;

    /**
     * 回调地址
     */
    private String thirdPartyNotifyUrl;

    /**
     * 支付成功后回调地址
     */
    private String thirdPartyReturnUrl;

    /**
     * 协议签约号，根据场景选填
     * 场景：协议号由hb生成，必填
     */
    private String contractNo;

    /**
     * 用户在商户网站的登录账号，用于在签约页面展示。如果为空，则不展示
     */
    private String externalLogonId;

    /**
     * 上游传过来的交易渠道
     */
    private String transactionChannelSource;

    /**
     * 个人签约产品码，商户和支付宝签约时确定
     * 使用场景：支付宝协议签约，重要参数，查询协议签约结果时会使用
     */
    private String personalProductCode;

    /**
     * 协议签约场景，商户可参考列表 代扣场景码介绍(https://opendocs.alipay.com/pre-open/00a910) 选择符合自身的行业场景
     * 使用场景：支付宝协议签约，重要参数，查询协议签约结果时会使用
     */
    private String signScene;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 证件类型
     */
    private CertificateType certificateTypeEnum;

    /**
     * personas系统中用户姓名
     */
    private String userNamePersonas;

    public static SignContractInput buildPreUserPayBo2This(PreUserPayBo preUserPayBo) {
        SignContractInput signContractInput = new SignContractInput();
        signContractInput.setBizSerial(preUserPayBo.getBizSerial());
        signContractInput.setUid(preUserPayBo.getUid());
        signContractInput.setThirdPartyChannel(preUserPayBo.getThirdPartyChannel());
        signContractInput.setThirdPartyMerchId(preUserPayBo.getThirdPartyMerchId());
        signContractInput.setApplyDate(preUserPayBo.getPreUserPayApplyTime());
        signContractInput.setTransactionChannelSource(preUserPayBo.getTransactionChannelSource());
        signContractInput.setThirdPartyAppId(preUserPayBo.getThirdPartyAppId());
        signContractInput.setFromScene(TransType.USER_PAY);

        if (!StringUtils.isBlank(preUserPayBo.getCertificateNo())) {
            signContractInput.setCertificateNo(preUserPayBo.getCertificateNo());
        }
        if (!Objects.isNull(preUserPayBo.getCertificateTypeEnum())) {
            signContractInput.setCertificateTypeEnum(preUserPayBo.getCertificateTypeEnum());
        }
        if (!StringUtils.isBlank(preUserPayBo.getUserNamePersonas())) {
            signContractInput.setUserNamePersonas(preUserPayBo.getUserNamePersonas());
        }
        return signContractInput;
    }

}
