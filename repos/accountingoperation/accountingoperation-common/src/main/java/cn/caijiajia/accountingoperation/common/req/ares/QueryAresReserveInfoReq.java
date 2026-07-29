package cn.caijiajia.accountingoperation.common.req.ares;

import cn.caijiajia.accountingoperation.common.req.BasePagingReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * 贷后预约信息查询请求
 *
 * @author: wuqingwu
 * @create: 2025/09/19 15:14
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAresReserveInfoReq extends BasePagingReq{

    @ApiModelProperty("用户姓名")
    private String userName;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("开始时间")
    private Date startTime;
    @ApiModelProperty("结束时间")
    private Date endTime;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("类型 0代表当前预约成功的 1代表历史数据")
    private int type;
    @ApiModelProperty("预约状态列表")
    private List<String> reserveStatus;

    @ApiModelProperty("预约单号")
    private String reserveNo;

    @ApiModelProperty(value = "内部操作员")
    private String operator;
    @ApiModelProperty(value = "外部操作员")
    @NotBlank(message = "外部操作员不能为空")
    private String extraOperator;

}
