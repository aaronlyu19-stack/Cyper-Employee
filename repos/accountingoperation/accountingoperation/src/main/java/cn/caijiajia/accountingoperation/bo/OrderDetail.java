package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDetail {

    private String stageNo;

    private String stagePlanNo;

    private String principle;

    private String yearRatio;

    private String fee;
    private String amcFee;
    private String warrantyFee;
    private String earlySettleFee;

    private String fee1;

    private String fee2;

    private String lateFee;

    private String interest;

    private String requireAmount;

    private String repaymentDate;

    private String repaidAt;

    private String repaidAmount;

    private String repaidPrincipal;

    private String repaidFee;
    private String repaidAmcFee;
    private String repaidWarrantyFee;
    private String repaidEarlySettleFee;

    private String repaidLateFee;

    private String repaidInterest;

    private String repaymentWay;

    private String repaymentStatus;

    private String overDueStatus;

    private String hold;
}
