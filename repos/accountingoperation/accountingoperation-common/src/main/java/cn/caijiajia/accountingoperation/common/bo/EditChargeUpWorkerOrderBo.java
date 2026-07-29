package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 挂帐工单业务对象
 * @author xiayu
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class EditChargeUpWorkerOrderBo {

    /**
     * 工单号
     */
    private String workOrderNo;

    /**
     * 任务号
     */
    private String taskNo;

    /**
     * 请求场景
     */
    private ChargeUpRequestSceneEnum requestSceneEnum;

    @ApiModelProperty("流水号")
    private String bankSerial;

    @ApiModelProperty("转账日期")
    private String transDate;

    @ApiModelProperty("转账时间")
    private String transTime;

    @ApiModelProperty("挂账日期")
    private String chargeUpDate;

    @ApiModelProperty("付方名称")
    private String paymentName;

    @ApiModelProperty("付方账号")
    private String paymentAccount;

    @ApiModelProperty("转账金额")
    private Integer transAmount;

    @ApiModelProperty("溢缴款")
    private Integer overflowAmount;

    @ApiModelProperty("还款渠道")
    private String repayChannel;

    @ApiModelProperty("预约匹配用户信息的备注")
    private String newMatchRemark;

    @ApiModelProperty("预约匹配用户信息的备注类型：PHONE:手机号|UID:uid|CUSTOMER_NO:客户号｜DEFAULT:初始化")
    private String newMatchRemarkType;

    @ApiModelProperty("预约匹配用户信息的备注")
    private String matchRemark;

    @ApiModelProperty("预约匹配用户信息的备注类型：PHONE:手机号|UID:uid|CUSTOMER_NO:客户号｜DEFAULT:初始化")
    private String matchRemarkType;

    /**
     * 操作人uid
     */
    private String newRepayUid;

    /**
     * 操作人uid
     */
    private String repayUid;

    /**
     * 操作人name
     */
    private String newRepayName;

    /**
     * 之前操作人name
     */
    private String repayName;


    @ApiModelProperty("文件编号")
    private List<String> attachmentNos;

    @ApiModelProperty("操作人员")
    private String operator;

    /**
     * 摘要
     */
    private String abstr;

    /**
     * 修改次数
     */
    private long updateCount;

    /**
     * 入账金额
     */
    private Integer enterAmount;

    /**
     * 是否需要bpm审批
     */
    private boolean needBpmAudit;
}

