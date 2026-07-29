package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 挂账记录修请求参数
 * @author xiayu
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("挂账记录修请求参数")
public class EditChargeUpRecordReqBO {
    /*
     * 转账日期
     * */
    @ApiModelProperty("转账日期")
    private String transDate;

    /*
     * 转账时间
     * */
    @ApiModelProperty("转账时间")
    private String transTime;

    /*
     * 转账金额
     * */
    @ApiModelProperty("转账金额")
    private Integer transAmount;

    /*
     * 摘要
     * */
    @ApiModelProperty("摘要")
    private String abstr;

    /*
     * 流水号
     * */
    @ApiModelProperty("流水号")
    private String bankSerial;
    /*
     * 付方名称
     * */
    @ApiModelProperty("付方名称")
    private String paymentName;

    /*
     * 付方账号
     * */
//    @NotBlank
//    @ApiModelProperty("付方账号")
//    private String paymentAccount;

    /*
     * 还款渠道
     * */
    @ApiModelProperty("还款渠道")
    private String channel;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("预约匹配用户信息的备注")
    private String matchRemark;

    /**
     * 预约匹配用户信息的备注类型：
     *      PHONE:手机号|UID:uid|CUSTOMER_NO:客户号
     */
    @ApiModelProperty("预约匹配用户信息的备注类型：PHONE:手机号|UID:uid|CUSTOMER_NO:客户号｜DEFAULT:初始化")
    private String matchRemarkType;

    /**
     * 数据当时记录的修改时间-页面回传
     */
    @ApiModelProperty("数据当时记录的修改时间-页面回传")
    private Date updatedAt;

    /**
     * 数据当时记录的状态-页面回传
     */
    @ApiModelProperty("数据当时记录的状态-页面回传")
    private String status;

    /**
     * 操作人uid
     */
    private String uid;

    /**
     * 请求场景
     */
    @NotNull(message = "请求场景非空")
    private ChargeUpRequestSceneEnum requestSceneEnum = ChargeUpRequestSceneEnum.OPERATION_SYSTEM;

    @ApiModelProperty("文件编号")
    private List<String> attachmentNos;

    @ApiModelProperty("操作人员")
    private String operator;

    /**
     * 工单号
     */
    private String workOrderNo;
    /**
     * 部门
     */
    private String department;
}

