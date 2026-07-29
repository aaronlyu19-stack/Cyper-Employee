package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.Date;


/**
 * 待检查分期信息
 *
 * @author: wuqingwu
 * @create: 2025/02/10 20:18
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayCheckPlanBO {

    /**
     * 分期号
     */
    private String stagePlanNo;
    /**
     * 期数
     */
    private Integer stageNo;
    /**
     * 总期数
     */
    private Integer totalStage;
    /**
     * 提交的分期中逾期的分期笔数
     */
    private Integer overdueCnt;
    /**
     * 提交的分期总笔数
     */
    private Integer inputTotalStage;
    /**
     * 用户实际还款总金额(当前分期)
     */
    private Integer repayAmount;

    /**
     * 总应还金额(当前分期)
     */
    private Integer amount;

    /**
     * 剩余未还金额(当前分期)
     */
    private Integer unpaidAmount;
    /**
     * 分期状态
     */
    private String status;

    /**
     * 应还日期
     */
    private LocalDate repaymentDate;

    /**
     * 是否是最后一期
     */
    private boolean lastStage;

    /**
     * 还款配置
     */
    private RepayConfig repayConfig;

    /**
     * 是否提前结清
     */
    private Boolean earlyClearRepay;
}
