package cn.caijiajia.paymentengine.wrapper.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 卡对象
 *
 * @author: wuqingwu
 * @create: 2024/11/19 16:09
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardInfoWrapper {


    @ApiModelProperty("绑定渠道")
    private String bindChannel;
    @ApiModelProperty("业务类型")
    private String businessType;
    @ApiModelProperty("资方bank")
    private String assetBank;
    @ApiModelProperty("资金包")
    private String assetId;
    @ApiModelProperty("发卡行")
    private String cardBankName;
    @ApiModelProperty("卡号")
    private String cardNo;
    @ApiModelProperty("卡id")
    private String cardId;
    @ApiModelProperty("资方默认卡")
    private Boolean assertDefault;
    @ApiModelProperty("产品默认卡")
    private Boolean productDefault;
    @ApiModelProperty("是否是本人卡 false代表不是")
    private Boolean cardOwner;
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("手机号")
    private String mobile;
    @ApiModelProperty("卡类型")
    private String cardType;
    @ApiModelProperty("卡创建时间")
    private Date createdAt;
    @ApiModelProperty("身份证号")
    private String certificateNo;

}
