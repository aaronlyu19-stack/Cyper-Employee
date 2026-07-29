package cn.sunline.cls.base.facility.trial;

import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 撤销入账分期明细
 * @Date:Create：in 2020/4/24 17:01
 */
@ApiModel(value="撤销入账分期明细")
public class IncomePlanRevokeTrial {

    /**
     * 期供流水号
     */
	@ApiModelProperty(value="期供流水号")
    @JsonProperty
    @NotBlank(message = "期供流水号不能为空")
    private String termId;

    /**
     * 账期
     */
	@ApiModelProperty(value="账期")
    @JsonProperty
    private String stmtNo;

    /**
     * 余额成分入账分期明细
     */
	@ApiModelProperty(value="余额成分入账分期明细")
    @JsonProperty
    @Valid
    @NotNull(message = "余额成分入账分期明细不能为空")
    private Map<String,AdjustAmountInfoBo> adjustAmountInfoMap;

    /**
     * 余额子成分入账分期明细
     * @see ShuHeBucketConstants
     */
    @ApiModelProperty("余额子成分入账分期明细")
    @JsonProperty
    @Valid
    private Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap;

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

    public Map<String, AdjustAmountInfoBo> getAdjustAmountInfoMap() {
        return adjustAmountInfoMap;
    }

    public void setAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> adjustAmountInfoMap) {
        this.adjustAmountInfoMap = adjustAmountInfoMap;
    }

    public Map<String, AdjustAmountInfoBo> getSubAdjustAmountInfoMap() {
        return subAdjustAmountInfoMap;
    }

    public void setSubAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> subAdjustAmountInfoMap) {
        this.subAdjustAmountInfoMap = subAdjustAmountInfoMap;
    }
}
