package cn.sunline.cls.own.service.api.tfm.proto.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 还款明细
 */
@ApiModel(value = "还款锁分期明细")
public class RepayDetail {

    /**
     * 借据号
     */
    @ApiModelProperty(value = "借据号")
    @JsonProperty
    private String billNo;

    /**
     * 锁期供详情
     */
    @ApiModelProperty(value = "锁期供详情")
    @JsonProperty
    private List<String> lockTermDetails;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public List<String> getLockTermDetails() {
        return lockTermDetails;
    }

    public void setLockTermDetails(List<String> lockTermDetails) {
        this.lockTermDetails = lockTermDetails;
    }
}