package cn.caijiajia.repayengine.common.req.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;


/**
 * 分页查询基础请求，统一承载页码、页大小、查询时间范围和排序参数。
 *
 * @author liMingLiang
 * @date 2019-04-14
 */
@Getter
@Setter
public class BasePagingReq {

    @ApiModelProperty("当前页码，从1开始")
    @NotNull(message = "pageNum 不能为空")
    private Integer pageNum;

    @ApiModelProperty("每页的记录数")
    @NotNull(message = "pageSize 不能为空")
    private Integer pageSize;

    @ApiModelProperty("查询时间范围起始")
    private Date timeStart;

    @ApiModelProperty("查询时间范围截止")
    private Date timeEnd;

    @Deprecated
    @ApiModelProperty("排序规则,默认DESC")
    private Order order;

    @Deprecated
    @ApiModelProperty("排序参数,需和接口提供方确认,可不传,但不可私自传参,默认create_at")
    private String orderParam = "create_at";

    /**
     * 查询结果排序方向。
     */
    public enum Order {
        /**
         * order
         */
        ASC,
        DESC
    }
}
