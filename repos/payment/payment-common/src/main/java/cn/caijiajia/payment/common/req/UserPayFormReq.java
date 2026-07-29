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

import cn.caijiajia.payment.common.bo.UserPaySignContractInfoBo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author gogogo
 */
@Setter
@Getter
public class UserPayFormReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "amount 不能为空")
    private Integer amount;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    private String cardNo;

    private CardTypeEnum cardType;

    private String certificateNo;

    private CertificateType certificateType;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "name 不能为空")
    private String name;

    private boolean needChange = true;

    private boolean firstChannelNeedChange;

    private String channel;

    /**
     * 指定使用哪个渠道
     */
    private ThirdPartyChannel designatedChannelEnum;

    /**
     * payment_trans表中transSerial
     * 数据生命周期
     * 1.同步，异步还款 落 payment_trans 时落值
     * 2.后续在 insert trans_log 时取值
     * */
    private String paymentTransSerial;

    /**
     * 非足额代扣最小扣款金额
     */
    private Long minDeductAmount;

    /**
     * 分账金额,非必填，按分账配置的顺序传，
     * 如配置了有A、B两个账户，代扣金额为100，A账户分账40，B账户分账30，则对应的顺序[40,30]，剩余的金额到主账户
     */
    @Deprecated
    private List<Integer> shareAmounts;

    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

    /**
     * 多方分账，分账商户号和金额为必传字段
     */
    private List<MulShareInfo> mulShareInfos;

    /**
     * 扩展参数 key 集合
     */
    private JSONObject extend;

    /**
     * 还款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    private String repayLifeToken;

    /**
     * 还款方式：主动，人工，批扣，代收策略中会使用
     */
    private String repayScene;

    /**
     * 助贷方主体，待下线
     */
    @Deprecated
    private String collaborativeEntity = PaymentConstants.SHKJ;

    /**
     * 主体：小贷，还呗
     */
    @ApiModelProperty(value = "主体：小贷，还呗")
    private EntityTypeEnum entityTypeEnum;

    /**
     * 银行卡预留手机号
     */
    @ApiModelProperty(value = "银行卡预留手机号")
    private String bankCardReservedMobile;

    /**
     * 签约协议信息
     */
    @ApiModelProperty(value = "协议签约信息")
    private List<UserPaySignContractInfoBo> userPaySignContractInfoBos;


}
