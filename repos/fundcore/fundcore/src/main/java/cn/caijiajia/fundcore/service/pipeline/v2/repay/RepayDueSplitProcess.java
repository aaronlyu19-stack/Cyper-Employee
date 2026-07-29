package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 资方应分账金额计算
 *
 * @Author wangjingyuan
 * @Date 2020/6/16 5:50 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayDueSplitProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 还款计划更新
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            List<Integer> stageNos = repayTransBo.getStageNoList();
            Integer lastStageNo = stageNos.stream().max(Integer::compareTo).get();
            String orderNo = repayTransBo.getOrderNo();
            Integer amount = repayTransBo.getAmount();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(SplitAmountConstant.BANK_AMOUNT, "0");
            jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, "0");
            jsonObject.put(SplitAmountConstant.BANK_DUE_AMOUNT, amount);
            StagePlan stagePlanParam = new StagePlan();
            stagePlanParam.setExtraParam(jsonObject.toJSONString());
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria()
                    .andStageOrderNoEqualTo(orderNo)
                    .andStageNoEqualTo(lastStageNo)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateByExampleSelective(stagePlanParam, stagePlanExample);
            return next();
        } catch (Exception e) {
            log.warn("更新还款计划失败", e);
            return pause();
        }
    }
}
