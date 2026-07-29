package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * date 2019/6/10
 * time 下午2:01
 *
 * @author lilongsheng
 */

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountAdjustBo {

    /**
     * 调账工单表信息
     */
    public AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo;

    /**
     * 算费变化表信息
     */
    public List<AccountAdjustFeeAccountInfo> accountAdjustFeeAccountInfos;

    /**
     * 调账记录信息
     */
    public List<AccountAdjustTransLogInfo> accountAdjustTransLogInfos;

    /**
     * 外部确认场景
     */
    public ConfirmScenceEnum confirmScenceEnum;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 工单任务ID
     */
    private String taskId;

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 工单类型
     */
    private WorkOrderTypeEnum workOrderType;

    /**
     * 静态html页面
     */
    private String description;

    /**
     * 调整本金
     */
    private Integer principal;

    /**
     * 调整手续费
     */
    private Integer fee;

    /**
     * 调整滞纳金
     */
    private Integer lateFee;

    /**
     * 调整罚息
     */
    private Integer interest;
    /**
     * 调整提前结清手续费
     */
    private Integer earlySettle;

    /**
     * 调整前本金
     */
    private Integer rawPrincipal;

    /**
     * 调整前手续费
     */
    private Integer rawFee;

    /**
     * 调整前滞纳金
     */
    private Integer rawLateFee;

    /**
     * 调整前罚息
     */
    private Integer rawInterest;

    /**
     * 调整担保费
     */
    private Integer warrantyFee;

    /**
     * 调整前担保费
     */
    private Integer rawWarrantyFee;
    /**
     * 调整前提前结清手续费
     */
    private Integer rawEarlySettle;

    /**
     * 订单信息(一个订单号)
     */
    private OrdersInfo ordersInfo;


    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AccountAdjustWorkOrderInfo {
        /**
         * 工单号（工单系统生成返回）
         */
        private String workOrderNo;

        /**
         * 业务流水号
         */
        private String bizSerial;

        /**
         * 任务号（系统AO生成）
         */
        private String taskNo;

        /**
         * 调整原因
         */
        private String reason;

        /**
         * 发单原因
         */
        private String orderReason;

        /**
         * 订单号
         */
        private String stageOrderNo;

        /**
         * 分期号
         */
        private String stagePlanNo;

        /**
         * 发单人
         */
        private String operator;

        /**
         * 发单日期
         */
        private Date operatorDate;

        /**
         * 最近审核人
         */
        private String auditor;

        /**
         * 最近审核日期
         */
        private Date auditorDate;

        /**
         * 踢退原因
         */
        private String rejectReason;

        /**
         * 调整工单状态
         */
        private WorkOrderStatusEnum workOrderStatusEnum;

        /**
         * 调账备注信息
         */
        private String message;

        /**
         * 扩展信息
         * 存放用户信息
         */
        private String extend;

        /**
         * 调整本金变化量
         */
        private Integer principal;

        /**
         * 调整手续费变化量
         */
        private Integer fee;

        /**
         * 调整滞纳金变化量
         */
        private Integer lateFee;

        /**
         * 调整罚息变化量
         */
        private Integer interest;

        /**
         * 调整担保费变化量
         */
        private Integer warrantyFee;
        /**
         * 调整资产管理咨询费变化量
         */
        private Integer amcFee;
        /**
         * 调整提前结清手续费变化量
         */
        private Integer earlySettle;

        /**
         * 调整前本金总和
         */
        private Integer rawPrincipal;

        /**
         * 调整手续费总和
         */
        private Integer rawFee;

        /**
         * 调整前滞纳金总和
         */
        private Integer rawLateFee;

        /**
         * 调整前罚息总和
         */
        private Integer rawInterest;

        /**
         * 调整前担保费总和
         */
        private Integer rawWarrantyFee;

        /**
         * 调整前资产管理咨询费总和
         */
        private Integer rawAmcFee;
        /**
         * 调整前提前结清手续费总和
         */
        private Integer rawEarlySettle;

        /**
         * 调账方向 UP或DOWN
         */
        private String adjustDirection;

        /**
         * UID逾期天数
         */
        private Integer overdueDays;

        /**
         * 约定期内（天）未还款自动调增
         */
        private Integer expireDayAutoAdjust;

        /**
         * 调账维度：LONGITUDINAL-订单维度，TRANSVERSE-分期维度
         */
        private String adjustDimension;

        /**
         * 调账来源，ADJUST_WORK-账务调整工单，OFFINE_REAPY-预约线下还款调账，AUTO_UP-系统自动调增
         */
        private String adjustSource;

        /**
         * 系统来源,O-O系统，R-贷后系统
         */
        private String systemSource;

        private String uid;

        /**
         * 实际操作人
         */
        private String realOperator;

        /**
         * 业务类型
         */
        private String busiType;

        /**
         * 业务扩展字段
         */
        private String busiExtend;

    }

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AccountAdjustFeeAccountInfo {

        /**
         * UID
         */
        private String uid;

        /**
         * 账户号
         */
        private String accountNo;

        /**
         * 按订单调整：订单号
         */
        private String stageOrderNo;

        /**
         * 按分期调整：分期号
         */
        private String stagePlanNo;

        /**
         * 资方名称
         */
        private String bankName;

        /**
         * 调整本金变化量
         */
        private Integer principal;

        /**
         * 调整手续费变化量
         */
        private Integer fee;

        /**
         * 调整滞纳金变化量
         */
        private Integer lateFee;

        /**
         * 调整罚息变化量
         */
        private Integer interest;

        /**
         * 调整担保费变化量
         */
        private Integer warrantyFee;

        /**
         * 资产咨询管理费
         */
        private Integer amcFee;
        /**
         * 调整提前结清手续费变化量
         */
        private Integer earlySettle;

        /**
         * 扩展信息
         */
        private String extend;
    }

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AccountAdjustTransLogInfo {

        /**
         * 工单号（工单系统生成返回）
         */
        private String workOrderNo;

        /**
         * UID
         */
        private String uid;

        /**
         * 账户号
         */
        private String accountNo;

        /**
         * 按订单调整：订单号
         */
        private String stageOrderNo;

        /**
         * 按分期调整：分期号
         */
        private String stagePlanNo;

        /**
         * 手续费方向
         * AccountAdjustOrderDirectionEnum
         * UP
         * DOWN
         */
        private String feeDirection;

        /**
         * 罚息方向
         */
        private String interestDirection;

        /**
         * 滞纳金方向
         */
        private String lateFeeDirection;

        /**
         * 本金方向
         */
        private String principalDirection;

        /**
         * 担保费方向
         */
        private String warrantyFeeDirection;

        /**
         * 资产管理咨询费方向
         */
        private String amcFeeDirection;


        /**
         * 调整分期状态
         */
        private WorkOrderLockEnum workOrderLockEnum;

        /**
         * 调整本金
         */
        private Integer principal;

        /**
         * 调整手续费
         */
        private Integer fee;

        /**
         * 调整滞纳金
         */
        private Integer lateFee;

        /**
         * 调整罚息
         */
        private Integer interest;
        /**
         * 调整提前结清手续费
         */
        private Integer earlySettle;

        /**
         * 调整前本金
         */
        private Integer rawPrincipal;

        /**
         * 调整前手续费
         */
        private Integer rawFee;

        /**
         * 调整前滞纳金
         */
        private Integer rawLateFee;

        /**
         * 调整前罚息
         */
        private Integer rawInterest;

        /**
         * 调整担保费
         */
        private Integer warrantyFee;

        /**
         * 调整前担保费
         */
        private Integer rawWarrantyFee;

        /**
         * 调整资产管理咨询费
         */
        private Integer amcFee;

        /**
         * 调整前资产管理咨询费
         */
        private Integer rawAmcFee;
        /**
         * 调整前提前结清手续费
         */
        private Integer rawEarlySettle;


        /**
         * 已调减手续费
         */
        private Integer downFee;

        /**
         * 已调减滞纳金
         */
        private Integer downLateFee;

        /**
         * 已调减罚息
         */
        private Integer downInterest;

        /**
         * 已调减保费
         */
        private Integer downWarrantyFee;
        /**
         * 已调资产管理咨询费
         */
        private Integer downAmcFee;
        /**
         * 已调减提前结清手续费
         */
        private Integer downEarlySettle;

        /**
         * 扩展字段
         */
        private String extend;

        /**
         * 分期逾期天数
         */
        private Integer stageOverdueDays;

    }
}
