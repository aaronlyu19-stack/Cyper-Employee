package cn.caijiajia.hbloandeal.cms;

import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 功能描述：
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/5/14 3:44 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportPendingRepayInfo {
    /**
     * 没有订单， true 没有 false y有
     */
    private Boolean nonePending;
    /**
     * 逾期金额
     */
    private Integer exceededAmount;
    /**
     * 今日待还金额
     */
    private Integer todayRepayAmount;

    /**
     * 七日总待还金额
     */
    private Integer sevenDaysTotalRepayAmount;

    /**
     * 几笔借款订单七日待还
     */
    private Integer sevenDaysRepayNum;

    /**
     * 几笔借款订单今日待还
     */
    private Integer todayRepayNum;

    /**
     * 几笔借款订单逾期待还
     */
    private Integer exceededNum;

    /**
     * 取所有借款订单下的最近一个待还款日的应还未还订单笔数（还享花1个账期计为1笔）的合计
     */
    private Integer repayNumByRecentDueDate;

    /**
     * 取所有借款订单下的最近一个待还款日的应还未还金额，如同一个还款日有多笔应还，则金额合计
     */
    private Integer pendingAmountSum;

    /**
     * 待还描述
     */
    private String pendingDesc;

    /**
     * 客户逾期状态
     */
    private String exceededStatus;

    /**
     * 应还款日(未逾期) 取所有借款订单下的，最近一个待还款日
     */
    private String repayDateUnExceed;

    /**
     * 应还款日(已逾期) 取所有借款订单下的，最近一个逾期待还款日
     */
    private String repayDateExceed;

    /**
     * 所有逾期订单总金额
     */
    private Integer exceededAmountSum;

    /**
     * 所有逾期订单笔数
     */
    private Integer exceededNumByAll;

    /**
     * 逾期订单最大天数
     */
    private Integer exceededDays;

    private String uid;

    @ApiModelProperty("账单制信息，总待还无分期号，其他场景需要传入分期号")
    private List<RepayInfoBo> repaymentList;

    @ApiModelProperty("业产品类型")
    private String productType;

    @ApiModelProperty("还享花账期信息")
    private List<String> billCycleList;

    @ApiModelProperty("是否包含轻资产待还")
    private boolean containsLightAssetRepay;


}
