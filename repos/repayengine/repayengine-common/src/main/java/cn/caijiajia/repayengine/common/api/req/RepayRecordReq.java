package cn.caijiajia.repayengine.common.api.req;

import cn.caijiajia.repayengine.common.api.req.base.BasePageReq;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 还款记录查询请求对象
 *
 * @author: wuqingwu
 * @create: 2025/07/08 10:11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayRecordReq extends BasePageReq {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("还款申请流水号")
    private String bizSerial;

    @ApiModelProperty("还款状态")
    private List<RepayStatus> repayStatus;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

}
