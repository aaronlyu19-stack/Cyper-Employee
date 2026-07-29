package cn.caijiajia.lendengine.common.req.lendmgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-04-13<br>
 * Time: 10:51<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("积压订单详情摩卡查询请求参数")
public class StockOrderDetailQueryReq {

    @ApiModelProperty(value = "放款机构")
    private List<String> banks;

    @ApiModelProperty(value = "积压系统")
    private List<String> stockAts;

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "开始时间")
    private String beginDate;

    @ApiModelProperty(value = "结束时间")
    private String endDate;

    @ApiModelProperty(value = "页数")
    private Integer startIndex;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;
}
