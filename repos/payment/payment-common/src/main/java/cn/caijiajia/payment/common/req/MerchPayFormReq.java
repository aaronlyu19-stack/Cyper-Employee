/*
  Caijiajia confidential
  <p>
  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
  <p>
  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.PayeeAccountTypeEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.UrgentTagEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author gogogo
 */
@Setter
@Getter
@ApiModel(value = "代付申请请求")
public class MerchPayFormReq {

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
    /**
     * ====================================================交易信息-begin==========================================================
     */
    /**
     * 普通大小金额「单位分」两种金额必传其一
     */
    @ApiModelProperty(value = "交易信息，交易金额，单位：分，废弃中推荐使用 largeAmount", hidden = true)
    @Deprecated
    private Integer amount;


    /**
     * 较大规模金额「单位分」两种金额必传其一
     */
    @ApiModelProperty(value = "交易信息，交易金额，单位：分", required = true)
    private Long largeAmount;

    /**
     * 支付工具，默认为银行卡
     */
    @ApiModelProperty(value = "交易信息，支付工具，默认为:DEBIT_CARD-银行卡")
    private PayToolEnum payToolEnum = PayToolEnum.DEBIT_CARD;

    @ApiModelProperty(value = "交易信息，业务码，常量值，支付运营负责人会根据业务场景进行分配", required = true)
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    /**
     * 产品编码
     * 使用业务场景：
     * 欧拉对接招行：对公-3.6.直接支付（EULER_C），对公-3.1.支付-审批（EULER_C_B），对私-4.2.直接代发代扣（EULER_P）
     */
    @ApiModelProperty(value = "交易信息，产品编码")
    private String product;

    @ApiModelProperty(value = "交易信息，交易流水号，全局唯一", required = true)
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 备注信息
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：NUSAGE-对应对账单中的摘要NARTXT），对私（4.2.直接代发代扣：MEMO-用途）
     */
    @ApiModelProperty(value = "交易信息，交易备注，此字段会当做交易用途上送到代付渠道")
    private String remark;

    @ApiModelProperty(value = "交易信息，交易来源")
    private String transactionChannelSource; // 渠道来源

    /**
     * 是否需要审批，true-需要
     */
    @ApiModelProperty(value = "交易信息，是否需要审批，如果需要审批则需上送审批流相关参数", example = "true：审批，false：不需要审批")
    private boolean needApproval = false;

    /**
     * 扩展域
     * key：payMainBody（付款主体），payPreparer（付款制单人），oracleOrderNo（每刻单据编号）
     */
    @ApiModelProperty(value = "交易信息，扩展参数", example = "审批流相关参数：key：payMainBody（付款主体），payPreparer（付款制单人），oracleOrderNo（每刻单据编号）")
    private JSONObject extend;

    /**
     * bizCode = YMJS 异名结算场景下必传
     */
    @ApiModelProperty(value = "交易信息，支付渠道")
    private String payChannel;

    /**
     * bizCode = YMJS 异名结算场景下必传
     */
    @ApiModelProperty(value = "商户号")
    private String merchId;

    /**
     * ====================================================交易信息-end==========================================================
     */

    /**
     * ====================================================收款方信息-begin==========================================================
     */
    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty(value = "收款方信息，用户id", required = true)
    private String uid;

    @ApiModelProperty(value = "收款方信息，收款卡类型", required = true, example = "DEBIT：储蓄卡，CREDIT：信用卡")
    @NotNull(message = "cardType 不能为空")
    private CardTypeEnum cardType;

    @ApiModelProperty(value = "收款方信息，收款账号", required = true)
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @ApiModelProperty(value = "收款方信息，收款人姓名", required = true)
    @NotBlank(message = "name 不能为空")
    private String name;

    @ApiModelProperty(value = "收款方信息，证件号码")
    private String idCardNo;

    /**
     * 证件类型，默认身份证
     */
    @ApiModelProperty(value = "收款方信息，证件类型，默认为身份证", example = "ID_CARD")
    private CertificateType certificateTypeEnum = CertificateType.ID_CARD;

    @ApiModelProperty(value = "收款方信息，收款账号类型", example = "TO_C:对公，TO_P:对私")
    private AccountTypeEnum accountType;    //对公对私

    @ApiModelProperty(value = "收款方信息，收款账户银行名称", example = "如招商银行、工商银行等，对公代付必填")
    private String payeeBankName;    //收款账户银行名称，如招商银行、工商银行等，对公代付必填

    @ApiModelProperty(value = "收款方信息，收款账户银行全称", example = "如招商银行天山支行 等，对公代付必填")
    private String payeeBankFullname;   //收款账户银行全称，如招商银行天山支行 等，对公代付必填

