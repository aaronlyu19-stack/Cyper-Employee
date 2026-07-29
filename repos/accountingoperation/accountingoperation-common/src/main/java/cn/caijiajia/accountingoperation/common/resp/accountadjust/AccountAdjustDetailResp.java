package cn.caijiajia.accountingoperation.common.resp.accountadjust;

import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/7/18
 * time 下午1:13
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("调账工单任务详情响应参数")
public class AccountAdjustDetailResp {
    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    private String stageOrderNo;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String name;

    /**
     * 客户号
     */
    @ApiModelProperty(value = "客户号")
    private String customerNo;

    /**
     * uid
     */
    @ApiModelProperty(value = "uid")
    private String uid;

    /**
     * 资金包
     */
    @ApiModelProperty(value = "资金包")
    private String assetId;


    /**
     * 放款机构
     */
    @ApiModelProperty(value = "放款机构")
    private String bankName;


    /**
     * 调整手续费
     */
    @ApiModelProperty(value = "调整手续费")
    private Integer totalAdjustFee;

    /**
     * 调整担保费
     */
    @ApiModelProperty(value = "调整担保费")
    private Integer totalAdjustWarrantyFee;
    /**
     * 调整资产管理咨询费
     */
    @ApiModelProperty(value = "调整资产管理咨询费")
    private Integer totalAdjustAmcFee;

    /**
     * 调整罚息
     */
    @ApiModelProperty(value = "调整罚息")
    private Integer totalAdjustInterest;

    /**
     * 调整滞纳金
     */
    @ApiModelProperty(value = "调整滞纳金")
    private Integer totalAdjustLateFee;
    /**
     * 调整的提前结清手续费
     */
    @ApiModelProperty(value = "调整的提前结清手续费")
    private Integer totalAdjustEarlySettle;

    /**
     * 调整方向
     */
    @ApiModelProperty(value = "调整方向")
    private String adjustDirection;

    /**
     * 调整类型
     */
    @ApiModelProperty(value = "调整类型")
    private String adjustType;

    /**
     * 调整原因
     */
    @ApiModelProperty(value = "调整原因")
    private String adjustReason;

    /**
     * 调整前手续费金额总和
     */
    @ApiModelProperty(value = "调整前手续费金额总和")
    private Integer totalLeftFee;

    /**
     * 调整前罚息金额
     */
    @ApiModelProperty(value = "调整前罚息金额")
    private Integer totalLeftInterest;

    /**
     * 调整前滞纳金金额总和
     */
    @ApiModelProperty(value = "调整前滞纳金金额总和")
    private Integer totalLeftLateFee;

    /**
     * 调整前担保费总和
     */
    @ApiModelProperty(value = "调整前担保费总和")
    private Integer totalLeftWarrantyFee;

    /**
     * 调整前资产管理咨询费总和
     */
    @ApiModelProperty(value = "调整资产管理咨询费总和")
    private Integer totalLeftAmcFee;

    /**
     * 调整前提前结清手续费总和
     */
    @ApiModelProperty(value = "调整前提前结清手续费总和")
    private Integer totalLeftEarlySettle;

    /**
     * 调整说明
     */
    @ApiModelProperty(value = "调整说明")
    private String adjustRemark;

    /**
     * 踢退原因
     */
    @ApiModelProperty(value = "踢退原因")
    private String rejectReason;

    /**
     * 上传附件的路径
     */
    @ApiModelProperty(value = "上传附件的路径")
    private List<String> annexPaths;


    @ApiModelProperty(value = "分期信息")
    private List<AccountAdjustPlanInfoDto> planInfos;
}
