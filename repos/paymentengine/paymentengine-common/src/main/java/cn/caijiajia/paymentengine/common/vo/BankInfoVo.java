package cn.caijiajia.paymentengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/02 17:43
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankInfoVo {

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransTypeEnum}
     */
    @ApiModelProperty("交易类型 参考TransTypeEnum")
    private String transType;

    /**
     * {@link cn.caijiajia.payment.common.constant.SignCardTypeEnum}
     */
    @ApiModelProperty("子交易类型 参考SignCardTypeEnum")
    private String subTransType;

    /**
     * {@link cn.caijiajia.payment.common.constant.PayChannelEnum}
     */
    @ApiModelProperty("绑卡途径 参考PayChannelEnum")
    private String payChannel;

    /**
     * {@link cn.caijiajia.payment.common.constant.CardTypeEnum}
     */
    @ApiModelProperty("银行卡类型 参考CardTypeEnum")
    private String cardType;

    @ApiModelProperty("发卡行Code")
    private String bankCode;

    @ApiModelProperty("发卡银行名称(中文)")
    private String bankName;

    @ApiModelProperty("扩展信息")
    private Map<String,Object> resExtInfo;
}
