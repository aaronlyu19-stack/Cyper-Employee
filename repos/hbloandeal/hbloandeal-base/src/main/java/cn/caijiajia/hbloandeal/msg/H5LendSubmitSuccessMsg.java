package cn.caijiajia.hbloandeal.msg;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * h5借款提交成功消息
 *
 * @author hh～～
 * @date 2022/3/8 下午5:56
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5LendSubmitSuccessMsg {

    @NotNull(message = "bizSerial不能为空")
    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;
    /**
     * 借款卡编号
     */
    @ApiModelProperty(value = "借款卡Id")
    private String lendCardId;
    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;

    @ApiModelProperty(value = "借款金额")
    private Integer lendAmount;

    @ApiModelProperty(value = "分期")
    private Integer stage;

    /**
     * 借款用途
     */
    @ApiModelProperty(value = "借款用途")
    private String lendPurpose;


    /**
     * 还款卡id
     */
    @ApiModelProperty(value = "还款卡Id")
    private String repayCardId;


    /**
     * 大字段内容
     */
    @ApiModelProperty(value = "大字段内容")
    private Map<String, Object> extField;



    @ApiModelProperty(value = "产品")
    private String product;

    @ApiModelProperty(value = "产品编号")
    private String productCd;

    private String uid;

    @ApiModelProperty(value = "提交成功后订单号")
    private String orderNo;

}
