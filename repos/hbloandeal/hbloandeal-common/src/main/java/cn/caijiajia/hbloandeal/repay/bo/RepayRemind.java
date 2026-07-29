package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款提醒提示
 *
 * @author 陈敬轩
 * @date 2025/8/18 17:39
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayRemind {

    /**
     * 订单逾期提示信息
     */
    private String overdueOrderTips;

    /**
     * 未逾期还款提醒提示
     */
    private String notExceedRepayRemindMainTips;


    /**
     * 逾期出让中还款提醒提示
     */
    private String exceedSellingRepayRemindMainTips;

    /**
     * 逾期已出让还款提醒提示
     */
    private String exceedSelledRepayRemindMainTips;

    /**
     * 未逾期出让中还款提醒提示
     */
    private String notExceedSellingRepayRemindMainTips;

    /**
     * 未逾期已出让还款提醒提示
     */
    private String notExceedSelledRepayRemindMainTips;

    /**
     * 逾期影响说明页面跳转链接
     */
    private String overdueInfluenceUrl;
}
