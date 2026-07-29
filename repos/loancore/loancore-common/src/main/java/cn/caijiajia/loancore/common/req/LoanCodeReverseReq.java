package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * tc冲销req
 * @description: LoanCodeReverseReq
 * @author: zfl
 * @create: 2025-10-22 17:34
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanCodeReverseReq {
    /**
     * 业务流水号(放款流水号)
     */
    @ApiModelProperty(value = "业务流水号(放款流水号)")
    @NotBlank(message = "业务流水号不能为空")
    @JsonProperty
    private String bizSerial;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;


}
