package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author liMingLiang
 * @date 2018/11/9
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款申请结果查询，入参两参数只需传一个即可")
public class RepayApplyResultReq {

    @ApiModelProperty("提交流⽔号「还款申请传入」")
    private String bizSerial;

    @ApiModelProperty("流水号「repayEngine生成」")
    private String repayApplyNo;
}
