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
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryWorkOrderDetailResp implements Serializable {
    private static final long serialVersionUID = 7391174990769937040L;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("调账工单号")
    private String workOrderNo;

    @ApiModelProperty("bpm工单号")
    private String bpmNo;

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("调账状态")
    private String status;

    @ApiModelProperty("成功订单号")
    private List<String> succOrderNos;

    @ApiModelProperty("失败订单号")
    private List<String> failOrderNos;

}
