package cn.caijiajia.hbloandeal.service.lendv3.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/4/13 8:55 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankInfoBo {
    @ApiModelProperty(value = "资方")
    private String bank;

    @ApiModelProperty(value = "资金包")
    private String assetId;

    @ApiModelProperty(value = "资方名称")
    private String bankName;

    @ApiModelProperty(value = "资金包名称")
    private String assetName;

    @ApiModelProperty(value = "可用额度")
    private Integer availableLimit;

    @ApiModelProperty(value = "最小借款金额")
    private Integer minLoanAmount;

    @ApiModelProperty(value = "资方借款状态，参考BankStatusEnum")
    private String status;

    @ApiModelProperty(value = "还款类型")
    private String repayType;

    @ApiModelProperty(value = "角标")
    private String cornerMark;

    @ApiModelProperty(value = "期数信息")
    private List<StageBo> stageBos;

    @ApiModelProperty(value = "拒绝原因")
    private String refuseReason;

    @ApiModelProperty(value = "是否可用")
    private boolean enable;

    @ApiModelProperty(value = "账户类型")
    private String accountType;

    @ApiModelProperty(value = "试算途径,SELF：还呗试算;BANK: 资方试算")
    private String repayPlanWay;

    @ApiModelProperty(value = "用户年化费率,格式：0.2399")
    private BigDecimal annualFeeRate;
}
