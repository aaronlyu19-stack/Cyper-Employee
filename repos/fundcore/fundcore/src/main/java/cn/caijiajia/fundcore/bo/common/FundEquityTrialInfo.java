package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.bo.AmountComponentBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 权益试算信息
 *
 * @auth ：majc
 * @date ：2025/6/19
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FundEquityTrialInfo {


    @ApiModelProperty("是否搭建权益")
    private boolean equitySelected;

    @ApiModelProperty("权益费金额")
    private Integer equityAmount;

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

    @ApiModelProperty("权益介绍H5地址")
    private String equityUrl;

    @ApiModelProperty("权益协议信息集合")
    private List<ContractInfo> contractInfoList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class ContractInfo {

        @ApiModelProperty("协议链接")
        private String url;

        @ApiModelProperty("协议名称")
        private String contractName;
    }

    @ApiModelProperty("权益分期计划")
    private EquityPlanInfo equityPlanInfo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class EquityPlanInfo {
        @ApiModelProperty("总本金")
        private Integer totalPrincipal;

        @ApiModelProperty("总利息")
        private Integer totalInterest;

        @ApiModelProperty("总利息")
        private String ratioYear;

        @ApiModelProperty("权益分期计划")
        private List<FundTrialStagePlanInfo> stagePlanList;

    }


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "分期计划信息")
    public static class FundTrialStagePlanInfo {

        @ApiModelProperty(value = "本金")
        private Integer principal;

        @ApiModelProperty(value = "利息")
        private Integer interest;

        @ApiModelProperty(value = "还款日")
        private String repayDate;

        @ApiModelProperty(value = "期次")
        private Integer stage;

        @ApiModelProperty(value = "金额组成成分")
        private List<AmountComponentBo> componentList;
    }


}
