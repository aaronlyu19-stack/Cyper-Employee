package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 重新签约按钮描述
 *
 * @author 林选伟
 * @date 2020/12/24 11:11 上午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "按钮信息")
public class ResignButtonInfo {
    @ApiModelProperty("重新签约统一话术-借款提交页顶部")
    private String resignSubmitTopText;

    @ApiModelProperty("认证按钮信息--借款提交页")
    private ResignButtonGroup buttonInfo;

    @ApiModelProperty("重新签约统一话术-七日待还")
    private String reSignText;

    @ApiModelProperty("重新签约按钮信息--用于七日待还")
    private ButtonBo reSignButtonBo;

    @ApiModelProperty("支付宝签约话术文案")
    private String alipySignText;

    @ApiModelProperty("支付宝签约话术文案待还账单页话术")
    private String alipySignBillText;

    @ApiModelProperty("支付宝签约按钮文案")
    private String alipySignButtonText;

    /**
     * h5 策略化后相关的按钮链接需要返回h5的，但是如果是支付宝签约需要是原生的。
     */
    @ApiModelProperty("支付宝签约按钮跳转链接")
    private String alipaySignButtonUrl;

}
