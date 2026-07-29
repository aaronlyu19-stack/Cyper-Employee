package cn.caijiajia.customercenter.base.req.customer.property;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 客户公积金信息
 *
 * @author 黄士民
 * @date 2024/5/18 10:08
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerHousingFundInfoForm {

    @ApiModelProperty("月缴纳额金额（分）")
    private Integer paymentAmountMonthly;

    @ApiModelProperty("缴纳基数（分）")
    private Integer paymentBase;

    @ApiModelProperty("授权码")
    private String authorizationCode;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
