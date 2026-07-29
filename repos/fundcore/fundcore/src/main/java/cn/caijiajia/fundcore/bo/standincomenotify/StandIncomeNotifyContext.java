package cn.caijiajia.fundcore.bo.standincomenotify;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigRepayConfig;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class StandIncomeNotifyContext {

    private String bank;

    private String assetId;

    /**
     * 赋值场景：ENTRANCE
     */
    private StageOrder stageOrder;

    /**
     * 赋值场景：ENTRANCE
     * 本次入账发生期数对应的还款计划
     */
    private Map<Integer, StagePlan> stage2PlanMap;

    /**
     * 赋值场景：ENTRANCE
     * 本次入账上下文
     */
    private IncomeNotify incomeNotify;

    /**
     * 赋值场景：ENTRANCE
     * 配置的检查规则
     */
    private List<String> checkItems;

    /**
     * 赋值场景：ENTRANCE
     * 还款规则
     */
    private RepayRule repayRule;

    /**
     * 赋值场景：ENTRANCE
     * 还款配置
     */
    private FundConfigRepayConfig repayConfig;

    /**
     * 新的资金配置中心校验规则
     */
    private FundConfigFundRepayRule fundConfigFundRepayRule;

    /**
     * 新的资金配置中心校验规则灰度判断
     */
    private boolean fundConfigCheckFlag;

    /**
     * 资产方属性
     * bank 银行类
     * consumeFinance 消费金融
     * other 其他
     * entrust 信托
     */
    private String funderAttribute;

    /**
     * 入账相关规则
     */
    private IncomeRule incomeRule;
    /**
     * 赋值场景：ENTRANCE
     * 记录当前数据场景
     */
    private List<StandIncomeSceneType> sceneType = new ArrayList<>();

    /**
     * 赋值场景： 任意
     * 当某一个执行器，标识该字段，则当前流程结束
     */
    private Pair<StandIncomeHandlerType, Boolean> handlerExit;

    /**
     *  记录本次入账的所有相关分期
     *  并对每笔分期计划对应的各个业务场景进行标注
     *  特殊场景：
     *      1.提前结清合并，会导致集合，新增额外的入账分期计划
     *  赋值场景：PLAN_SORTER
     *      各还款场景 对应 还款计划集
     *      对每笔分期的所属的场景进行分类标注
     *      异常场景举例：已推送资方、无需推送资方
     *      分期场景举例：提前还款，正常还款、逾期宽限期内
     *
     *  赋值场景：ENTRANCE
     *      还呗结清的，过滤后，本次入账的需要处理所有分期
     *      标记plan属于那种场景的结清类型
     */
    private List<StageIncomePlanBo> stageIncomeBos;


    /**
     * 可入账分期集合
     * 过滤正常可调用资方入账的分期集合
     * @return
     */
    public List<StageIncomePlanBo> incomePlanList() {
        return stageIncomeBos.stream().filter(v -> v.getAbleIncome()).collect(Collectors.toList());
    }

    /**
     * 可债转后还款推送集合
     * 过滤可允许债转的分期计划
     * 分期场景：资方已结清（回购or代偿）或者符合资方切扣天数
     * @return
     */
    public List<StageIncomePlanBo> debtPlanList() {
        return stageIncomeBos.stream().filter(v -> v.isDebitRepay()).collect(Collectors.toList());
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class IncomeRule{

        /**
         * 信息流推送截止日期
         */
        private Integer incomePushDeadlineIntervalDays;

        /**
         * 信息流推送截止时间
         */
        private String incomePushDeadlineTime;

        /**
         * 是否黑暗期
         */
        private boolean ifDarkness;

    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class StageIncomePlanBo{

        private Integer stageNo;

        /**
         * 入账的客账分期明细
         */
        private IncomeNotify.NotifyPlan notifyPlan;

        /**
         * 还呗结清的，过滤后，本次入账的需要处理所有分期
         * 标记plan属于那种场景的结清类型(正常结清、本息结清)
         */
        private StandIncomeSceneType incomeSceneType;

        /**
         * 各还款场景 对应 还款计划集
         * 对每笔分期的所属的场景进行分类
         * 场景举例：提前还款，正常还款、逾期宽限期内
         */
        private StandIncomeStageSceneType stageSceneType;

        /**
         * 可用入账
         */
        private Boolean ableIncome;

        /**
         * 债转入账标记
         */
        private boolean debitRepay = false;

        /**
         * hold账标记
         */
        private Boolean hold;

        /**
         * 跨期入账标记
         */
        private boolean interTemporalFlag;

        /**
         * 提前还款应推日期 yyyy-MM-dd
         */
        private String duePushDate;

    }

    /**
     * 赋值场景：INCOME_DATA_BUILDER
     * 最终推送入账的分期期数明细
     * 二维数组，来判定某些需要拆分的场景
     * key 为入账分期集的最小分期， value为推送入账分期号集合
     */
    private List<Pair<Integer, List<Integer>>> incomeStageBatchList = new ArrayList<>();


}
