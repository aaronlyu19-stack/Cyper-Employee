package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 还款确认bo
 * @author wangtingting
 * */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayOrderBo {

    /** 订单号*/
    private String orderNo;

    /** 放款资方*/
    private String bank;

    /** 待还分期*/
    private List<RepayStagePlanBo> planList;

    /** 待还逾期分期*/
    private List<RepayStagePlanBo> exceedPlanList;

    /** 置灰列表，分期级别*/
    private List<RepayStagePlanBo> grayPlanList;

    /** 放款产品*/
    private String assetId;

    /** 是否结清 */
    private boolean isClear;

    /** 是否多期*/
    private boolean isMultiRepay;

    /** 最后一期*/
    private String lastPlanNo;

    /** 第一个待还分期*/
    private String firstRepayPlanNo;

    /** 订单状态*/
    private String lendStatus;

    private String product;

    private BorrowRepayAmountBo borrowRepayAmountBo;

    @Setter
 @Getter
    @Builder
    public static class BorrowRepayAmountBo {

        private Integer reduceInterestAmount;

        private Integer realRepayAmount;
    }

    @Setter
 @Getter
    @Builder
    public static class RepayStagePlanBo {

        private BorrowRepayAmountBo borrowRepayAmountBo;

        /** 分期号*/
        private String planNo;

        /** 还款日期*/
        private Date repaymentDate;

        /** 分期状态*/
        private String status;

        /** 提示话术*/
        private String msg;

        /** 错误码*/
        private Integer code;
    }
}
