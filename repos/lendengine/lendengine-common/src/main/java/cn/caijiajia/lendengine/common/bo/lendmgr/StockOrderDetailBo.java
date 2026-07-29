package cn.caijiajia.lendengine.common.bo.lendmgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * Name: cn.caijiajia.lendengine.common.bo.lendmgr<br>
 * Date: 2020-04-14<br>
 * Time: 14:42<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("积压订单详情")
public class StockOrderDetailBo {

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "金额")
    private Long amountFormat;

    @ApiModelProperty(value = "格式化金额")
    private String amount;

    @ApiModelProperty(value = "积压系统")
    private String stockAt;

    @ApiModelProperty(value = "放款机构")
    private String bank;

    @ApiModelProperty(value = "放款机构中文名称")
    private String bankName;

    @ApiModelProperty(value = "创建时间")
    private Timestamp createdAt;

    @ApiModelProperty(value = "格式化后创建时间")
    private String createdDate;

    @ApiModelProperty(value = "更新时间")
    private Timestamp updatedAt;

    @ApiModelProperty(value = "格式化后更新时间")
    private String updatedDate;
}
