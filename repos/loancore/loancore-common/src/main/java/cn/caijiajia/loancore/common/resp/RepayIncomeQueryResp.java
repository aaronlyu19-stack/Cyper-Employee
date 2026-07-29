package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款入账明细查询响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款入账明细查询响应对象")
@Accessors(chain = true)
public class RepayIncomeQueryResp extends BaseResp {


    @ApiModelProperty(value = "还款入账明细-扣款单维度", position = 6)
    @JsonProperty
    private Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap;

    @ApiModelProperty(value = "还款入账明细-汇总", position = 6)
    private List<RepayIncomeLoanDetail> repayIncomeLoanDetails;

}
