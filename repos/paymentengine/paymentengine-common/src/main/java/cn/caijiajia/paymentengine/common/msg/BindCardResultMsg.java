package cn.caijiajia.paymentengine.common.msg;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @description: 结果消息
 * @author: wuqingwu
 * @create: 2021/11/06 17:08
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindCardResultMsg {

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 主唯一流水号，需保证唯一
     */
    private String bizSerial;

    /**
     * 交易流水号
     */
    private String transSerial;
    /**
     * 场景类型
     */
    private SceneCodeEnum sceneCode;
    /**
     * 子场景类型 默认为DEFAULT
     */
    private String subSceneCode;
    /**
     * 签约银行标志
     */
    private String bankCode;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 银行卡类型
     */
    private CardTypeEnum cardType;
    /**
     * 用户姓名
     */
    private String userName;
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
     * 绑卡渠道
     */
    private TransChannelEnum transChannel;
    /**
     * 绑卡子渠道
     */
    private PayChannelEnum payChannel;

    /**
     * 卡所属渠道
     */
    private Function systemNo;

    /**
     * 业务类型
     */
    private BusinessTypeEnum busiType;

    /**
     * 状态
     */
    private TransStatus transStatus;
    /**
     * 描述
     */
    private String statusDesc;
    /**
     * 卡系统id
     */
    private String cardId;
    /**
     * 银行卡名称
     */
    private String bankName;

    /**
     * 资方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;
    /**
     * 渠道方流水号
     */
    private String outerOrderNo;
    /**
     * 响应hbCode
     */
    private Integer hbCode;
    /**
     * 扩展域,不可随意传值,需下游确认
     */
    private Map<String,Object> extInfo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
