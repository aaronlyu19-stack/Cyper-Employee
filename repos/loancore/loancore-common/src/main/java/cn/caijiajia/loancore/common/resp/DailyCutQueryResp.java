package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 日切状态查询响应
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@ApiModel("日切状态查询响应")
@Accessors(chain = true)
public class DailyCutQueryResp extends BaseResp{
    /**
     * 依赖就绪状态（仅当code=0时有效）：
     * - 0：未就绪（DataPhin需等待或触发告警）；
     * - 1：已就绪（DataPhin可执行后续任务）
     */
    @ApiModelProperty("依赖就绪状态")
    @JsonProperty
    private int data;
}
