package cn.caijiajia.payment.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * CBS联行号查询请求
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsQueryRequest {

    /**
     * 查询起始ID，返回结果不包含该ID
     * 首次查询传0
     */
    @ApiModelProperty(value = "查询起始ID", required = true, example = "0")
    @NotNull(message = "lastId不能为空")
    private Long lastId = 0L;

    /**
     * 本次希望获取的条数
     * 小于0按0处理，不传默认1000，大于10000按10000处理
     */
    @ApiModelProperty(value = "查询条数", required = true, example = "1000")
    @NotNull(message = "limit不能为空")
    private Integer limit = 1000;

    /**
     * 更新时间起始过滤条件，可空
     * 不为空时，只返回updated_at >= beginUpdatedAt的数据
     */
    @ApiModelProperty(value = "更新时间起始过滤", required = false)
    private Date beginUpdatedAt;

    /**
     * 逻辑删除标记过滤，可空
     * 不为空时，按传入值过滤（0-正常/1-已删除）
     * 为空时，不过滤，返回全部数据
     */
    @ApiModelProperty(value = "逻辑删除标记过滤：0-正常/1-已删除，不传则不过滤返回全部", required = false)
    private Integer isDeleted;
}
