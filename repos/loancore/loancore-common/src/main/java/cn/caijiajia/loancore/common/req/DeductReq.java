package cn.caijiajia.loancore.common.req;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 扣款请求信息
 */
@Getter
@Setter
@ApiModel("扣款请求信息")
@Accessors(chain = true)
public class DeductReq {
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotBlank(message = "用户id不能为空")
    @JsonProperty
    private String uid;

    /**
     * 扣款信息
     */
    @ApiModelProperty("扣款信息")
    @NotEmpty(message = "扣款信息")
    @Valid
    private List<DeductInfo> deductInfoList;
}
