package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 还款试算请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款试算请求对象")
@Accessors(chain = true)
public class RepayTrialResp extends BaseResp {

    /**
     * 还款总金额
     */
    @ApiModelProperty("还款总金额")
    @JsonProperty
    private Integer repayAmount;

    @ApiModelProperty(value = "还款试算订单信息")
    @JsonProperty
    private List<RepayTrialLoan> repayTrialLoanList;

}
