package cn.caijiajia.fundcore.bo.equity;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityExtendInfoBo {

    @ApiModelProperty("权益介绍H5地址")
    private String equityUrl;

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

    @ApiModelProperty("权益协议信息集合")
    private List<ExtendContractInfo> contractInfoList;

    /**
     * 权益协议信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtendContractInfo {

        @ApiModelProperty("协议链接")
        private String url;

        @ApiModelProperty("协议名称")
        private String contractName;
    }
}
