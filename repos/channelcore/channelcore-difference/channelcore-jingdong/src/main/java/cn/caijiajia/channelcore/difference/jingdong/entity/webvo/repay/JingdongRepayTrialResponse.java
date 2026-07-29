package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayTrialResponse extends JingdongBizInfo {
    private static final long serialVersionUID = 6253948126009560004L;

//    /** 业务处理编码*/
//    private String bizCode="00000";
//
//    /** 业务处理描述*/
//    private String bizMsg="成功";

    /**提现单号
     * */
    private String paymentNo;

    /**
     * 确认还款日期
     *
     * 注:确认还款日期含义:平台发起应收查询，资方返回确认还款日期(即当前日期)，
     * 用户在平台还款后，平台还款结果通知会报送该字段，资方因以该日期做入账处理，
     * 防止各个资方切日时间不一致，导致跨日还款;
     * */
    private String mhtRepaymentDate;

    /**实际应还总金额 */
    private Integer realTotalAmount;

    /**
     实际应还本金
     * */
    private Integer realPrincipalAmount;

    /**实际应还利息 */
    private Integer realInterestAmount;

    /**
     * 实际应还担保服务费
     * */
    private Integer realPoundageAmount;

    /**
     * 实际应还罚息
     * */
    private Integer realPunishAmount;

    /**
     * 实际应还违约金
     * */
    private Integer realLiquidatedDamages;

    /**
     * 实际应还复息金 额
     * */
    private Integer realRepeatInterest;

    /**
     * 实际应还保险费
     * */
    private Integer realInsuranceAmt;

    /**
     * 实际应还担保费
     * */
    private Integer realGuaranteeAmt;

    /**
     * 剩余应还总金额
     * */
    private Integer surplusTotalAmount;

    /**
     * 剩余应还本金
     * */
    private Integer surplusPrincipalAmount;


    /**
     * 剩余应还利息
     * */
    private Integer surplusInterestAmount;

    /**
     * 剩余应还担保服务费
     * */
    private Integer surplusPoundageAmount;

    /**
     * 剩余应还罚息
     * */
    private Integer surplusPunishAmount;

    /**
     * 分账信息
     * */
    private List<DivisionAccount> divisionAccountList;

    /**
     * 拓展信息
     * */
    private String extendedInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class DivisionAccount{
        /** 参与分账的渠道 编号 */
        private String channelCode;

        /** 分账金额 */
        private Integer amount;
    }


}
