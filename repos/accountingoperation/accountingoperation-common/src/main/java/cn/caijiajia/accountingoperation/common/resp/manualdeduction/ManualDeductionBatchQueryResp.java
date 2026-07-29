package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

@Data
@ApiModel("批量人工扣款查询响应")
public class ManualDeductionBatchQueryResp {
    @ApiModelProperty("批扣批次号")
    private String bizSerial;

    @ApiModelProperty("批扣日期")
    private Date bizDate;

    @ApiModelProperty("批扣发起人")
    private String operatorId;

    @ApiModelProperty("统计信息")
    private StatisticInfo statisticInfo;

    @Data
    public static class StatisticInfo{

        @ApiModelProperty("未提交数")
        private Integer unSubmitNum;

        @ApiModelProperty("成功数")
        private Integer successNum;

        @ApiModelProperty("失败数")
        private Integer failureNum;
    }
}
