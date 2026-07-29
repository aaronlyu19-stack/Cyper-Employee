package cn.caijiajia.repayengineapi.bo;


import cn.caijiajia.repayengine.common.api.req.base.BasePageReq;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 还款记录查询参数
 *
 * @author ydue
 * @date 2025/7/7
 * @description: 还款记录查询参数
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayRecordBo extends BasePageReq {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("还款申请流水号")
    private String bizSerial;

    @ApiModelProperty("还款状态")
    private List<RepayStatus> repayStatus;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

}
