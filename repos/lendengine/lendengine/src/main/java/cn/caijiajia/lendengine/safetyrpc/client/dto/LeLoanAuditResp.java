package cn.caijiajia.lendengine.safetyrpc.client.dto;

import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author limingliang
 */
@Setter
@Getter
public class LeLoanAuditResp {

    /**
     * 风控审核提交失败
     */
    private Boolean auditSubmitFailed;

    private LoanAuditResp loanAuditResp;

    /**
     * 降额通过标识
     */
    private Boolean reduceLend;

    /**
     * 降额通过目标金额
     */
    private String targetLendAmount;

    /**
     * 审核后附加数据
     */
    private Map<String, Object> loanAuditOuts;

    public static LeLoanAuditResp of(LoanAuditResp loanAuditResp) {
        return of(loanAuditResp, false);
    }

    public static LeLoanAuditResp fail() {
        return of(LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.FAIL)
                .refuseReason("借款审核接口调用异常，置失败")
                .build(), true);
    }

    private static LeLoanAuditResp of(LoanAuditResp loanAuditResp, Boolean auditSubmitFailed) {
        LeLoanAuditResp leLoanAuditResp = new LeLoanAuditResp();
        leLoanAuditResp.setLoanAuditResp(loanAuditResp);
        leLoanAuditResp.setAuditSubmitFailed(auditSubmitFailed);
        return leLoanAuditResp;
    }

    public static LeLoanAuditResp failNew() {
        return of(LoanAuditStatusEnum.FAIL, "借款审核接口调用异常，置失败", null, true);
    }

    public static LeLoanAuditResp of(String loanAuditStatus, String refuseReason, Map<String, Object> loanAuditOuts) {
        return of(LoanAuditStatusEnum.valueOf(loanAuditStatus), refuseReason, loanAuditOuts, false);
    }

    private static LeLoanAuditResp of(LoanAuditStatusEnum loanAuditStatus, String refuseReason, Map<String, Object> loanAuditOuts, boolean auditSubmitFailed) {
        LeLoanAuditResp leLoanAuditResp = new LeLoanAuditResp();
        leLoanAuditResp.setLoanAuditOuts(loanAuditOuts);
        leLoanAuditResp.setLoanAuditResp(LoanAuditResp.builder()
                .loanAuditStatus(loanAuditStatus)
                .refuseReason(refuseReason)
                .build());
        leLoanAuditResp.setAuditSubmitFailed(auditSubmitFailed);
        return leLoanAuditResp;
    }
}
