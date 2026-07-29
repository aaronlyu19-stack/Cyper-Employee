package cn.caijiajia.payment.common.req.paging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
public class BasePagingReq {

    @ApiModelProperty("当前页码，从1开始")
    @NotNull(message = "pageNum 不能为空")
    @Range(min = 1,message = "pageNum 不能小于1")
    private Integer pageNum = 1;

    @ApiModelProperty("每页的记录数")
    @NotNull(message = "pageSize 不能为空")
    @Range(min = 1,message = "pageSize 不能小于1")
    private Integer pageSize = 10;

}
