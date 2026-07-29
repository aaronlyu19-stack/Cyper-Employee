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
 * 还款解锁请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款解锁请求对象")
@Accessors(chain = true)
public class RepayClearReq {

    /**
     * 还款流水号
     */
    @ApiModelProperty("还款流水号")
    @NotBlank(message = "还款流水号不能为空")
    @JsonProperty
    private String repaySerialNo;
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    @NotBlank(message = "用户ID不能为空")
    @JsonProperty
    private String uid;

}
