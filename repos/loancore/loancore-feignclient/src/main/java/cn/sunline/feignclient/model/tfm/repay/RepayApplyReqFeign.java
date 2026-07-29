package cn.sunline.feignclient.model.tfm.repay;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import cn.sunline.cls.param.enums.DeductType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <pre>
 * 还款锁分期请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "还款锁分期请求体")
public class RepayApplyReqFeign extends LockReqInfo {
    private static final long serialVersionUID = 1L;

    /**
     * 用户Id
     */
    @ApiModelProperty(value = "用户Id")
    @NotBlank(message = "用户Id不能为空")
    @JsonProperty
    private String uid;

    /**
     * 还款流水号（原订单编号）
     */
    @ApiModelProperty(value = "还款流水号（原订单编号）")
    @NotBlank(message = "还款流水号不能为空")
    @JsonProperty
    private String origExtBizOrderId;

    /**
     * 还款金额
     */
    @ApiModelProperty(value = "还款金额")
    @NotNull(message = "还款金额不能为空")
    @JsonProperty
    private Integer lockAmount;

    /**
     * 还款方式
     */
    @ApiModelProperty(value = "还款方式 AUTO_DEDUCT|批扣 MANUAL_REPAY|主动还款 MANUAL_DEDUCT_ALL|催收全额补扣 MANUAL_PARTIAL_DEDUCT|催收部分扣款 OFFLINE_REPAY|缴款补入账 REFUND|退货")
    @NotNull(message = "还款方式不能为空")
    @JsonProperty
    private DeductType deductType;

    /**
     * 扣款工单类型
     */
    @ApiModelProperty(value = "扣款工单类型")
    @JsonProperty
    private String workOrder;

    /**
     * 账期
     */
    @ApiModelProperty(value = "账期")
    @JsonProperty
    private List<String> lockStmts;
    /**
     * 订单信息
     */
    @ApiModelProperty(value = "订单信息")
    @JsonProperty
    private List<RepayDetail> lockLoanList;


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOrigExtBizOrderId() {
        return origExtBizOrderId;
    }

    public void setOrigExtBizOrderId(String origExtBizOrderId) {
        this.origExtBizOrderId = origExtBizOrderId;
    }

    public Integer getLockAmount() {
        return lockAmount;
    }

    public void setLockAmount(Integer lockAmount) {
        this.lockAmount = lockAmount;
    }

    public DeductType getDeductType() {
        return deductType;
    }

    public void setDeductType(DeductType deductType) {
        this.deductType = deductType;
    }

    public String getWorkOrder() {
        return workOrder;
    }

    public void setWorkOrder(String workOrder) {
        this.workOrder = workOrder;
    }

    public List<String> getLockStmts() {
        return lockStmts;
    }

    public void setLockStmts(List<String> lockStmts) {
        this.lockStmts = lockStmts;
    }

    public List<RepayDetail> getLockLoanList() {
        return lockLoanList;
    }

    public void setLockLoanList(List<RepayDetail> lockLoanList) {
        this.lockLoanList = lockLoanList;
    }
}
