package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 分页请求基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
public class BasePageReq {

    /**
     * 分页条数
     */
    @ApiModelProperty("分页条数")
    @JsonProperty
    protected Integer pageSize = 20;
    /**
     * 页码
     */
    @ApiModelProperty("页码")
    @JsonProperty
    protected Integer pageNo = 1;
}
