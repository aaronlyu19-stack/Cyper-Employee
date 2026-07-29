package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * 待检查订单信息
 *
 * @author: wuqingwu
 * @create: 2025/02/10 20:18
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayCheckOrderBO {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 生息日
     */
    private LocalDate firstInterestDate;

    /**
     * 传入分期的最早一期分期号
     */
    private String firstStagePlanNo;

    /**
     * 当前还款分期明细
     */
    private List<RepayCheckPlanBO> repayPlanBos;
    /**
     * 订单下所有分期明细
     */
    private List<RepayCheckPlanBO> allPlanBos;

    /**
     * 是否多期
     */
    private Boolean multiRepay;

    /**
     * 是否单期
     */
    private Boolean singleRepay;

    /**
     * 是否结清
     */
    private Boolean clearRepay;

    /**
     * 是否提前结清
     */
    private Boolean earlyClearRepay;

    /**
     * 订单包含的逾期分期笔数
     */
    private Integer overdueCnt;

    /**
     * 资产车间规则
     */
    private RepayConfig repayConfig;

}
