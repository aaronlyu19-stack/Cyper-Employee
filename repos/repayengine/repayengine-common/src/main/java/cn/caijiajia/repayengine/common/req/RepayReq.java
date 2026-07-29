package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("repay请求对象")
public class RepayReq {

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;

    @ApiModelProperty(value = "交易流水号")
    private String transSerial;

    @ApiModelProperty(value = "还款金额")
    private Integer repayAmount;

    @ApiModelProperty(value = "还款时间")
    private Date repayTime;

    @ApiModelProperty(value = "还款渠道")
    private String paychannel;


}
