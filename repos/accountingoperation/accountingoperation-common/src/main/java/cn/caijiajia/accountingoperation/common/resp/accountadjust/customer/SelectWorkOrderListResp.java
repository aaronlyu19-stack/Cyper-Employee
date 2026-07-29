package cn.caijiajia.accountingoperation.common.resp.accountadjust.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 客户维度调账-查询经办减免工单流水Resp
 * @author: xiajiyun
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SelectWorkOrderListResp implements Serializable {

    private static final long serialVersionUID = 7954634243665378539L;

    @ApiModelProperty("信息列表")
    private List<WorkOrderList> list;

    /**
     * 工单信息
     */
    @Data
    public static class WorkOrderList {

        @ApiModelProperty("AO工单号")
        private String workOrderNo;

        @ApiModelProperty("bpm工单号")
        private String taskNo;

        @ApiModelProperty("uid")
        private String uid;

        @ApiModelProperty("调整范围")
        private String adjustExceed;

        @ApiModelProperty("调整分类")
        private String adjustType;

        @ApiModelProperty("调账金额")
        private Integer adjustAmount;

        @ApiModelProperty("经办人id")
        private Long handleId;

        @ApiModelProperty("可减免客户数量")
        private Integer canAdjustNum;

        @ApiModelProperty("已减免客户数量")
        private Integer paidAdjustNum;

        @ApiModelProperty("剩余减免客户数量")
        private Integer unpaidAdjustNum;

        @ApiModelProperty("额度使用率")
        private Integer adjustAmountRate;

        @ApiModelProperty("可减免额度")
        private Integer canAdjustAmount;

        @ApiModelProperty("使用中额度")
        private Integer usedAdjustAmount;

        @ApiModelProperty("已使用额度")
        private Integer paidAdjustAmount;

        @ApiModelProperty("剩余可用额度")
        private Integer availableAdjustAmount;

        @ApiModelProperty("订单最高可调减金额汇总")
        private Integer orderMaxAdjustAmount;

        @ApiModelProperty("贷后输出推荐金额比例")
        private Integer riskAmountRate;

        @ApiModelProperty("客户最高可减免金额")
        private Integer uidMaxAdjustAmount;

        @ApiModelProperty("贷后输出对应调整范围的金额(uid维度)")
        private Integer riskExceedAmount;

        @ApiModelProperty("本次调账总金额")
        private Integer currentAdjustAmount;

        @ApiModelProperty("本次调账成功金额")
        private Integer successAdjustAmount;

        @ApiModelProperty("调账方向 UP或DOWN")
        private String adjustDirection;

        @ApiModelProperty("工单调账状态")
        private String status;

        @ApiModelProperty("发起时间")
        private Date createdAt;

        @ApiModelProperty("修改时间")
        private Date updatedAt;
    }

}
