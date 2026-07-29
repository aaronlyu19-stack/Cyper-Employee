package cn.caijiajia.loancore.common.resp.fund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 资方分期
 * @author zfl
 * @date 2025/3/21 14:58
 */
@Getter
@Setter
@ApiModel("资方分期")
@Accessors(chain = true)
public class FundTermItem {
    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户唯一编号")
    private String uid;

    /**
     * 借据期供编号
     */
    @ApiModelProperty(value = "期供唯一标识符")
    private String termId;

    /**
     * 机构编号
     */
    @ApiModelProperty(value = "所属机构编码")
    private String org;


    /**
     * 借款协议编号
     */
    @ApiModelProperty(value = "主借款协议编号")
    private String billNo;

    /**
     * 期数
     */
    @ApiModelProperty(value = "当前还款期号（从1开始）")
    private Integer termNo;

    /**
     * 到期还款日
     */
    @ApiModelProperty(value = "计划还款截止日期")
    private Date pmtDueDate;

    /**
     * 宽限期
     */
    @ApiModelProperty(value = "宽限期天数（例如3天）")
    private Date graceDate;

    /**
     * 期供状态
     */
    @ApiModelProperty(value = "期供状态（PREPAYMENT/REPAYMENT_SUCCESS/OVERDUE）")
    private String termStatus;

    // 原始金额字段（单位：分）
    @ApiModelProperty(value = "原始计划本金金额")
    private Integer origSchdPrin;

    @ApiModelProperty(value = "原始计划利息金额")
    private Integer origSchdInt;

    @ApiModelProperty(value = "原始计划罚息金额")
    private Integer origSchdPen;

    @ApiModelProperty(value = "原始计划总应收金额")
    private Integer origSchdAmt;

    // 计划应还金额字段（单位：分）
    @ApiModelProperty(value = "当期应还本金金额")
    private Integer schdTotalPrin;

    @ApiModelProperty(value = "当期应还利息金额")
    private Integer schdTotalInt;

    @ApiModelProperty(value = "当期应还罚息金额")
    private Integer schdTotalPen;

    @ApiModelProperty(value = "当期应还总金额")
    private Integer schdTotalAmt;

    // 调整金额字段（单位：分）
    @ApiModelProperty(value = "本金调整金额（可正负）")
    private Integer adjPrin;

    @ApiModelProperty(value = "利息调整金额（可正负）")
    private Integer adjInt;

    @ApiModelProperty(value = "罚息调整金额（可正负）")
    private Integer adjPen;

    @ApiModelProperty(value = "总金额调整合计")
    private Integer adjAmt;

    // 实际结清金额字段（单位：分）
    @ApiModelProperty(value = "实际已结清本金金额")
    private Integer actualPrin;

    @ApiModelProperty(value = "实际已结清利息金额")
    private Integer actualInt;

    @ApiModelProperty(value = "实际已结清罚息金额")
    private Integer actualPen;

    @ApiModelProperty(value = "实际已结清总金额")
    private Integer actualAmt;

    // 应结金额字段（单位：分）
    @ApiModelProperty(value = "当期应付未付本金金额")
    private Integer schdActualPrin;

    @ApiModelProperty(value = "当期应付未付利息金额")
    private Integer schdActualInt;

    @ApiModelProperty(value = "当期应付未付罚息金额")
    private Integer schdActualPen;

    @ApiModelProperty(value = "当期应付未付总金额")
    private Integer schdActualAmt;

    // 未还金额字段（单位：分）
    @ApiModelProperty(value = "剩余未还本金金额")
    private Integer unpaidPrin;

    @ApiModelProperty(value = "剩余未还利息金额")
    private Integer unpaidInt;

    @ApiModelProperty(value = "剩余未还罚息金额")
    private Integer unpaidPen;

    @ApiModelProperty(value = "剩余未还总金额")
    private Integer unpaidAmt;

    /**
     * 结清时间
     */
    @ApiModelProperty(value = "实际结清日期")
    private Date paidOutTime;

    /**
     * 扣款中标识
     */
    @ApiModelProperty(value = "是否正在扣款（Y/N）")
    private String deductFlag;

    /**
     * 是否代偿
     */
    @ApiModelProperty(value = "是否由第三方代偿（Y/N）")
    private String compensated;

    /**
     * 资金方
     */
    @ApiModelProperty(value = "资金提供方编码")
    private String bank;

    /**
     * 资产编码
     */
    @ApiModelProperty(value = "资产唯一编码")
    private String assetId;

    /**
     * 应打标，应代偿应分润
     * @see cn.caijiajia.loancore.common.type.ActualLabelEnum
     */
    @ApiModelProperty(value = "应标记的标签集合（用逗号分隔）")
    private String dueLabel;

    /**
     * 实打标，实代偿实分润
     * @see cn.caijiajia.loancore.common.type.ActualLabelEnum
     */
    @ApiModelProperty(value = "实际标记的标签集合（用逗号分隔）")
    private String actualLabel;
}
