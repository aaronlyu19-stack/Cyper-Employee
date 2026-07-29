package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 说明：检查是否提前多期还款， 如果在配置fundcore_pre_repay_check_config中对应资方加入了MULTI_STAGE，
 * 在用户发生提前多期还款，会进行校验，并将结果保存在参数传入的resultMap中，如果没有配置，则在提前多期还款时，抛出异常。
 */
@Slf4j
@Service
public class CheckMultiStageCommonService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        StagePlan lastStagePlan = stagePlans.get(stagePlans.size() - 1);
        final boolean overdue = resultMap.containsKey(RepayCheckEnum.OVERDUE.toString());
        final boolean notLastStage = Integer.compare(lastStagePlan.getStageNo(), stagePlans.get(0).getTotalStage()) < 0;
        if (!overdue && plans.size() > 1 && notLastStage) {
            if (needMultiStageCheck(stagePlans)) {
                if (!checkItems.contains(RepayCheckEnum.MULTI_STAGE.toString())) {
                    log.warn("stageOrderNo:{},还款参数:{}, 不能提前多期还款", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                    throw CommonExceptionFactory.multiStageRepayException;
                }
            }
            resultMap.putIfAbsent(RepayCheckEnum.MULTI_STAGE.toString(), 1);
        }
    }

    private boolean needMultiStageCheck(List<StagePlan> stagePlans) {
        try {
            StagePlan stagePlan = stagePlans.get(0);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            if (stageOrder != null && AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId()) && BankEnum.FMBANK.toString().equals(stageOrder.getFund())) {
                return false;
            }
        } catch (Exception e) {
            log.warn("提前多期还款参数获取异常", e);
        }
        return true;
    }
}
