package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.card.common.constant.Function;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

/**
 * Created by wangyang on 2017/12/26.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "储蓄卡")
public class HbDebitCard {
    @ApiModelProperty("银行logo")
    private String bankLogo;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("银行卡ID")
    private String cardId;
    @ApiModelProperty("扣款限额")
    private Integer deductLimit;
    @ApiModelProperty("结束颜色")
    private String endColor;
    //1-true
    @ApiModelProperty("是否是默认卡，1：默认卡")
    private Integer isDefault;
    @ApiModelProperty("shortCardNo")
    private String shortCardNo;
    @ApiModelProperty("开始颜色")
    private String startColor;
    @ApiModelProperty("是否可用")
    private boolean available;
    @ApiModelProperty("信息")
    private String msg;
    //1-true
    @ApiModelProperty("是否置灰，1：置灰")
    private Integer isGrey;

    @ApiModelProperty("身份证")
    private String idNo;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("银行卡号")
    private String cardNo;

    @ApiModelProperty("是否需要补签协议支付")
    private Boolean needSignCard;

    @ApiModelProperty("重签约跳转链接")
    private String signCardJumpUrl;

    @ApiModelProperty("角标文案")
    private String cornerMarkDesc;

    @ApiModelProperty("角标样式")
    private String cornerMarkStyle;

    /**
     * false代表资方不支持
     */
    @ApiModelProperty("资方是否支持")
    private Boolean assetSupport;

    @ApiModelProperty("当前卡的绑定渠道")
    private List<Function> functions;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        HbDebitCard card = (HbDebitCard) o;

        return new EqualsBuilder()
                .append(bankName, card.bankName)
                .append(shortCardNo, card.shortCardNo)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(bankName)
                .append(shortCardNo)
                .toHashCode();
    }
}
