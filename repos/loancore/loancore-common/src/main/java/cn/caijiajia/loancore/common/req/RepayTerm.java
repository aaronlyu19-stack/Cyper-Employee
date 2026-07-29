package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 还款分期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款分期")
@Accessors(chain = true)
public class RepayTerm {

    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    @JsonProperty
    private String termId;
}
