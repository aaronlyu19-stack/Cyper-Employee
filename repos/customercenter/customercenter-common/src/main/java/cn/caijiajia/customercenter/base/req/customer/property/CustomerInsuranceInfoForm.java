package cn.caijiajia.customercenter.base.req.customer.property;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 客户保险信息
 *
 * @author 黄士民
 * @date 2024/5/18 10:10
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class
CustomerInsuranceInfoForm {


    @ApiModelProperty("保单类型：寿险、意外保险")
    private String insuranceType;

    @ApiModelProperty("缴费金额(分)")
    private Integer paymentAmountYearly;

    @ApiModelProperty("保单影像id")
    private String insuranceImgId;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}