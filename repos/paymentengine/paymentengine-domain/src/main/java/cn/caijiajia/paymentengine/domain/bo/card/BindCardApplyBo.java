package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/24 14:29
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindCardApplyBo {

    /**
     * 签约申请流水号,全局唯一
     */
    private String bizSerial;

    /**
     *交易流水号
     */
    private String transSerial;

    /**
     * uid
     */
    private String uid;

    /**
     * 用户姓名,传值则校验准确性
     */
    private String userName;

    /**
     * 银行卡ID
     */
    private String cardId;

    /**
     * 银行卡号
     */
    private String cardNo;

    /**
     * 银行卡类型
     */
    private CardTypeEnum cardType;

    /**
     * 签约银行标志
     */
    private String bankCode;

    /**
     * 证件类型
     */
    private CertificateType certificateType;

    /**
     * 证件编号
     */
    private String certificateNo;

    /**
     * 银行预留手机号码
     */
    private String bankMobile;

    /**
     * 交易类型
     */
    private TransTypeEnum transType;

    /**
     * 子交易类型
     */
    private SignCardTypeEnum subTransType;

    /**
     * 场景码
     */
    private SceneCodeEnum sceneCode;

    /**
     * 子场景类型 默认为DEFAULT
     */
    private String subSceneCode;

    /**
     * 验证方式
     */
    private VerifyTypeEnum verifyType;

    /**
     * 资金方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 所属渠道
     */
    private Function cardChannel;

    /**
     * 业务类型
     */
    private BusinessTypeEnum busiType;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 扩展域,不可随意传值,需下游确认
     */
    private Map<String,Object> reqExtInfo;

    /*****************以下为非请求参数****************/

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 签约渠道
     */
    private TransChannelEnum transChannel;

    /**
     * 是否是数禾兜底发码单
     */
    private Boolean paymentSendVcodeForFailed;

    /**
     * 是否设为数禾默认卡
     */
    private boolean paymentDefaultCard;


    /**
     * 是否设为资方默认卡
     */
    private boolean dockingDefaultCard;

    private BindCardResult bindCardResult;

    /**
     * 提交下游时间
     */
    private Date submitAt;

    /**
     * 下游返回终态时间
     */
    private Date finishedAt;

    /**
     * 资方要求协议支付   来自资金配置中心
     */
    private boolean protocolPaymentConfig;
    /**
     * 指定签约通道   来自资金配置中心
     */
    private List<String> paymentSignChannelList;

    private String loanLifeToken;

    public void buildBoByReq(TryBindCardReq tryBindCardReq){
        this.setBizSerial(tryBindCardReq.getBizSerial());
        this.setUid(tryBindCardReq.getUid());
        this.setCardId(tryBindCardReq.getCardId());
        this.setCardNo(tryBindCardReq.getCardNo());
        this.setCertificateType(tryBindCardReq.getCertificateType());
        this.setCertificateNo(tryBindCardReq.getCertificateNo());
        this.setUserName(tryBindCardReq.getUserName());
        this.setBankMobile(tryBindCardReq.getBankMobile());
        this.setTransType(tryBindCardReq.getTransType());
        this.setSubTransType(tryBindCardReq.getSubTransType());
        this.setSceneCode(tryBindCardReq.getSceneCode());
        this.setSubSceneCode(tryBindCardReq.getSubSceneCode());
        this.setVerifyType(tryBindCardReq.getVerifyType());
        this.setAssetBank(tryBindCardReq.getAssetBank());
        this.setAssetId(tryBindCardReq.getAssetId());
        this.setCardChannel(tryBindCardReq.getCardChannel());
        this.setBusiType(tryBindCardReq.getBusiType());
        this.setRequestSource(tryBindCardReq.getRequestSource());
        this.setReqExtInfo(tryBindCardReq.getReqExtInfo());
    }
}
