package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Created by huangshimin on 2021-07-28.
 */
@Slf4j
@Service
public class HaiercfcOperatorDataBaseService extends OperatorDataBaseAdapter {


    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String HAIERCFC_SYNC_PLAN = "fundcore_async_update_repay_plan_v1";

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult repayResult = repayTransBo.getRepayResult();
        log.info("海尔同步还款计划：{}", JSONObject.toJSONString(repayTransBo));

        //还款失败的过滤
        if (!StatusEnum.SUCCESS.name().equals(repayResult.getStatus().name())) {
            return;
        }

        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);

        // 启用业务流，异步更新
        asyncUpdateActualAmount(repayTransBo, planNos);
    }

    /**
     * 异步同步真实还款金额
     */
    private void asyncUpdateActualAmount(RepayTransBo repayTransBo, List<Integer> planNos) {
        // 创建异步业务流repayAsyncUpdatePlanProcess
        String bizSerial = UUID.randomUUID().toString();

        bizFlowFactory.createBizFlow(HAIERCFC_SYNC_PLAN,
                bizSerial,
                Maps.newHashMap(),
                RepayTransBo.builder()
                        .bank(repayTransBo.getBank())
                        .stageNoList(repayTransBo.getStageNoList())
                        .orderNo(repayTransBo.getOrderNo())
                        .uid(repayTransBo.getUid())
                        .bizSerial(bizSerial)
                        .repayResult(repayTransBo.getRepayResult())
                        .bizSupport(BizSupportEnum.REPAY)
                        .loanNo(repayTransBo.getLoanNo())
                        .repayReq(repayTransBo.getRepayReq())
                        .assetId(repayTransBo.getAssetId())
                        .build());
    }

    @Override
    public String getBank() {
        return BankEnum.HAIERCFC.name();
    }
}
