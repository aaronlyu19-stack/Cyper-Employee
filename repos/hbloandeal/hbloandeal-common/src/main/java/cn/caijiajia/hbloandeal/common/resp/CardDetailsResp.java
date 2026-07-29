package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/12/25 3:06 PM
 * @description: 银行卡详情返回对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("银行卡详情返回对象")
public class CardDetailsResp {

    @ApiModelProperty("银行卡信息")
    private CardInfo cardInfo;

    @ApiModelProperty("解绑卡校验code码")
    private String unbindCheckCode;

    @ApiModelProperty("不支持解绑原因")
    private String unSupportUnbindReason;

    @ApiModelProperty("用户姓名是否一致")
    private Boolean userNameConsistent;

    @ApiModelProperty("借记卡解绑提示")
    private String debitUnbindTips;

    @ApiModelProperty("页面顶部跑马灯提示信息")
    private String pageTopTip;

    /**
     * 银行卡信息内部类
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("银行卡信息")
    public static class CardInfo {


        @ApiModelProperty("银行Logo")
        private String bankLogo;

        @ApiModelProperty("银行名称")
        private String bankName;

        @ApiModelProperty("卡Id")
        private String cardId;

        @ApiModelProperty("脱敏的银行卡号")
        private String cardNo;

        @ApiModelProperty("渐变结束颜色")
        private String endColor;

        @ApiModelProperty("是否是默认卡(0-否,1-是)")
        private Integer isDefault;

        @ApiModelProperty("脱敏的手机号")
        private String mobile;

        @ApiModelProperty("是否需要签约卡")
        private Boolean needSignCard;

        @ApiModelProperty("卡号后四位")
        private String shortCardNo;

        @ApiModelProperty("渐变开始颜色")
        private String startColor;

        @ApiModelProperty("用户姓名")
        private String userName;

        @ApiModelProperty("脱敏的身份证号")
        private String idNo;
    }
}
