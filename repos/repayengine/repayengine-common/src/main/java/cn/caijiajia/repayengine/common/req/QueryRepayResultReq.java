package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("查询repay结果请求对象")
public class QueryRepayResultReq {

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;

    @ApiModelProperty(value = "交易流水号")
    private String transSerial;

}
