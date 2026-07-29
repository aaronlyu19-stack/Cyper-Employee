package cn.sunline.feignclient.model.tfm.repay;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * <pre>
 * 还款锁分期详情
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "还款锁分期详情")
public class LockTermDetails {

    /**
     * 锁分期详情
     */
    @ApiModelProperty(value = "还款锁分期详情")
    @JsonProperty
    private List<String> loanTermDetails;

    public List<String> getLoanTermDetails() {
        return loanTermDetails;
    }

    public void setLoanTermDetails(List<String> loanTermDetails) {
        this.loanTermDetails = loanTermDetails;
    }
}
