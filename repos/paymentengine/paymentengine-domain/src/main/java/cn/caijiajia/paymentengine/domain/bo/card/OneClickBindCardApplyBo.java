package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 17:30
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OneClickBindCardApplyBo {

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 主唯一流水号，需保证唯一
     */
    private String bizSerial;

    /**
     *交易流水号
     */
    private String transSerial;

    /**
     *签约银行标志
     */
    private String bankCode;

    /**
     *用户姓名
     */
    private String userName;

    /**
     *银行卡类型
     */
    private CardTypeEnum cardType;

    /**
     *证件类型
     */
    private CertificateType certificateType;

    /**
     *证件编号
     */
    private String certificateNo;

    /**
     *银行预留手机号码
     */
    private String bankMobile;

    /**
     *交易类型
     */
    private TransTypeEnum transType;

    /**
     * 描述
     */
    private String statusDesc;

    /**
     *子交易类型
     */
    private SignCardTypeEnum subTransType;

    /**
     *场景类型
     */
    private SceneCodeEnum sceneCode;

    /**
     *子场景类型 默认为DEFAULT
     */
    private String subSceneCode;

    /**
     *绑卡渠道
     */
    private PayChannelEnum payChannel;

    /**
     * 扩展域,不可随意传值,需下游确认
     */
    private Map<String,Object> extInfo;

    /**
     *前台返回地址
     */
    private String pageUrl;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 卡系统id
     */
    private String cardId;

    /**
     * code码
     */
    private Integer hbCode;

    /**
     * 发卡银行地址
     */
    private String bankUrl;

    /**
     * 发卡银行请求参数
     */
    private String bankParams;

    /**
     * 提交下游时间
     */
    private Date submitAt;

    /**
     * 下游返回终态时间
     */
    private Date finishedAt;

    /**
     * 资金方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;

}
