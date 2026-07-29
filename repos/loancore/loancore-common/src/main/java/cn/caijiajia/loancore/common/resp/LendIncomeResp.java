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
 * 借款入账响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借款入账响应对象")
@Accessors(chain = true)
public class LendIncomeResp extends BaseResp {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @JsonProperty
    private String billNo;

    /**
     * 联合贷子借据
     */
    @ApiModelProperty("联合贷子借据")
    @JsonProperty
    private List<JointSubLoan> jointSubLoans;
    /**
     * 放款流水号
     */
    @ApiModelProperty("放款流水号")
    @JsonProperty
    private String extBizOrderId;
    /**
     * 放款状态
     */
    @ApiModelProperty("放款状态")
    @JsonProperty
    private String lendStatus;
}
