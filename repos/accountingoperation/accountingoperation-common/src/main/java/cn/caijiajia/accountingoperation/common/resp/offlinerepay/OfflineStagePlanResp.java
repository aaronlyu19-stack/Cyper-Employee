package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import lombok.Data;

import java.util.Date;

@Data

public class OfflineStagePlanResp {

    private String stagePlanNo;


    private String uid;


    private String accountNo;


    private String orderNo;


    private Integer principle;


    private Integer fee;


    private Integer cooperatorFee;


    private Integer selfFee;


    private Integer interest;


    private Integer cooperatorInterest;


    private Integer selfInterest;


    private Integer lateFee;


    private Integer cooperatorLateFee;


    private Integer selfLateFee;


    private Integer stage;


    private Integer stageTotal;


    private String status;


    private String exceedStatus;


    private Date repaymentDate;


    private Date repaidAt;


    private String transLogId;


    private Date lastDeductAt;


    private Boolean aheadRepay;


    private Date createdAt;


    private Date updatedAt;


    private String deductType;


    private Integer cutDayAmount;


    private Integer amount;


    private Integer cutDayPrincipal;


    private Integer cutDayFee;


    private Integer cutDayLateFee;


    private Integer cutDayInterest;


    private Integer calFeePrincipal;


    private Integer cutDayCalFeePrincipal;


    private Date lastCalInterestDate;


    private Integer leftPrincipal;


    private Integer leftFee;


    private Integer leftLateFee;


    private Integer leftInterest;


    private Integer leftAmount;


    private Integer cutDayLeftPrincipal;


    private Integer cutDayLeftFee;


    private Integer cutDayLeftLateFee;

    private Integer cutDayLeftInterest;


    private Integer cutDayLeftAmount;


    private String compensationStatus;


    private Integer leftCooperatorFee;


    private Integer cutDayCooperatorFee;


    private Integer cutDayLeftCooperatorFee;


    private Integer leftSelfFee;


    private Integer cutDaySelfFee;


    private Integer cutDayLeftSelfFee;

    private String bank;

    private String bankName;

    private Integer stageNo;

    /**
     * third_paying的标识
     */
    private Boolean isGrayFlag;


    private Integer warrantyFee;

    private Integer leftWarrantyFee;
    //资金包
    private String assetId;
    // 获取标类型
    private String obtainedLabel;

}

