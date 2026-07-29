package cn.caijiajia.paymentengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/07 15:40
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardInfoVo {

    @ApiModelProperty("发卡行")
    private String bankName;

    @ApiModelProperty("手机号")
    private String bankMobile;

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("银行卡ID")
    private String cardId;

    @ApiModelProperty("银行卡类型 参考cn.caijiajia.card.common.constant.CardType")
    private String cardType;

    @ApiModelProperty("是否还呗默认卡")
    private Boolean hbDefaultCard;

    @ApiModelProperty("是否资方默认卡")
    private Boolean bankDefaultCard;

    @ApiModelProperty("是否可用")
    private Boolean supported;

    @ApiModelProperty("不可用时错误码 参考cn.caijiajia.paymentengine.common.enums.UnSupportCode")
    private String unSupportCode;


    /**
     * 绑卡时间
     */
    @ApiModelProperty("卡创建时间")
    private Date cardCreateAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("卡更新时间")
    private Date cardUpdateAt;
}
