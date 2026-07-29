package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/12/7 
 * @desc 二清还款成功 构建器
 **/
public interface ClearingRepaySuccessBuilder {


    /**
     * 构建还款成功之后还款计划的各个成分
     * @param buildItemBo
     * @return
     */
    List<RepayPlanItemBo> buildPlan(BuildItemBo buildItemBo);

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    class BuildItemBo {
        /** 原stage_plan 的数据 */
        private Map<Integer, StagePlan> stagePlanMap;
        /** 订单数据 */
        private StageOrder stageOrder;
        /** 当前表里最新的数据 */
        private Map<Integer, RepayPlanItemBo> oriRepayPlanItemMap;
        /** 是否是线上还款 */
        private boolean isOnline;
        /** 资方是否支持还款计划同步 */
        private boolean notSupportPlanQuery;
        /** 扣款渠道*/
        private String deductChannel;
        /** 还款上下文 */
        private RepayTransBo repayTransBo;
        /** 资方已分账金额 */
        private Integer repaidBankAmount;
        /** 数禾已分账金额 */
        private Integer repaidShuHeAmount;

        /** 处理类返回的以 r 开头 */
        /** 本次要更新的分期信息 */
        private List<Integer> rStageList;
    }

    boolean supportBuild(StageOrder stageOrder);

    /**
     * 执行器 排序 默认 0
     * @return
     */
    default int handlerOrder(){
        return 0;
    }

    boolean supportInterfaceSettlement(StageOrder stageOrder);

}
