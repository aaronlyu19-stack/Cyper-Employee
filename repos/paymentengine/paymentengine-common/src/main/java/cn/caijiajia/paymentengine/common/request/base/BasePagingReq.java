package cn.caijiajia.paymentengine.common.request.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 10:11
 */
@Getter
@Setter
public class BasePagingReq {

    @ApiModelProperty("当前页码，从1开始")
    @NotNull(message = "pageNum 不能为空")
    private Integer pageNum = 1;

    @ApiModelProperty("每页的记录数")
    @NotNull(message = "pageSize 不能为空")
    private Integer pageSize = 10;

    @ApiModelProperty("查询时间范围起始 yyyy-MM-dd HH:mm:ss")
    private String startDatetime;

    @ApiModelProperty("查询时间范围截止 yyyy-MM-dd HH:mm:ss")
    private String endDatetime;
}
