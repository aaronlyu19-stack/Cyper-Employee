package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
public class YzfRepayTrialResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 259043089813733510L;
    private String userId;
    private String thirdOrderNo;
    private int amount;
    private int principal;
    private int fee;
    private int warrantyFee;
    private int interest;
    private String remark;
    /**
     * 分期试算明细
     */
    private List<StageRepayTrial> planRepayTrialList;

    /**
     * 分期维度试算结果
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageRepayTrial {
        /**
         * 期数
         */
        private Integer stageNo;
        /**
         * 应还款日期
         */
        private Date pmtDueDate;
        /**
         * 分期应还总金额
         */
        private Integer planRepayAmount;
        /**
         * 应还本金
         */
        private Integer principal;
        /**
         * 应还手续费
         */
        private Integer fee;
        /**
         * 应还保费
         */
        private Integer warrantyFee;
        /**
         * 应还滞纳金
         */
        private Integer lateFee;
        /**
         * 应还罚息
         */
        private Integer interest;
        /**
         * 应还提前结清手续费
         */
        private Integer earlySettleFee;
    }
}
