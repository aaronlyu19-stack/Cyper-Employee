package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 同步资方还款计划
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardSyncFundRepayPlanProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        try {
            JSONObject reqJson = new JSONObject();
            JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            if (dataJsonResp == null) {
                dataJsonResp = new JSONObject();
            }
            dataJsonResp.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            dataJsonResp.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());

            String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid())
                    .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, openId);
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.ORDER_NO, stageOrder.getStageOrderNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJsonResp);
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())) {
                notifyResult.setRepayPlanList(repayPlanStoreResult.getPlans());
                return createSuccessProcessResult();
            }
            log.warn("{}还款计划返回异常，等待重试,请求参数:{}", notifyResult.getBank(), JSONObject.toJSONString(reqJson));
            return createPausedProcessResult("还款计划返回异常");
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
        }
        return createPausedProcessResult("还款计划返回异常");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
