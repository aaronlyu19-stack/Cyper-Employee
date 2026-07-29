package cn.caijiajia.paymentengine.wrapper.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 卡关系
 *
 * @author: wuqingwu
 * @create: 2024/11/28 16:00
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardRelationInfoBo {
    @ApiModelProperty("发卡行")
    private String bankName;
    @ApiModelProperty("手机号")
    private String bankMobile;
    @ApiModelProperty("卡号")
    private String cardNo;
    @ApiModelProperty("银行卡ID")
    private String cardId;
    @ApiModelProperty("银行卡类型 CREDIT/DEBIT")
    private String cardType;
    @ApiModelProperty("是否还呗默认卡")
    private Boolean hbDefaultCard;
    @ApiModelProperty("是否资方默认卡")
    private Boolean bankDefaultCard;
    @ApiModelProperty("是否本人卡")
    private Boolean cardOwner;
    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
