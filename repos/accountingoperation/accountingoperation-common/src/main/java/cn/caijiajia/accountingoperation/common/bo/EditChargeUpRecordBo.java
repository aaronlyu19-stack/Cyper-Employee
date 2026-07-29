package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Date 2019/2/14
 * @Time 下午2:20
 * @Author LiLongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor

public class EditChargeUpRecordBo {
    /*
     * 转账日期(年月日时分秒)
     * */
    private String transDate;

    /*
     * 转账金额
     * */
    private Integer transAmount;

    /*
     * 摘要
     * */
    private String abstr;

    /*
     * 流水号
     * */
    private String bankSerial;
    /*
     * 付方名称
     * */
    private String paymentName;

    /*
     * 付方账号
     * */
    private String paymentAccount;

    /*
     * 还款渠道
     * */
    private String channel;

    /*
     * 更改前转账日期(年月日时分秒)
     * */
    private String beforeTransDate;

    /*
     * 更改前转账金额
     * */
    private Integer beforeTransAmount;

    /*
     * 更改前摘要
     * */
    private String beforeAbstr;

    /*
     * 更改前付方名称
     * */
    private String beforePaymentName;

    /*
     * 更改前付方账号
     * */
    private String beforePaymentAccount;

    /*
     * 更改前还款渠道
     * */
    private String beforeChannel;

    /**
     * 备注
     */
    private String remark;

    /**
     * 更改前备注
     */
    private String beforeRemark;


    private String beforeMatchRemark;

    private String matchRemark;

    /**
     * 预约匹配用户信息的备注类型：
     *      PHONE:手机号|UID:uid|CUSTOMER_NO:客户号
     */
    private String matchRemarkType;

    /**
     * 数据当时记录的修改时间
     */
    private Date whereUpdatedAt;

    /**
     * 数据当时记录的状态
     */
    private String whereStatus;

    /**
     * 请求场景
     */
    private ChargeUpRequestSceneEnum requestSceneEnum;

    private String preUid;


    /**
     * 工单号
     */
    private String workOrderNo;
    /**
     * 组织部门
     */
    private String department;

    @ApiModelProperty("操作人员")
    private String operator;

}

