package cn.sunline.cls.own.service.api.tfm.proto.v2;

import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * <pre>
 * 还款锁分期响应体
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "还款锁分期响应体")
public class RepayApplyResp extends RespInfo {
    private static final long serialVersionUID = 1L;

    /**
     * 还款流水号（原订单编号）
     */
    @ApiModelProperty(value = "还款流水号（原订单编号）")
    @JsonProperty
    private String origExtBizOrderId;
    /**
     * 响应成功标识
     *
     * @see SuccessType
     */
    @ApiModelProperty("响应成功标识 Y|成功 N|失败")
    @JsonProperty
    private String successInd;
    /**
     * 锁定账期
     */
    @ApiModelProperty(value = "锁定账期")
    @JsonProperty
    private List<String> lockStmts;

    /**
     * 锁定订单列表
     */
    @ApiModelProperty(value = "锁定订单列表")
    @JsonProperty
    private List<RepayDetail> lockLoanList;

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

    public String getSuccessInd() {
        return successInd;
    }

    public void setSuccessInd(String successInd) {
        this.successInd = successInd;
    }

    public String getOrigExtBizOrderId() {
        return origExtBizOrderId;
    }

    public void setOrigExtBizOrderId(String origExtBizOrderId) {
        this.origExtBizOrderId = origExtBizOrderId;
    }
}
