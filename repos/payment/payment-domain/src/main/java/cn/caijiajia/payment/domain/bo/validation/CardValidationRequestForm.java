/*
  Caijiajia confidential

  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.

  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.domain.bo.validation;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.CertificateType;
import lombok.Data;

/**
 * @author gogogo
 */
@Data
public class CardValidationRequestForm {

//    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotNull(message = "cardType 不能为空")
    private CardTypeEnum cardType;

    /**
     * 银行名称
     */
    private String bankName;

    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    private CertificateType certificateType;

    @NotBlank(message = "name 不能为空")
    private String name;

    private String mobile;

    private String verfCode;

    private String transSerial;

    /**
     * 请求标识，用于选取特定的支付渠道
     * AUDIT：风控特殊需求，需要进行信用卡四要素验证，但是成本较高，故仅风控选择此种验卡渠道。
     */
    private String requestFlag;

    /**
     * 订单表主键
     */
    private String paymentTransSerial;

    /**
     * 验卡渠道花费
     */
    private BigDecimal channelCost;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 和渠道交互的流水号
     */
    private String merchSerial;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 事件编号
     */
    private String eventNo;

    /**
     * 协议签约场景
     */
    private String signContractScene;

    /**
     * 外部指定优先使用的签约渠道
     */
    private List<String> prioritySignChannelList;

    /**
     * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    private String loanLifeToken;

    /**
     * 交易金额
     */
    private long amount;

    /**
     * 交易来源渠道（app/api（vivo、duxiaoman 等））
     */
    private String channel;

}
