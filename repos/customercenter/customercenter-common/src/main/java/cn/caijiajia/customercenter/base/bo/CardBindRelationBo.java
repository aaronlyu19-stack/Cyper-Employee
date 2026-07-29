package cn.caijiajia.customercenter.base.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 卡绑定关系bo
 *
 * @author 黄昊
 * @date 2024/11/28 2:01 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBindRelationBo {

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

    @ApiModelProperty("卡创建时间")
    private Date createdAt;

    @ApiModelProperty("卡修改时间")
    private Date updatedAt;
}
