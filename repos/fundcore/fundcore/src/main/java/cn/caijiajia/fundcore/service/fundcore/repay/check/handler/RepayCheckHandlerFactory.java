package cn.caijiajia.fundcore.service.fundcore.repay.check.handler;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2024/2/20.
 */
@Slf4j
@Component
public class RepayCheckHandlerFactory {

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected TransLogService transLogService;

    @Autowired
    protected CreditInfoService creditInfoService;

    @Autowired
    private Map<RepayCheckSceneTypeEnum, List<IFundConfigRepayChecks>> onlineRepayTypeEnumListMap;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private ConfigurationService configurationService;

    /**
     * 指定检查类
     *
     * @param repayTransBo
     * @param repayTypeEnum
     * @return
     */
    public Map<String, Integer> handlerRepayCheckByType(RepayTransBo repayTransBo, RepayCheckSceneTypeEnum repayTypeEnum) {
        if (!standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId())) {
            log.warn("资方{}未开启还款校验灰度, uid:{}", repayTransBo.getBank(), repayTransBo.getUid());
            return null;
        }
        RepayCheckContext repayCheckContext = buildCheckContext(repayTransBo);
        repayCheckContext.setRepayCheckSceneTypeEnum(Lists.newArrayList(repayTypeEnum));
        execute(repayTypeEnum, repayTransBo, repayCheckContext);

        return repayCheckContext.getResultMap();
    }


    /**
     * 开始处理还款校验逻辑
     *
     * @param repayTransBo
     */
    public Map<String, Integer> handlerRepayCheck(RepayTransBo repayTransBo) {
        // 还款检验灰度检查
        if (!standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId())) {
            log.warn("资方{}未开启还款校验灰度, uid:{}", repayTransBo.getBank(), repayTransBo.getUid());
            return null;
        }

        try {
            // 构建还款检查上下文
            RepayCheckContext repayCheckContext = buildCheckContext(repayTransBo);

            List<RepayCheckSceneTypeEnum> handlerTypes = Arrays.stream(RepayCheckSceneTypeEnum.values()).sorted(Comparator.comparingInt(RepayCheckSceneTypeEnum::getSort)).collect(Collectors.toList());

            // 一个还款类型配置多个实现类的原因，防止后续优化，可直接改为不生效即可
            // 1.遍历所有的还款校验
            // 2.校验全部support通过，否则抛异常
            // 3.根据是否生效，获取需要处理的所有类
            List<RepayCheckSceneTypeEnum> repayCheckSceneTypeEnumList = handlerTypes.stream().filter(type -> {
                List<IFundConfigRepayChecks> iFundConfigRepayChecks = onlineRepayTypeEnumListMap.get(type);
                if (CollectionUtils.isEmpty(iFundConfigRepayChecks)) {
                    log.warn("{}, 未找到处理类，当前业务流水号:{}", type.name(), repayTransBo.getBizSerial());
                    return false;
                }
                return iFundConfigRepayChecks.stream().allMatch(check -> check.support(repayTransBo, repayCheckContext));
            }).collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(repayCheckSceneTypeEnumList)) {
                repayCheckContext.setRepayCheckSceneTypeEnum(repayCheckSceneTypeEnumList);
                for (RepayCheckSceneTypeEnum repayCheckSceneTypeEnum : repayCheckSceneTypeEnumList) {
                    execute(repayCheckSceneTypeEnum, repayTransBo, repayCheckContext);
                }
            }

            return repayCheckContext.getResultMap();
        } catch (Exception e) {
            log.warn("还款流水号:{}, 还款检查失败，原因为:{}", repayTransBo.getBizSerial(), e.getMessage());
            throw e;
        }
    }

    /**
     * 构造还款校验context
     *
     * @param repayTransBo
     * @return
     */
    private RepayCheckContext buildCheckContext(RepayTransBo repayTransBo) {
        RepayCheckContext repayCheckContext = new RepayCheckContext();
        // 订单信息
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        repayCheckContext.setStageOrder(order);
        // 所有分期计划 group by stageNo
        List<StagePlan> allRepayPlan = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getOrderNo());
        Map<Integer, StagePlan> stagePlanMap = allRepayPlan.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
        repayCheckContext.setStagePlanMap(stagePlanMap);
        // 当前还款的分期
        List<StagePlan> curRepayPlan = allRepayPlan.stream().filter(plan -> repayTransBo.getStageNoList().contains(plan.getStageNo())).sorted(Comparator.comparingInt(StagePlan::getStageNo)).collect(Collectors.toList());
        repayCheckContext.setCurRepayPlan(curRepayPlan);

        // 获取还款环节校验配置
        repayCheckContext.setFundConfigFundRepayRule(repayTransBo.getFundConfigFundRepayRule() == null
                ? queryRepayRule(order.getFund(), order.getAssetId()) : repayTransBo.getFundConfigFundRepayRule());


        repayCheckContext.setResultMap(new HashMap<>());

        FundsPartner fundsPartner = configurationService.getFundsPartner(order.getFund(), order.getAssetId());
        repayCheckContext.setAssetsAttribute(fundsPartner.getAssetsAttribute());
        return repayCheckContext;
    }

    /**
     * 获取还款规则，如果为空，需要抛还款异常
     *
     * @param fund
     * @param assetId
     * @return
     */
    private FundConfigFundRepayRule queryRepayRule(String fund, String assetId) {
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(fund, assetId);
        if (fundConfigFundRepayRule == null) {
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "获取还款规则异常");
        }
        return fundConfigFundRepayRule;

    }

    /**
     * 执行还款检查逻辑
     *
     * @param repayCheckSceneTypeEnum
     * @param repayTransBo
     * @param repayCheckContext
     */
    private void execute(RepayCheckSceneTypeEnum repayCheckSceneTypeEnum, RepayTransBo repayTransBo, RepayCheckContext repayCheckContext) {
        try {
            IFundConfigRepayChecks repayCheck = onlineRepayTypeEnumListMap.get(repayCheckSceneTypeEnum).stream().filter(check -> check.isEnable(repayTransBo)).findFirst().orElse(null);

            // 正常只会符合一种还款场景
            if (repayCheck == null) {
                log.warn("bizSerial:{}, 未找到处理类", repayTransBo.getBizSerial());
                return;
            }

            log.warn("开始处理bizSerial:{}, 还款类型为:{}", repayTransBo.getBizSerial(), repayCheckSceneTypeEnum.getMsg());
            repayCheck.repayCheck(repayTransBo, repayCheckContext);
        } catch (CjjClientException e) {
            log.warn("还款流水号：{}还款校验失败，失败原因为:{}", repayTransBo.getBizSerial(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.warn("还款流水号：{}还款校验失败，失败原因为:{}", repayTransBo.getBizSerial(), e.getMessage());
            throw e;
        }
    }
}
