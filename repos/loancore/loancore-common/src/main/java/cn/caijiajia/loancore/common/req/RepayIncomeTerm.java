package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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
public class RepayIncomeTerm {

    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    @JsonProperty
    private String termId;

    /**
     * 还款模式
     */
    @ApiModelProperty("还款模式")
    @NotNull(message = "还款模式不能为空")
    @JsonProperty
    private RepaySceneEnum repaySceneEnum;
}
