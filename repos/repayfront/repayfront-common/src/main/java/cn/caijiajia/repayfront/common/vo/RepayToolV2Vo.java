package cn.caijiajia.repayfront.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/06/08 13:49
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款支付工具响应")
public class RepayToolV2Vo {

    @ApiModelProperty(name = "支付方式")
    private String payType;
    @ApiModelProperty(name = "logo地址")
    private String logoUrl;
    @ApiModelProperty(name = "卡展示数量")
    private Integer cardNum;
    @ApiModelProperty(name = "归组标识,xxx-推荐,xxx-其他")
    private String groupFlag;
    @ApiModelProperty(name = "是否默认选中")
    private Boolean defaultChosen;
    @ApiModelProperty(name = "协议编码")
    private String agreementCode;
    @ApiModelProperty(name = "协议子编码")
    private String agreementSubCode;


    @ApiModelProperty(name = "支付方式名称")
    private String payTypeName;
    @ApiModelProperty(name = "是否支持展示")
    private Boolean supportShow;
    @ApiModelProperty(name = "是否置灰展示")
    private Boolean grayShow;
    @ApiModelProperty(name = "展示顺序号")
    private Integer payTypeSeqNo;
    @ApiModelProperty(name = "是否折叠")
    private Boolean cover;
    @ApiModelProperty(name = "推荐使用标识")
    private String recommended;
    @ApiModelProperty(name = "支付方式下方提示文案")
    private String underTipsMsg;
    @ApiModelProperty(name = "支付方式后方提示文案")
    private String afterTipsMsg;
    @ApiModelProperty(name = "线下支付时对公账号主体")
    private String payee;
    @ApiModelProperty(name = "线下支付时银行账户")
    private String bankNo;
    @ApiModelProperty(name = "线下支付时银行支行")
    private String bankName;
}
