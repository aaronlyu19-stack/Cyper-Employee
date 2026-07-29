package cn.sunline.cls.own.service.api.tfm.proto.v2;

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
    private String loanTermDetails;

    public String getLoanTermDetails() {
        return loanTermDetails;
    }

    public void setLoanTermDetails(String loanTermDetails) {
        this.loanTermDetails = loanTermDetails;
    }
}
