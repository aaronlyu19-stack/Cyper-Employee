package cn.sunline.feignclient.model.tfc;

import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @Author: Qin Ling
 * @Description: 入账分期明细
 * @Date:Create：in 2020/4/24 17:01
 */
public class IncomePlanTrialFeign {

    /**
     * 期供流水号
     */
    @JsonProperty
    @NotBlank(message = "期供流水号不能为空")
    private String termId;

    /**
     * 分期号
     */
    @JsonProperty
    private String termNo;

    /**
     * 账期
     */
    @JsonProperty
    private String stmtNo;

    /**
     * 订单应还总金额（应还)
     */
    @JsonProperty
    @NotNull(message = "订单应还总金额（应还）不能为空")
    private Integer amount;

    /**
     * 剩余应还金额
     */
    @JsonProperty
    @NotNull(message = "剩余应还金额不能为空")
    private Integer leftAmount;

    /**
     * 订单总还款金额（实际）
     */
    @JsonProperty
    @NotNull(message = "订单总还款金额（实际）不能为空")
    private Integer repayAmount;

    /**
     * 分期还款方式
     * @see cn.caijiajia.feecalculator.common.constant.RepaySceneEnum
     */
    @JsonProperty
    private String repayScene;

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

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getLeftAmount() {
        return leftAmount;
    }

    public void setLeftAmount(Integer leftAmount) {
        this.leftAmount = leftAmount;
    }

    public Integer getRepayAmount() {
        return repayAmount;
    }

    public void setRepayAmount(Integer repayAmount) {
        this.repayAmount = repayAmount;
    }

    public Map<String, AdjustAmountInfoBoFeign> getAdjustAmountInfoMap() {
        return adjustAmountInfoMap;
    }

    public void setAdjustAmountInfoMap(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        this.adjustAmountInfoMap = adjustAmountInfoMap;
    }

    public String getTermNo() {
        return termNo;
    }

    public void setTermNo(String termNo) {
        this.termNo = termNo;
    }

    public String getRepayScene() {
        return repayScene;
    }

    public void setRepayScene(String repayScene) {
        this.repayScene = repayScene;
    }

    public Map<String, AdjustAmountInfoBoFeign> getSubAdjustAmountInfoMap() {
        return subAdjustAmountInfoMap;
    }

    public void setSubAdjustAmountInfoMap(Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap) {
        this.subAdjustAmountInfoMap = subAdjustAmountInfoMap;
    }
}
