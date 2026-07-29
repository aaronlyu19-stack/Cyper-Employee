package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.trans.IBankBizSupport;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 用于轻资产实时同步给核心资方的还款计划等
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncLoanStageBo implements IBankBizSupport {
    /**
     * 资方字段
     */
    @NotBlank
    @NotEmpty
    private String bank;

    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * bizSerial
     */
    private String bizSerial;

    /**
     * 资方的还款计划
     */
    private RepayPlanStoreResult repayPlanStoreResult;

    /**
     * 需要同步给核心的订单分期
     * @return
     */
    private List<StagePlan> affectPlans;

    private Long cacheTime;
}
