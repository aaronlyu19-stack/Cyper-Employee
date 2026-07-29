package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * @description: 工单信息查询
 * @author: xiajiyun
 * @createDate: 2022-11-15 7:34 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryWorkOrderDetailReq implements Serializable {
    private static final long serialVersionUID = 243679412960310589L;

    @ApiModelProperty("工单号")
    private String workOrderNo;
    @ApiModelProperty("业务流水号")
    private String bizSerial;

}
