package cn.caijiajia.channelcore.difference.fql.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlTodayRepayAmountResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 2863933637377983325L;

    /**
     * 当前待还明细
     */
    private Current current;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Current implements Serializable {
        private static final long serialVersionUID = 7319159763107540848L;
        /**
         * 订单还款状态
         */
        private Integer repayState;

        /**
         * 合计待还
         * 单位：元
         */
        private Double repayAmount;

        /**
         * 还款日
         * 格式：yyyy-mm-dd
         * 例：2020-05-09
         */
        private String repayDate;

        /**
         * 当期开始逾期时间
         * 格式：yyyy-mm-dd
         */
        private String overdueDate;

        /**
         * 逾期天数
         * 已逾期状态必填
         */
        private Integer overdueDays;
    }
}
