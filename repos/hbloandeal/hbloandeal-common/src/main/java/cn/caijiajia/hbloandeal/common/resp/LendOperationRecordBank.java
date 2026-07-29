package cn.caijiajia.hbloandeal.common.resp;


import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @ClassName LendOperationRecordBank
 * @Description 借款轮询资方信息
 * @Author 郭永康
 * @Date 2023/04/06 2:46 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "借款操作日志返回参数")
public class LendOperationRecordBank {

    @ApiModelProperty(value = "资金包")
    private String assetBank;

    @ApiModelProperty(value = "资产包")
    private String assetProductId;

    @ApiModelProperty(value = "放款状态")
    private String lendStatus;

    @ApiModelProperty(value = "创建时间")
    private String createdAtStr;

    @ApiModelProperty(value = "修改时间")
    private String updatedAtStr;

    @ApiModelProperty(value = "借款流水")
    private String bizSerial;

    @ApiModelProperty(value = "业务类型")
    private BizTypeCode bizType;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

}
