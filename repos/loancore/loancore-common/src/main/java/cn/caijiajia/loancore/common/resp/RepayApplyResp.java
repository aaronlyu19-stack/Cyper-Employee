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
 * 还款申请请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("还款申请请求对象")
@Accessors(chain = true)
public class RepayApplyResp extends BaseResp {

    /**
     * 还款流水号
     */
    @ApiModelProperty(value = "还款流水号")
    @JsonProperty
    private String repaySerialNo;

    @ApiModelProperty(value = "还款订单信息")
    @JsonProperty
    private List<RepayLockLoan> repayLockLoanList;
}
