package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;

import java.util.Date;

@Data
public class CurrentBillResponse extends DefaultResponseBody {
    private static final long serialVersionUID = -178241045854335685L;
    private String userId;
    private String thirdOrderNo;
    /**
     * 总期数
     */
    private Integer totalStage;
    /**
     * 总本金
     */
    private Integer totalPrincipal;

    /**
     * 当期期数
     */
    private Integer currentPeriod;
    /**
     * 分期状态
     */
    private String stagePlanStatus;
    /**
     * 逾期状态
     */
    private String exceedStatus;
    /**
     * 剩余待还
     */
    private Integer leftAmount;
    /**
     * 应还日
     */
    private Long repaymentDate;
    /**
     * 剩余总待还
     */
    private Integer totalLeftAmount;
    /**
     * 是否可发起还款
     * 1:是；0:否
     */
    private Integer isCanRepay;
    /**
     * 是否有逾期账单（当期账单之前）
     * 1:是；0:否
     */
    private Integer hasOverdue;
}
