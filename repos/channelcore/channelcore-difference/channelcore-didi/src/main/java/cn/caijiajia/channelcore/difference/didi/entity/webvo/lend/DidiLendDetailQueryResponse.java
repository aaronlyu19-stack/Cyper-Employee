package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiLendDetailQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 2221838347324719601L;

    /**贷款ID**/
    private String loanOrderId;

    /**借款状态
     1: 放款成功
     2: 放款失败
     3: 处理中**/
    private int status;

    /**
     * 是否还清标记：0 - 未还清
     1-已结清**/
    private int clearFlag;

    /**是否逾期：
     0-未逾期
     1-已逾期**/
    private int overdueFlag;

    /**总期数**/
    private int totalDuration;
    /**总贷款金额，单位分**/
    private DidiLendTrialResponse.AmountInfo totalLoanAmountInfo;
    /** 总已还金额**/
    private DidiLendTrialResponse.AmountInfo totalPaidAmountInfo;

    /**总待还金额**/
    private DidiLendTrialResponse.AmountInfo totalNeedPayAmountInfo;

    /**借款发生时间，格式 yyyy-MM-dd HH:mm:ss**/
    private String loanOrderTime;
    /**借款放款时间，格式 yyyy-MM-dd HH:mm:ss**/
    private String loanIssueTime;
    /**计息方式**/
    private int interestType;

    /**日利率**/
    private long dailyInterestRate;

    /**日罚息利率**/
    private long dailyPenaltyRate;

    /**年利率**/
    private long yearInterestRate;
    /**年罚息利率**/
    private long yearPenaltyRate;

    /**收款账号**/
    private String accountNo;
    /**收款机构编码**/
    private String accountCode;

    /**accountName**/
    private String accountName;

    /**还款计划列表**/
    private List<RepayPlan> repayPlanList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlan {
        /** 贷款ID **/
        private String loanOrderId ;

        /** 期次	 **/
        private int durationNum ;

//        private int loanNumber;
//
//        private String repayPlanBeginDate;
//
//        private String repayPlanEndDate;
//
//        private int residualPrincipal;


        /** 开始时间，格式yyyy-MM-dd HH:mm:ss	 **/
        private String planBeginTime ;

        /** 结束时间，格式yyyy-MM-dd HH:mm:ss **/
        private String planEndTime ;

        /** 借款金额 **/
        private DidiLendTrialResponse.AmountInfo loanAmountInfo ;

        /** 待还金额 **/
        private DidiLendTrialResponse.AmountInfo needPayAmountInfo ;

        /** 已还金额 **/
        private DidiLendTrialResponse.AmountInfo paidAmountInfo ;

        /** 是否结清标记0-未结清
         1-已结清 **/
        private int clearFlag ;

        /** 是否逾期标记
         0-未逾期
         1-已逾期 **/
        private int overdueFlag ;

        /** 是否可还
         0-不可
         1-可以 **/
        private int repayable ;

        /** 逾期天数 **/
        private int overdueDays ;
    }

    /**错误码**/
    private String code;
    /**借款信息：包括失败原因**/
    private String message;

}
