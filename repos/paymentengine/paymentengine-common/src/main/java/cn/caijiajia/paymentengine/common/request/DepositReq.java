package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.paymentengine.common.enums.DepositTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 10:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("打款接口请求参数")
public class DepositReq {
    @ApiModelProperty("uid")
    @NotNull(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty("请求序列号，要求唯一")
    @NotNull(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty("打款业务码")
    @NotNull(message = "bizCode 不能为空")
    private String bizCode;

    @ApiModelProperty("支付类型")
    @NotNull(message = "depositType 不能为空")
    private DepositTypeEnum depositType;

    @ApiModelProperty("请求来源")
    @NotNull(message = "requestSource 不能为空")
    private String requestSource;

    @ApiModelProperty("打款金额，单位分")
    @NotNull(message = "amount 不能为空")
    private Long amount;

    @ApiModelProperty("扩展字段")
    private String extField;

    @ApiModelProperty("产品类型")
    @NotNull(message = "product 不能为空")
    private String product;

    @ApiModelProperty("合作方,不仅仅是指资方，如保险的对公代付，则标示的为保险合作方")
    @NotNull(message = "partner 不能为空")
    private String partner;

    @ApiModelProperty("打款备注,例如订单号")
    @NotNull(message = "depositRemark 不能为空")
    private String depositRemark;
}
