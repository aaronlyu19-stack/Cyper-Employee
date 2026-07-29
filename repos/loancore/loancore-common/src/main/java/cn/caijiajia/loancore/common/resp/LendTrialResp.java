package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借款试算请求对象")
@Accessors(chain = true)
public class LendTrialResp extends BaseResp {

    @ApiModelProperty(value = "试算订单信息")
    @JsonProperty
    private LoanTrial loan;

}
