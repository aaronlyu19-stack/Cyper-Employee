package cn.caijiajia.repayfront.common.req.paging;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
public class RFBasePagingReq {

    @ApiModelProperty("当前页码，从1开始")
    private Integer pageNum = 1;

    @ApiModelProperty("每页的记录数")
    private Integer pageSize = 10;
}
