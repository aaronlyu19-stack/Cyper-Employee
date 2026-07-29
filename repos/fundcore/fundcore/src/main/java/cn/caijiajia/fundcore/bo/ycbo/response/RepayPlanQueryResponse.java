package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 粤财还款计划查询返回报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 11:51
 * @Version 1.0
 **/
@Getter
@Setter
public class RepayPlanQueryResponse
        extends BaseResponse<RepayPlanQueryResponse.RepayPlanQueryRespBo> {

    /**
     * 还款计划业务数据
     */
    @Getter
    @Setter
    public static class RepayPlanQueryRespBo {

        /**
         * 还款计划数组
         */
        private List<Item> approvearray;
    }

    /**
     * 还款计划明细信息
     */
    @Getter
    @Setter
    public static class Item {

        /**
         * 期号
         */
        private Integer perdNo;
        /**
         * 到期日
         */
        private String dueDt;

        /**
         * 本金
         */
        private BigDecimal prcpAmt;

        /**
         * 利息
         */
        private BigDecimal intAmt;

        /**
         * 手续费
         */
        private BigDecimal instmAmt;

        /**
         * 已还本金
         */
        private BigDecimal setlPrcp;

        /**
         * 已还手续金额
         */
        private BigDecimal setlFeeAmt;

        /**
         * 结清标志
         * Y-是
         * N-否
         */
        private String setlInd;

        /**
         * 逾期标志
         * 初始的时候都是N，如果结清就会变成空，逾期就是Y
         */
        private String psOdInd;

        /**
         * 剩余本金
         */
        private BigDecimal psRemPrcp;
    }

}
