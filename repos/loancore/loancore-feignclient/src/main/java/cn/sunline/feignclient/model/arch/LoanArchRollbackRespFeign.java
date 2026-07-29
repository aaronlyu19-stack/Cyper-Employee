package cn.sunline.feignclient.model.arch;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 归档订单捞回响应
 *
 * @author changliang
 * @date 2026/4/1
 */

public class LoanArchRollbackRespFeign extends RespInfo {

    private static final long serialVersionUID = 1L;

    /**
     * 是否全部成功
     */
    @ApiModelProperty("是否全部成功")
    private boolean success;

    /**
     * 成功捞回的订单号列表
     */
    @ApiModelProperty("成功捞回的订单号列表")
    private List<String> successBillNos;

    /**
     * 失败的订单号及原因
     */
    @ApiModelProperty("失败明细")
    private List<FailDetail> failDetails;

    /**
     * 失败明细
     */

    public static class FailDetail {

        /**
         * 订单号
         */
        @ApiModelProperty("订单号")
        private String billNo;

        /**
         * 失败原因
         */
        @ApiModelProperty("失败原因")
        private String reason;

        public String getBillNo() {
            return billNo;
        }

        public void setBillNo(String billNo) {
            this.billNo = billNo;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<String> getSuccessBillNos() {
        return successBillNos;
    }

    public void setSuccessBillNos(List<String> successBillNos) {
        this.successBillNos = successBillNos;
    }

    public List<FailDetail> getFailDetails() {
        return failDetails;
    }

    public void setFailDetails(List<FailDetail> failDetails) {
        this.failDetails = failDetails;
    }
}