    /**
     * 收款联行行号 对公代付必填
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：CRTBNK-收方开户行），对私（4.2.直接代发代扣：EACBNK-他行户口开户行）
     */
    @ApiModelProperty(value = "收款方信息，收款联行行号")
    private String payeeBankAssociatedCode;


    /**
     * 收方行地址
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：CRTADR-收方行地址），对私（4.2.直接代发代扣：EACCTY-他行户口开户地）
     */
    @ApiModelProperty(value = "收款方信息，收方行地址，对公付款必填")
    private String payeeBankAddress;

    /**
     * 收方省份
     * 使用业务场景：
     * 欧拉对接招行使用：product是EULER_C_B若收款行是招商银行（行内交易）必填 对公（3.1.支付）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A18
     */
    @ApiModelProperty(value = "收款方信息，收方省份，对公付款必填")
    private String crtpvc;

    /**
     * 收方城市
     * 使用业务场景：
     * 欧拉对接招行使用：product是EULER_C_B若收款行是招商银行（行内交易）必填 对公（3.1.支付）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A18
     */
    @ApiModelProperty(value = "收款方信息，收方城市，对公付款必填")
    private String crtcty;

    /**
     * 收款账户属于内部户 or 外部户
     */
    @ApiModelProperty(value = "收款方信息，收方账号属性")
    private PayeeAccountTypeEnum payeeAccountTypeEnum;

    @ApiModelProperty(value = "收款银行编码", example = "CMB:招商银行,参考银行编码附录,线下提供", required = true)
    private String payeeBankType;

    /**
     * ====================================================收款方信息-end==========================================================
     */


    /**
     * ====================================================付款方信息-begin==========================================================
     */
    /**
     * 付方账号
     * 使用业务场景：
     * 欧拉对接招行使用：对公（3.6.直接支付：DBTACC-付方帐号），对私（4.2.直接代发代扣：DBTACC-转出账号）
     */
    @ApiModelProperty(value = "付款方信息，付款方账号，对公付款必填")
    private String payAccnbr;

    @ApiModelProperty(value = "付款方信息，付款方账号对应户名，cmbcyzl 对私付款必填")
    private String payAccName;

    /**
     * 付方开户地区代码
     * 目前对接招行使用：
     * 对公（3.6.直接支付：DBTBBK-付方开户地区代码），对私（4.2.直接代发代扣：BBKNBR-分行代码）
     * 枚举值：https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/API.aspx?FLA/A01
     */
    @ApiModelProperty(value = "付款方信息，付方开户地区代码，对公付款必填")
    private String dbtbbk;

    @ApiModelProperty(value = "付方银行编码")
    private String payBankCode;

    @ApiModelProperty(value = "付款方银行全称")
    private String payBankFullName;

    /**
     * ====================================================付款方信息-end==========================================================
     */

    @ApiModelProperty(hidden = true)
    private Integer stage;

    @ApiModelProperty(hidden = true)
    private String creditNo;

    @ApiModelProperty(hidden = true)
    private Date merchDate;

    @ApiModelProperty(hidden = true)
    private String transLogTransSerial; // trans_log 中 trans_serial 提前生成,用于灰度，订单表迁移特殊操作
    /**
     * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    @ApiModelProperty(hidden = true)
    private String loanLifeToken;

    @ApiModelProperty(value = "币种", example = "[{\"code\":\"CNY\",\"message\":\"人民币\"},{\"code\":\"HKD\",\"message\":\"港币\"},{\"code\":\"USD\",\"message\":\"美元\"}]")
    private CurrencyEnum currency;

    @ApiModelProperty(value = "同城标记", example = "true:同城,false:非同城")
    private boolean cityFlag;

    @ApiModelProperty(value = "加急标记", example = "ORDINARY:普通，URGENT:加急，EXTRA_URGENT:特急")
    private UrgentTagEnum urgentTag;

    /**
     * 使用场景，代付审批流中 申请人 名称
     */
    @ApiModelProperty(value = "代付申请人姓名")
    private String applicantName;

    /**
     * 使用场景，代付审批流中 申请人部门 名称
     */
    @ApiModelProperty(value = "代付申请人所在部门名称")
    private String applicantDepartmentName;

    /**
     * 助贷方主体
     */
    @ApiModelProperty(value = "助贷方主体")
    private String collaborativeEntity = PaymentConstants.SHKJ;

    /**
     * 主体：小贷，还呗
     */
    @ApiModelProperty(value = "主体：小贷，还呗")
    private EntityTypeEnum entityTypeEnum;

    /**
     * 多方联合代付，多方代付金额明细，联合代场景下必填
     */
    @ApiModelProperty(value = "多方联合代付，各方代付金额明细")
    private List<JointMerchPayDetail> jointMerchPayDetailList;
}
