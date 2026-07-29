package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 调账规则操作日志BO
 * create by fuxiaofei
 * at 2021/9/9 11:24 上午
 */
@Data
public class RepayReverseAdjustLogResp {

    @ApiModelProperty("操作日志数据")
    private List<RepayReverseAdjustLogResp.RepayReverseAdjustLogBo> data;

    @ApiModelProperty("总条数")
    private long totalCount;

    @ApiModelProperty("总页数")
    private int totalPages;

    @Data
    @ToString
    public static class RepayReverseAdjustLogBo {
        /**
         * 操作时间
         */
        @ApiModelProperty("操作时间")
        private Date operationTime;

        /**
         * 模块
         */
        @ApiModelProperty("模块")
        private String operationModule;

        /**
         * 操作类型
         */
        @ApiModelProperty("操作类型")
        private String operationType;

        /**
         * 操作人部门
         */
        @ApiModelProperty("操作人部门")
        private String operationDepartment;

        /**
         * 操作人uid
         */
        @ApiModelProperty("操作人uid")
        private String operationUid;

        /**
         * 操作人姓名
         */
        @ApiModelProperty("操作人姓名")
        private String operationUser;

        /**
         * 操作明细
         */
        @ApiModelProperty("操作明细")
        private String operationDetail;

        @ApiModelProperty("变更前")
        private String preValue;

        @ApiModelProperty("变更后")
        private String postValue;

        @ApiModelProperty("工单号")
        private String workOrderNo;

    }
}
