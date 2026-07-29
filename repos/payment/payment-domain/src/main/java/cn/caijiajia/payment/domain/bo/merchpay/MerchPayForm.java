/*
  Caijiajia confidential
  <p>
  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
  <p>
  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.PayeeAccountTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.UrgentTagEnum;
import cn.caijiajia.payment.common.req.JointMerchPayDetail;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author gogogo
 */
public class MerchPayForm {

    /**
     * extend key payMainBody（付款主体）
     */
    public static final String PAY_MAIN_BODY_EXTEND_KEY = "payMainBody";

    /**
     * payPreparer（付款制单人）
     */
    public static final String PAY_PREPARER_EXTEND_KEY = "payPreparer";

    /**
     * oracleOrderNo（每刻单据编号）
     */
    public static final String ORACLE_ORDER_NO_EXTEND_KEY = "oracleOrderNo";

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 普通大小金额「单位分」两种金额必传其一
     */
    private Integer amount;

    /**
     * 较大规模金额「单位分」两种金额必传其一
     */
    @Getter
    @Setter
    private Long largeAmount;

    @NotNull(message = "cardType 不能为空")
    private CardTypeEnum cardType;

    /**
     * 支付工具，默认为银行卡
     */
    @Setter
    @Getter
    private PayToolEnum payToolEnum = PayToolEnum.DEBIT_CARD;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    private String idCardNo;

    private Integer stage;

    private String creditNo;

    private Date merchDate;

    /**
     * 备注信息
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：NUSAGE-对应对账单中的摘要NARTXT），对私（4.2.直接代发代扣：MEMO-用途）
     */
    private String remark;

    /**
     * 产品编码
     * 使用业务场景：
     * 欧拉对接招行：对公-3.6.直接支付（EULER_C），对公-3.1.支付-审批（EULER_C_B），对私-4.2.直接代发代扣（EULER_P）
     */
    @Getter
    @Setter
    private String product;

    @Getter
    @Setter
    private AccountTypeEnum accountType;    //对公对私

    /**
     * 收款账户属于内部户 or 外部户
     */
    @Setter
    @Getter
    private PayeeAccountTypeEnum payeeAccountTypeEnum;

    @Getter
    @Setter
    private String payeeBankName;    //收款账户银行名称，如招商银行、工商银行等，对公代付必填

    @Getter
    @Setter
    private String payeeBankFullname;   //收款账户银行全称，如招商银行天山支行 等，对公代付必填

    /**
     * 收款银行编码,CMB:招商银行,参考银行编码附录,线下提供
     */
    private String payeeBankType;

    /**
     * 收款联行行号 对公代付必填
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：CRTBNK-收方开户行），对私（4.2.直接代发代扣：EACBNK-他行户口开户行）
     */
    @Getter
    @Setter
    private String payeeBankAssociatedCode;

    @Getter
    @Setter
    private String transactionChannelSource; // 渠道来源

    @Getter
    @Setter
    private String transLogTransSerial; // trans_log 中 trans_serial 提前生成,用于灰度，订单表迁移特殊操作

    /**
     * 付方账号
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：DBTACC-付方帐号），对私（4.2.直接代发代扣：DBTACC-转出账号）
     */
    @Getter
    @Setter
    private String payAccnbr;

    /**
     * 付方账号户名
     * 使用场景：CMBCYZL 对私付款
     */
    @Getter
    @Setter
    private String payAccName;

    /**
     * 付方银行编码
     */
    private String payBankCode;

    /**
     * 付方银行全称
     */
    @Getter
    @Setter
    private String payBankFullName;

    /**
     * 付方开户地区代码
     * 目前对接招行使用：
     * 对公（3.6.直接支付：DBTBBK-付方开户地区代码），对私（4.2.直接代发代扣：BBKNBR-分行代码）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A01
     */
    @Getter
    @Setter
    private String dbtbbk;

    /**
     * 收方行地址
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：CRTADR-收方行地址），对私（4.2.直接代发代扣：EACCTY-他行户口开户地）
     */
    @Getter
    @Setter
    private String payeeBankAddress;

    /**
     * 收方省份
     * 使用业务场景：
     * 欧拉对接招行使用：product是EULER_C_B若收款行是招商银行（行内交易）必填 对公（3.1.支付）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A18
     */
    @Getter
    @Setter
    private String crtpvc;

