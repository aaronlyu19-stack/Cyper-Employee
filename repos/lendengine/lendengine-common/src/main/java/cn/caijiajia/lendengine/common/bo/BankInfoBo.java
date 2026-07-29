package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "资方信息")
public class BankInfoBo {

    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    private String bank;

    /**
     * 资方资金包
     */
    @ApiModelProperty(value = "资金包")
    private String assetId;

    @ApiModelProperty(value = "资方名称")
    private String bankName;

    @ApiModelProperty(value = "资金包名称")
    private String assetName;

    /**
     * 可用额度
     */
    @ApiModelProperty(value = "可用额度")
    private Integer availableLimit;

    /**
     * 最小借款额
     */
    @ApiModelProperty(value = "最小借款金额")
    private Integer minLoanAmount;

    /**
     * 资方借款状态
     *
     * @see cn.caijiajia.lendengine.common.constant.BankStatusEnum
     */
    @ApiModelProperty(value = "资方借款状态，参考BankStatusEnum")
    private String status;

    /**
     * 还款类型
     */
    @ApiModelProperty(value = "还款类型")
    private String repayType;

    /**
     * 角标
     */
    @ApiModelProperty(value = "角标")
    private String cornerMark;

    /**
     * 期数信息
     */
    @ApiModelProperty(value = "期数信息")
    private List<StageBoV3> stageBos;

    /**
     * 拒绝原因
     */
    @ApiModelProperty(value = "拒绝原因")
    private String refuseReason;

    /**
     * 是否可用
     */
    @ApiModelProperty(value = "是否可用")
    private boolean enable;

    /**
     * 账户类型
     */
    @ApiModelProperty(value = "账户类型")
    private String accountType;

    /**
     * 试算途径
     *
     * SELF：还呗试算
     *
     * BANK: 资方试算
     */
    @ApiModelProperty(value = "试算途径,SELF：还呗试算;BANK: 资方试算")
    private String repayPlanWay;

    /**
     * 用户年化费率
     *
     * 格式：0.2399
     */
    @ApiModelProperty(value = "用户年化费率,格式：0.2399")
    private BigDecimal annualFeeRate;

}
