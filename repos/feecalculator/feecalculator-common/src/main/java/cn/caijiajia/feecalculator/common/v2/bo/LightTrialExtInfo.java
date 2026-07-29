package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/6/26 8:19 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LightTrialExtInfo {

    @ApiModelProperty("权益费金额")
    private Integer equityAmount;

    @ApiModelProperty("权益介绍H5地址")
    private String useEquityUrl;

    @ApiModelProperty("权益协议信息")
    private List<EquityContractInfo> contractInfoList;

    @ApiModelProperty("权益面值")
    private Integer equityParValue;

    @ApiModelProperty("权益个数")
    private Integer equityNumber;

    @ApiModelProperty("权益供应商简称")
    private String equitySupplierAbbreviation;

    @ApiModelProperty("权益供应商全称")
    private String equitySupplierFullName;

    @ApiModelProperty("权益供应商客服电话")
    private String equitySupplierCustomerServiceLine;
}
