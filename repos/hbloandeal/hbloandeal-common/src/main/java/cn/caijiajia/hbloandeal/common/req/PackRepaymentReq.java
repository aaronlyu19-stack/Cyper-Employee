/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.hbloandeal.common.req;

import cn.caijiajia.loanproduct.common.constant.PackRepayMethodEnum;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class PackRepaymentReq {

    @NotBlank(message = "token不能为空")
    private String token;

    @NotBlank(message = "reapaymentType不能为空")
    private String repaymentType;

    private String debitCardId;

    private String seqNo;

    private String vcode;

    @NotNull(message = "repaymentAmount不能为空")
    private Integer repaymentAmount;

    @NotNull(message = "discountAmount不能为空")
    private Integer discountAmount;

    // 用户选择还款方式
    private PackRepayMethodEnum packRepayMethodEnum;

    private String clientIp;

    private String bank;

    private String assetId;

    /**产品类型*/
    private String productType;

    /**溢缴款金额*/
    private Integer overpaymentAmount;

    /**是否选中溢缴款*/
    private boolean overpaymentSelected;

    /**发送动码场景*/
    private String scene;

    /**手机号码*/
    private String mobile;

    /** 优惠券ID(不使用返回0) */
    private String couponId;

    /** 优惠券优惠金额 */
    private Integer couponValue;

    /** 优惠券优惠类型 */
    private String couponType;

    // 冗余字段, 仅用于hbloandeal灰度
    private List<String> repaymentList;

    // 账期列表
    private List<String> billCycleList;

    @ApiModelProperty("信息采集事件")
    private String event;

    @ApiModelProperty("信息采集correlationId")
    private String correlationId;

    @ApiModelProperty("信息采集behaviorId")
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;
}