package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 还款入账扣款单明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
@ApiModel("扣款单")
public class DeductDetail {

    /**
     * 扣款流水号
     */
    @ApiModelProperty(value = "扣款流水号")
    @NotBlank(message = "扣款流水号不能为空")
    @JsonProperty
    private String deductBizSerialNo;
    /**
     * 扣款渠道
     */
    @ApiModelProperty(value = "扣款渠道")
    @NotBlank(message = "扣款渠道不能为空")
    @JsonProperty
    private String deductChannel;
    /**
     * 扣款金额
     */
    @ApiModelProperty(value = "扣款金额")
    @NotBlank(message = "扣款金额不能为空")
    @JsonProperty
    private Integer deductAmount;
    /**
     * 扣款顺序
     */
    @ApiModelProperty(value = "扣款顺序")
    @NotNull(message = "扣款顺序不能为空")
    @JsonProperty
    private Integer order;
}
