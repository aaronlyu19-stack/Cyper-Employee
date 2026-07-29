package cn.caijiajia.payment.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "分页信息")
public class PageInfoReq {

    /**
     * 当前页
     */
    @ApiModelProperty(value = "当前页", example = "1")
    private int currentPage = 1;

    /**
     * 每页数据量
     */
    @ApiModelProperty(value = "每页数据量", example = "10")
    private int pageSize = 1000;

}
