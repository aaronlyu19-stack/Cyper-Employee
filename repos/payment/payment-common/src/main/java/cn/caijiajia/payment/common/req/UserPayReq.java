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

import cn.caijiajia.payment.common.constant.UserPayFormExtendParamKeys;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author gogogo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPayReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "amount 不能为空")
    private Integer amount;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "cardType 不能为空")
    private String cardType;

    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    private String certificateType;

    private String bizSerial;

    @NotBlank(message = "name 不能为空")
    private String name;

    @Builder.Default
    private boolean needChange = true;

    private boolean firstChannelNeedChange;

    private String channel;

    /**
     * 指定使用哪个渠道
     */
    private ThirdPartyChannel designatedChannelEnum;

    private Integer overdueDay;

    /**
     * 分账金额，按分账配置的顺序传，只能在分账业务场景下传该字段，其他场景禁止传入
     * 如配置了有A、B两个账户，代扣金额为100，A账户分账40，B账户分账30，则对应的顺序[40,30]，剩余的金额到主账户
     * 待废弃，mulShareInfos 替换此字段功能
     */
    @Deprecated
    private List<Integer> shareAmounts;

    /**
     * 非足额代扣最小扣款金额，只能在非足额代扣扣款业务下传该字段，其他场景禁止传入
     */
    private Long minDeductAmount;

    /**
     * 多方分账，分账商户号和金额为必传字段
     */
    private List<MulShareInfo> mulShareInfos;


    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

    /**
     * 扩展参数 key 集合{@link UserPayFormExtendParamKeys}
     */
    private JSONObject extend;

    /**
     * 还款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    private String repayLifeToken;

    /**
     * 还款场景，主动，人工，批扣等
     */
    private String repayScene;

    /**
     * 助贷方主体，待下线
     */
    @Deprecated
    private String collaborativeEntity = PaymentConstants.SHKJ;

}
