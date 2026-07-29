package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiLendQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 2241838347324719601L;

    /**贷款ID**/
    private String loanOrderId;
    /**贷款金额，单位分**/
    private long loanAmount;
    /**贷款总期数**/
    private int totalInstallment;

    /**还款类型：1 等额本金；2 等额本息；3 先息后本**/
    private int interestType;
    /**贷款利率/天：整数存储，放大100万倍，例如天利息万分子3，则是300**/
    private int loanRating;
    /** 罚息费率/天：整数存储，放大100万倍，例如天利息万分子6，则是600**/
    private int penaltyInterestRate;

    /**实际放款方列表**/
    private List<DidiLendQueryResponse.RealFund> realFundsList;


    /**用户姓名**/
    private String name;
    /**用户身份证信息**/
    private String idNo;
    /**银行卡号**/
    private String bankCardNo;

    /**银行预留手机号**/
    private String mobile;

    /**借款状态
     1: 放款成功
     2: 放款失败
     3: 处理中**/
    private int status;

    /**错误码**/
    private String code;
    /**借款信息：包括失败原因**/
    private String message;

    /**放款时间,格式为：yyyy-MM-dd HH:mm:ss，放款成功后必填**/
    private String issueTime;
    /**交易流水号**/
    private String tranSerNum;

    /**还款计划列表（后面字段为该List中详细参数) ，放款成功必填**/
    private List<DidiLendSubmitRequest.RepayPlan> repayPlanList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RealFund {
        /** 实际放款方 **/
        private String realFundsName ;

        /** 实际放款方资金比例 **/
        private int realFundsRatio ;
    }

}
