package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ManualDeductionBatchQueryInfoResp {

    @ApiModelProperty("总条数")
    private long totalCount;

    @ApiModelProperty("总页数")
    private int totalPages;

    private List<ManualDeductionBatchQueryInfoBo> manualDeductionBatchQueryInfoBo;

    @Data
    public static class ManualDeductionBatchQueryInfoBo{
        @ApiModelProperty("批扣批次号")
        private String bizSerial;

        @ApiModelProperty("批扣日期")
        private Date bizDate;

        @ApiModelProperty("批扣发起人")
        private String operatorId;

        @ApiModelProperty("订单信息")
        private List<OrderInfo> orderInfo;
    }

    @Data
    public static class OrderInfo{

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("扣款状态描述")
        private String statusDesc;

        @ApiModelProperty("提交状态")
        private String handleStatus;

        @ApiModelProperty("创建时间")
        private Date createdAt;

        @ApiModelProperty("更新时间")
        private Date updatedAt;
    }
}
