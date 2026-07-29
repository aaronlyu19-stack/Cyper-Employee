package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * 分页请求基类
 *
 * @author: wuqingwu
 * @create: 2025/09/19 17:54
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
}
