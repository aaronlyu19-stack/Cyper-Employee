package cn.caijiajia.fundcore.enums.standincomenotify;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StandIncomeHandlerType {
    /**
     * 标准入账-入口
     * a.对入账的订单等进行数据填充
     * b.对入账的行为检查项、控制项的各项配置填充
     *  1. sparkling 配置项
     *  2. 资金配置中心还款规则repayRule
     * c.过滤本次结清的分期数据
     *  1. 分场景（本息结清、正常结清）
     */
    ENTRANCE(1, "标准入账-入口"),
    /**
     * 标准入账-还款计划分类
     *
     *  a. 标记每笔分期的场景
     *    1. 正常还款
     *    2. 提前还款
     *    3. 逾期还款宽限期内
     */
    PLAN_SORTER(2, "标准入账-还款计划分类"),
    /**
     * 标准入账-还呗入账
     * a. 更新分期、订单相关还呗状态金额等
     * b. 记录本次入账明细
     */
    HB_INCOME(3, "标准入账-还呗入账"),
    /**
     * 标准入账-前置数据处理器
     * a. 前置预处理器
     *  1. 单期多笔还款，结清后，合并所有还款到本次入账
     * b. 资方个性化更新资方状态
     * c. 根据场景分类
     *      *  1. 无需入账的分期
     *      *  2. 需要入账的分期
     * d. 入账前置处理（旧的）
     */
    PRE_PROCESSOR(4, "标准入账-前置数据处理器"),

    /**
     * 标准入账-入账数据检查
     * a. 检查数据是否异常
     */
    DATA_CHECK(5, "标准入账-入账数据检查"),
    /**
     * 标准入账-构建入账数据
     * a.根据对应场景，对入账分期进行组装分类
     *  1. 结清还款
     *  2. 逾期还款
     *  3. 正常还款
     *  4. 提前还款
     */
    INCOME_DATA_BUILDER(6, "标准入账-构建入账数据"),
    /**
     * 标准入账-入账执行
     * a.根据上游组装的数据，开始执行推送
     *  1. 正常入账
     *  2. 债转推送
     */
    INCOME_HAND(7, "标准入账-入账执行"),
    ;
    private int sort;
    private String msg;

}
