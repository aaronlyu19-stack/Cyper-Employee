package cn.caijiajia.lendengine.common.req.lendmgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-04-13<br>
 * Time: 10:19<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("轮询放款摩卡查询请求参数")
public class PollOrderQueryReq {

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "用户手机号")
    private String mobile;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "开始时间")
    private String beginDate;

    @ApiModelProperty(value = "结束时间")
    private String endDate;

    @ApiModelProperty(value = "结束时间", required = true)
    private Integer startIndex;

    @ApiModelProperty(value = "结束时间", required = true)
    private Integer pageSize;
}
