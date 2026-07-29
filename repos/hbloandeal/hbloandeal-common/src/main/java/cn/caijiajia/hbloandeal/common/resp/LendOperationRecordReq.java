package cn.caijiajia.hbloandeal.common.resp;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @ClassName LendOperationRecordReq
 * @Description 借款操作日志流水信息入参
 * @Author 郭永康
 * @Date 2023/04/03 10:18 AM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "借款操作日志返回参数")
public class LendOperationRecordReq {

    @ApiModelProperty(value = "用户编码")
    private String uid;

    @ApiModelProperty(value = "借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "开始时间-时间戳")
    private Long startTime;

    @ApiModelProperty(value = "结束时间-时间戳")
    private Long endTime;
}
