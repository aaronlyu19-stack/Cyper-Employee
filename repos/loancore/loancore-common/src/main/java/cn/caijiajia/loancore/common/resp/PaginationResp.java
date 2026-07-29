package cn.caijiajia.loancore.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 分页查询通用响应
 * @param <T> 请求体
 * @author zfl
 * @date 2025/3/21 10:38
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaginationResp<T> {

    @ApiModelProperty("当前页")
    private Integer currentPage;

    @ApiModelProperty("每页记录数")
    private Integer pageSize;

    @ApiModelProperty("总记录数")
    private Long total;

    @ApiModelProperty("总页数")
    private Integer pages;

    @ApiModelProperty("分页数据")
    private List<T> data;

}