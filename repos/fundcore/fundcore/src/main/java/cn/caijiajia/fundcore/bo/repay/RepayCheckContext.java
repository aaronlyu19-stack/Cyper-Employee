package cn.caijiajia.fundcore.bo.repay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2024/2/21.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayCheckContext {

    /**
     * 订单信息
     */
    private StageOrder stageOrder;

    /**
     * 当前还款的分期
     */
    private List<StagePlan> curRepayPlan;

    /**
     * 所有分期转Map的格式，key是分期号
     */
    private Map<Integer, StagePlan> stagePlanMap;

    /**
     * 授信信息
     */
    private CreditInfo creditInfo;

    /**
     * 新资金配置中心规则
     */
    private FundConfigFundRepayRule fundConfigFundRepayRule;

    /**
     * 校验结果
     */
    private Map<String, Integer> resultMap;

    /**
     * 还款校验的场景
     */
    private List<RepayCheckSceneTypeEnum> repayCheckSceneTypeEnum;

    /**
     * 资产属性
     * lightAsset：轻资产
     * heavyAsset：重资产
     */
    private String assetsAttribute;
}
