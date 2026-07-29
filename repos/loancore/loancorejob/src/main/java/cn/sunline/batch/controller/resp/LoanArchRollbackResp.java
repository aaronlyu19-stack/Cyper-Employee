package cn.sunline.batch.controller.resp;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 归档订单捞回响应
 *
 * @author changliang
 * @date 2026/4/1
 */
public class LoanArchRollbackResp {

    /**
     * 是否全部成功
     */
    private boolean success;

    /**
     * 成功捞回的订单号列表
     */
    private List<String> successBillNos;

    /**
     * 失败的订单号及原因
     */
    private List<FailDetail> failDetails;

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


    public static class FailDetail {

        /**
         * 订单号
         */
        private String billNo;

        /**
         * 失败原因
         */
        private String reason;

        public FailDetail(String billNo, String reason) {
            this.billNo = billNo;
            this.reason = reason;
        }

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
}
