package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("还款结果查询请求")
public class RepayResultQueryRequest {

    /**
     * 业务流水号
     */
    @NotBlank(message = "业务流水号")
    @ApiModelProperty("业务流水号")
    private String bizSerial;

}
