package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.util.CustomerStrategyV4ResultProcessor;
import cn.caijiajia.lendengine.service.lend.v4.util.LendMatchV2Builder;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 预借款试算流程-路由节点
 * 此节点不需要路由资方-做分期降级逻辑处理
 *
 * @author gyk
 * @date 2024/3/26 4:43 PM
 */
@Slf4j
@Service
public class PreLoanRouteSchemeProcessService extends BizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "预借款试算流程路由节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        // 获取营销方案
        CustomerStrategyBoV3 customerStrategy = context.getCustomerStrategyV3Bo();
        log.info("预借款试算流程:路由节点获取营销方案-{},context-{}", JSON.toJSONString(customerStrategy), JSON.toJSONString(context));
        CustomerStrategyV4ResultProcessor.parseCustomerStrategy(customerStrategy);
        log.info("预借款试算流程:parseCustomerStrategy-{}", JSON.toJSONString(customerStrategy));

        // 借款方案后：加工还款方式，分期
        dealLendMatchRepayTypeList(customerStrategy.getProcessRepayTypes(), context);
        log.info("预借款试算流程:dealLendMatchRepayTypeList-{}", JSON.toJSONString(customerStrategy));

        // 结合用户选择，进行撮合处理，并尝试进行分期降级逻辑
        dealStageDowngrade(customerStrategy.getProcessRepayTypes(), context.getLendRouteBoV3(), context);

        // 构建返回
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        lendRouteV3Resp.setMinLend(customerStrategy.getMinLendAmount());
        lendRouteV3Resp.setMaxLend(customerStrategy.getMaxLendAmount());
        lendRouteV3Resp.setRepayTypList(customerStrategy.getProcessRepayTypes());
        return createSuccessProcessResult();
    }

    /**
     * 处理还款类型列表，进行一系列的设置操作
     *
     * @param repayTypeList 还款类型列表，不可为空。
     * @param context       借款流程上下文
     */
    public void dealLendMatchRepayTypeList(List<RepayTypeBoV3> repayTypeList, LendRouteContextV3 context) {
        String lendSource = context.getLendRouteBoV3().getLendSource();
        String bizType = context.getLendRouteBoV3().getBizType();
        if (CollectionUtils.isNotEmpty(repayTypeList)) {
            // 遍历还款类型列表，对每个还款类型对象进行处理
            repayTypeList.forEach(LendMatchV2Builder::processForRepayTypeBoV3);

            // 寻找优先级最高的还款类型，并将其设置为默认还款类型
            repayTypeList.stream().min(this::compareRepayTypePriorities)
                    .ifPresent(repayTypeBoV3 -> repayTypeBoV3.setDefaultRepay(true));

            // 为每个还款类型对象设置产品码
            repayTypeList.forEach(repayTypeBoV3 -> setProductCdIfNecessary(repayTypeBoV3, lendSource, bizType));
        }
    }

    /**
     * 比较两个RepayTypeBoV3对象的优先级
     *
     * @param o1 第一个RepayTypeBoV3对象
     * @param o2 第二个RepayTypeBoV3对象
     * @return 如果o1的优先级大于o2，则返回正数；如果o1的优先级小于o2，则返回负数；如果两者优先级相等，则返回0。
     */
    private int compareRepayTypePriorities(RepayTypeBoV3 o1, RepayTypeBoV3 o2) {
        // 获取o1和o2的优先级，如果优先级为空，则将其设置为最大整数值，以便于比较
        Integer priority1 = TradeUtils.nvl(o1.getPriority(), Integer.MAX_VALUE);
        Integer priority2 = TradeUtils.nvl(o2.getPriority(), Integer.MAX_VALUE);
        // 比较两个优先级的大小并返回结果
        return priority1.compareTo(priority2);
    }


    /**
     * 根据条件设置productCd
     *
     * @param repayTypeBoV3 原始的还款类型对象，包含当前的productCd以及其它必要的还款信息。
     * @param lendSource    来源标识，用于判断是否需要重新计算productCd。
     * @param bizType       业务类型标识，用于productCd的重新计算。
     * @return 返回更新后的还款方式对象，确保productCd已正确设置。
     */
    private RepayTypeBoV3 setProductCdIfNecessary(RepayTypeBoV3 repayTypeBoV3, String lendSource, String bizType) {
        String productCd = repayTypeBoV3.getProductCd();
        // 当前productCd为空或lendSource指定为特定值时，重新计算并设置productCd
        if (StringUtils.isBlank(productCd) || LendSourceService.isHbDs(lendSource)) {
            repayTypeBoV3.setProductCd(BizTypeToProductCdConverter.calcProductCd(null, BizTypeCode.valueOf(bizType), null, repayTypeBoV3.getRepayTypCode(), lendSource));
        }
        return repayTypeBoV3;
    }

    /**
     * 处理阶段降级逻辑
     *
     * @param repayTypeCustomer 用户可选的还款类型列表
     * @param lendRouteBoV3     用户选择的借款信息
     * @param context           借款流程上下文
     */
    public void dealStageDowngrade(List<RepayTypeBoV3> repayTypeCustomer, LendRouteV3Bo lendRouteBoV3, LendRouteContextV3 context) {
        // 用户选择的借款要素
        Integer userSelectStage = lendRouteBoV3.getStage();
        String userSelectRepayType = lendRouteBoV3.getRepayType();
        Integer lendSelectAmount = lendRouteBoV3.getLendAmount();

        // 获取用户选择的还款方式-对应的分期列表
        Optional<RepayTypeBoV3> selectedRepayTypeOptional = repayTypeCustomer.stream()
                .filter(x -> userSelectRepayType.equals(x.getRepayTypCode()))
                .findFirst();
        // 如果找不到对应的还款方式，则抛出异常
        if (!selectedRepayTypeOptional.isPresent()) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_RETAIN_REPAY_ERROR);
        }
        // 还款方式处理
        repayTypeDowngrade(repayTypeCustomer, userSelectRepayType);

        // 获取默认还款方式
        Optional<RepayTypeBoV3> defaultRepayTypeOptional = repayTypeCustomer.stream()
                .filter(RepayTypeBoV3::isDefaultRepay)
                .findFirst();

        // 如果分期列表为空，则抛出异常
        List<StageBoV3> stageBoList = defaultRepayTypeOptional.get().getStageBoV3List();
        if (CollectionUtils.isEmpty(stageBoList)) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.STAGE_PLAN_CAN_NOT_FETCH);
        }

        // 分期金额上下限处理
        amountStageDowngrade(stageBoList, lendSelectAmount, userSelectStage);
    }

    /**
     * 根据用户选择的还款方式，调整还款方式的默认状态。如果用户选择的还款方式可用，则将其设置为默认还款方式；
     * 如果不可用，则尝试寻找其他可用的、非用户选择的还款方式，并将其设置为默认还款方式。
     *
     * @param repayTypeCustomer   还款方式客户列表，包含各个还款方式的可用状态和代码等信息。
     * @param userSelectRepayType 用户选择的还款方式代码。
     */
    public void repayTypeDowngrade(List<RepayTypeBoV3> repayTypeCustomer, String userSelectRepayType) {
        // 用户选择的还款方式可用，则设置成默认还款方式
        repayTypeCustomer.forEach(repayTypeBoV3 -> repayTypeBoV3.setDefaultRepay(repayTypeBoV3.isEnable() && repayTypeBoV3.getRepayTypCode().equals(userSelectRepayType)));
        // 用户选择的还款方式不可用，则更换其他可用还款方式
        Optional<RepayTypeBoV3> first = repayTypeCustomer.stream()
                .filter(repayTypeBoV3 -> repayTypeBoV3.getRepayTypCode().equals(userSelectRepayType) && !repayTypeBoV3.isEnable()).findFirst();
        // 用户选择的还款方式不可用
        if (first.isPresent()) {
            // 寻找可用且非用户选择的且优先级最高的还款方式，设置成默认还款方式
            repayTypeCustomer.stream()
                    .filter(repayTypeBoV3 -> repayTypeBoV3.isEnable() && !repayTypeBoV3.getRepayTypCode().equals(userSelectRepayType))
                    .min(this::compareRepayTypePriorities)
                    .ifPresent(repayTypeBoV3 -> repayTypeBoV3.setDefaultRepay(true));
        }
    }


    /**
     * 对给定的分期列表进行筛选和状态更新
     *
     * @param stageBoList      分期对象列表，列表中的对象将被遍历并根据条件更新状态。
     * @param lendSelectAmount 用户选择的借款金额。
     * @param userSelectStage  用户选择的分期数。
     */
    private void amountStageDowngrade(List<StageBoV3> stageBoList, Integer lendSelectAmount, Integer userSelectStage) {
        // 根据金额上下限判断，将不符合条件的分期设置为不可用
        stageBoList.forEach(x -> {
            if (lendSelectAmount < x.getMin() || lendSelectAmount > x.getMax()) {
                x.setEnable(false);
            }
        });
        // 用户选择的分期可用，则设置成默认分期
        stageBoList.forEach(x -> x.setDefaultStage(x.isEnable() && x.getStage().equals(userSelectStage)));
        // 用户选择的分期不可用，则更换其他可用分期
        Optional<StageBoV3> first = stageBoList.stream().filter(x -> x.getStage().equals(userSelectStage) && !x.isEnable()).findFirst();
        if (first.isPresent()) {
            stageBoList.stream()
                    .filter(x -> x.isEnable() && !x.getStage().equals(userSelectStage))
                    .min((o1, o2) -> TradeUtils.nvl(o1.getPriority(), Integer.MAX_VALUE) - TradeUtils.nvl(o2.getPriority(), Integer.MAX_VALUE))
                    .ifPresent(stageBoV3 -> stageBoV3.setDefaultStage(true));
        }
    }
}
