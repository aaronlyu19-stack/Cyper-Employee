package cn.caijiajia.channelcore.service.bo.lend;


import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LendSubmitInBo extends AbstractSerializable{
	private static final long serialVersionUID = -6024525169919936279L;
	/** 借款期数 **/
    private Integer stage;
    /** 借款金额 **/
    private Integer principal;
    /** 第三方借款提交流水号 **/
    private String serial;
    /** 借款卡号 **/
    private String cardNo;
    /** 还呗用户ID **/
    private String uid;
    /** 渠道用户ID **/
    private String cuid;
    /** 借款手机号 **/
    private String mobile;
    /** 借款姓名 **/
    private String name;
    /** 借款渠道 **/
    private String channel;
    /** 借款目的 **/
    private String lendPurpose;
    /** 借款扩展信息 **/
    private String extInfo;
    /** 借款扩展信息map **/
    private Map<String,Object> extendInfo;
    /** 借款渠道源请求Json **/
    private String originRequest;
    /** 用户所选资金区域 **/
    private String bankArea;
    /** 借款短信 **/
    private String verifyCode;
    /**
     * 用户基本信息
     */
    private UserBaseInfoReq userBaseInfoBO;

    /**
     * 通话记录信息
     */
    private ContactInfoReq contactInfoBO;

    /**
     * 定位信息
     */
    private LBSInfoReq lbsInfoBO;

    /**
     * 身份证信息
     */
    private IdentificationInfoReq identificationInfoBO;

    private String loanLifeToken;

    /**
     * 权益token
     */
    private String lendToken;

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;

    /**
     * 是否可以走权益
     */
    private Indicator chooseEquityLend;
    /**
     * 权益流水
     */
    private String equityToken;

    /**
     * 权益code
     */
    private String productCode;

    /**
     * 权益code
     */
    private String equityCode;
}
