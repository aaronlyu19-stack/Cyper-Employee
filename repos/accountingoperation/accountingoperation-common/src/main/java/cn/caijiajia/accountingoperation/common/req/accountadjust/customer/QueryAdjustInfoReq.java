package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * @description: 经办当月调整信息-查询req
 * @author: xiajiyun
 * @createDate: 2022-11-07 4:28 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAdjustInfoReq implements Serializable {

    private static final long serialVersionUID = 3435697989657915326L;
    @ApiModelProperty(value = "经办id")
    private Long handledId;

    @ApiModelProperty(value = "客户uid")
    private String uid;

    @ApiModelProperty(value = "请求类型")
    public RequestTypeEnum requestType;

}