    /**
     * 收方城市
     * 使用业务场景：
     * 欧拉对接招行使用：product是EULER_C_B若收款行是招商银行（行内交易）必填 对公（3.1.支付）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A18
     */
    @Getter
    @Setter
    private String crtcty;

    /**
     * 是否需要审批，true-需要
     */
    @Setter
    @Getter
    private boolean needApproval = false;

    /**
     * 扩展域
     * key：payMainBody（付款主体），payPreparer（付款制单人），oracleOrderNo（每刻单据编号）
     */
    @Getter
    @Setter
    private JSONObject extend;

    /**
     * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    @Setter
    @Getter
    private String loanLifeToken;

    /**
     * 币种
     */
    private CurrencyEnum currency;

    /**
     * 同城标记
     */
    private boolean cityFlag;

    /**
     * 加急标记
     */
    private UrgentTagEnum urgentTag;

    /**
     * 使用场景，代付审批流中 申请人 名称
     */
    @Setter
    @Getter
    private String applicantName;

    /**
     * 使用场景，代付审批流中 申请人部门 名称
     */
    @Setter
    @Getter
    private String applicantDepartmentName;

    /**
     * 支付渠道
     * bizCode = YMJS 异名结算场景下必传
     */
    @Getter
    @Setter
    private String payChannel;

    /**
     * 商户号
     * bizCode = YMJS 异名结算场景下必传
     */
    @Getter
    @Setter
    private String merchId;

    /**
     * bizCode 的配置对象
     */
    @Getter
    @Setter
    private String bizName;

    /**
     * 助贷方主体
     */
    @Getter
    @Setter
    private String collaborativeEntity = PaymentConstants.SHKJ;

    /**
     * 主体：小贷，还呗
     */
    @Getter
    @Setter
    private EntityTypeEnum entityTypeEnum;

    /**
     * 多方联合代付，多方代付金额明细，联合代场景下必填
     */
    @Getter
    @Setter
    private List<JointMerchPayDetail> jointMerchPayDetailList;


    // 原路退款使用
    @Getter
    @Setter
    private TransType transType;

    // 正向交易流水号
    @Getter
    @Setter
    private String originalMerchSerial;

    // 原始渠道
    @Getter
    @Setter
    private String originalChannel;

    // 原始商户号
    @Getter
    @Setter
    private String originalMerchId;

    // 原始交易日
    @Getter
    @Setter
    private Date originalTransDate;

    // 原始卡号
    @Getter
    @Setter
    private String originalCardNo;

    // 账户余额
    @Getter
    @Setter
    private Long accountBalance;

    // 退款交易数
    @Getter
    @Setter
    private int refundTransCount;


    public Date getMerchDate() {
        return merchDate;
    }

    public void setMerchDate(Date merchDate) {
        this.merchDate = merchDate;
    }

    public String getIdCardNo() {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    public Integer getStage() {
        return stage;
    }

    public void setStage(Integer stage) {
        this.stage = stage;
    }

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public CardTypeEnum getCardType() {
        return cardType;
    }

    public void setCardType(CardTypeEnum cardType) {
        this.cardType = cardType;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreditNo() {
        return creditNo;
    }

    public void setCreditNo(String creditNo) {
        this.creditNo = creditNo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getPayBankCode() {
        return payBankCode;
    }

    public void setPayBankCode(String payBankCode) {
        this.payBankCode = payBankCode;
    }

    public String getPayeeBankType() {
        return payeeBankType;
    }

    public void setPayeeBankType(String payeeBankType) {
        this.payeeBankType = payeeBankType;
    }

    public CurrencyEnum getCurrency() {
        return currency;
    }

    public void setCurrency(CurrencyEnum currency) {
        this.currency = currency;
    }

    public boolean isCityFlag() {
        return cityFlag;
    }

    public void setCityFlag(boolean cityFlag) {
        this.cityFlag = cityFlag;
    }

    public UrgentTagEnum getUrgentTag() {
        return urgentTag;
    }

    public void setUrgentTag(UrgentTagEnum urgentTag) {
        this.urgentTag = urgentTag;
    }
}
