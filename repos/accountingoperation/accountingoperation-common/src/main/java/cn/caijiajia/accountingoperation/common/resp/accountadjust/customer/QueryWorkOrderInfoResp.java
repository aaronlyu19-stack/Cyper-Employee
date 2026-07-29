package cn.caijiajia.accountingoperation.common.resp.accountadjust.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 客户维度调账-经办工单减免信息查询Resp
 * @author: xiajiyun
 * @createDate: 2022-11-15 7:37 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryWorkOrderInfoResp implements Serializable {

    private static final long serialVersionUID = 5644825332485914229L;
    @ApiModelProperty("总条数")
    private Long count;

    @ApiModelProperty("信息列表")
    private List<WorkOrderInfo> list;

    /**
     * 工单信息
     */
    @Data
    public static class WorkOrderInfo {

        @ApiModelProperty("bpm工单号")
        private String taskNo;

        @ApiModelProperty("uid")
        private String uid;

        @ApiModelProperty("工单调账状态")
        private String status;

        @ApiModelProperty("调整范围")
        private String adjustExceed;

        @ApiModelProperty("调整分类")
        private String adjustType;

        @ApiModelProperty("调账金额")
        private Integer adjustAmount;

        @ApiModelProperty("发起时间")
        private Date createdAt;

        @ApiModelProperty("经办人id")
        private Long handleId;
    }

}
