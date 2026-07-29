package cn.sunline.feignclient.model.tfc;

import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.feignclient.model.tnq.AdjustAmountInfoBoFeign;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 撤销入账分期明细
 * @Date:Create：in 2020/4/24 17:01
 */
public class IncomePlanRevokeTrialFeign {

    /**
     * 期供流水号
     */
    @JsonProperty
    @NotBlank(message = "期供流水号不能为空")
    private String termId;

    /**
     * 账期
     */
    @JsonProperty
    private String stmtNo;

    /**
     * 余额成分入账分期明细
     */
    @JsonProperty
    @Valid
    @NotNull(message = "余额成分入账分期明细不能为空")
    private Map<String,AdjustAmountInfoBoFeign> adjustAmountInfoMap;

    /**
     * 余额子成分入账分期明细
     * @see ShuHeBucketConstants
     */
    @ApiModelProperty("余额子成分入账分期明细")
    @JsonProperty
    @Valid
    private Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap;

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    public Map<String, AdjustAmountInfoBoFeign> getAdjustAmountInfoMap() {
        return adjustAmountInfoMap;
    }

    public void setAdjustAmountInfoMap(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        this.adjustAmountInfoMap = adjustAmountInfoMap;
    }

    public Map<String, AdjustAmountInfoBoFeign> getSubAdjustAmountInfoMap() {
        return subAdjustAmountInfoMap;
    }

    public void setSubAdjustAmountInfoMap(Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap) {
        this.subAdjustAmountInfoMap = subAdjustAmountInfoMap;
    }
}
