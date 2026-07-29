package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.service.ADFunctions;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 提交扣款流程-提交扣款-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:22 下午
 */
@Slf4j
@Service("enjoySubmitDeductProcess")
public class EnjoySubmitDeductProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ADFunctions adFunctions;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;
    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-提交扣款-节点, EnjoySubmitDeductProcess = {}", processContext.getBizSerial());
        RepayApplySubmitReq repayApplySubmitReq = buildRepayApply(enjoyManualDeductContext);
        log.info("组装RE扣款参数 repayApplySubmitReq = {}", JSON.toJSONString(repayApplySubmitReq));
        enjoyManualDeductContext.setDeductExecNo(repayApplySubmitReq.getBizSerial());
        enjoyManualDeductContext.setRepayApplySubmitReq(repayApplySubmitReq);
        // 扣款处理
        String key = adFunctions.getDeductCardCntnKey(repayApplySubmitReq.getPayItemList().get(0).getPayInstrumentNo(), DateUtil.conver2Str(new Date()));
        try {
            distributedLock.lock(key);
            // 获取订单信息
            List<LoanInfoNewItemFeign> orderNoInfoTnqBill = enjoyCommonService.getOrderNoInfoTnqBill(enjoyManualDeductContext.getOrderNoList());
            enjoyManualDeductContext.setOrderNoInfoTnqBill(orderNoInfoTnqBill);
            Long deductNum = getDeductCardNum(key);
            if (deductNum >= configs.getManualDeductConfigBo().getCardMaxDeductNum()) {
                throw new CjjClientException(12001, "扣款卡次数超过当天阀值");
            }
            // 根据uid、账单号获取扣款类型
            String deductQueryType = enjoyCommonService.getDeductQueryType(enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getStmtNoList());
            RepayApplySubmitResp repayApplySubmitResp = repayFeignClientProxy.repayApply(repayApplySubmitReq);
            enjoyManualDeductContext.setRepayApplySubmitResp(repayApplySubmitResp);
            if (repayApplySubmitResp != null && !repayApplySubmitResp.getStatus().isInitAbort()) {
                ManualDeductResultEnum manualDeductResultEnum = manualDeductCommonService.convertDeductResult(repayApplySubmitResp.getStatus());
                String errorMsg = null;
                if (ManualDeductResultEnum.FAILURE.equals(manualDeductResultEnum)) {
                    errorMsg = StringUtils.left(repayApplySubmitResp.getDesc(), 120);
                }
                // 组装 manual_deduct_data_record
                ManualDeductDataRecord manualDeductDataRecord = manualDeductCommonService.buildManualDeductDataRecord(enjoyManualDeductContext, repayApplySubmitReq, deductQueryType, manualDeductResultEnum, errorMsg);
                // 组装 manual_deduction_flow
                List<ManualDeductionFlow> manualDeductionFlows = manualDeductCommonService.buildManualDeductionFlow(enjoyManualDeductContext, repayApplySubmitReq, orderNoInfoTnqBill, repayApplySubmitResp.getStatus().name(), repayApplySubmitResp.getStatus().getCaption());
                //保存提交信息
                manualDeductCommonService.saveManualDeductSubmitInfoV2(manualDeductDataRecord, manualDeductionFlows);
            } else {
                throw new CjjClientException(12001, repayApplySubmitResp == null ? "还款申请返回异常!" : repayApplySubmitResp.getDesc());
            }

        } catch (Exception e) {
            log.warn("enjoySubmitDeductProcess 处理发生错误:", e);
            enjoyManualDeductContext.setCurrentManualDeductResultEnum(ManualDeductResultEnum.SUBMIT_RE_FAILURE);
            throw new CjjClientException(12001, e.getMessage());
        } finally {
            distributedLock.unlock(key);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoySubmitDeductProcess;
    }

    /**
     * 组装RE扣款请求
     *
     * @param enjoyManualDeductContext
     * @return
     */
    private RepayApplySubmitReq buildRepayApply(EnjoyManualDeductContext enjoyManualDeductContext) {
        List<EnjoyTrailBO> enjoyTrailRespList = enjoyManualDeductContext.getEnjoyTrailRespList();
        List<String> stmtNoList = enjoyTrailRespList.stream().map(EnjoyTrailBO::getStmtNo).distinct().collect(Collectors.toList());
//        int repayAmount = enjoyManualDeductContext.getEnjoyTrailRespList().stream().mapToInt(value -> IntegerUtil.nullToZeroInt(value.getRepayAmount())).sum();
        Map<String, String> extInfoMap = Maps.newHashMapWithExpectedSize(4);

        // 扩展字段增加扣款类型  全额扣款 or 部分扣款
        String value = enjoyManualDeductContext.getPartRepay() ? cn.caijiajia.accountingoperation.common.constants.Constants.MANUAL_PARTIAL_DEDUCT : cn.caijiajia.accountingoperation.common.constants.Constants.MANUAL_DEDUCT_ALL;
        extInfoMap.put(cn.caijiajia.accountingoperation.common.constants.Constants.MANUAL_DEDUCT_TYPE, value);

        // 组装还款分期列表
        int repayAmount = 0;
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (EnjoyTrailBO orderInfo : enjoyTrailRespList) {
            String orderNo = orderInfo.getOrderNo();
            int trailRepayAmount = IntegerUtil.nullToZeroInt(orderInfo.getRepayAmount());

            RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
            stagePlanItem.setPayType(PayType.DEBIT_CARD);
            //试算实际要还的金额
            stagePlanItem.setAmount(trailRepayAmount);
            stagePlanItem.setStageOrderNo(orderNo);
            stagePlanItem.setOrderNo(orderNo);
            stagePlanItem.setStagePlanNo(orderInfo.getTermId());
            stagePlanItem.setStageNo(orderInfo.getTermNo());
            stagePlanItems.add(stagePlanItem);
            repayAmount += trailRepayAmount;
        }

        // 支付信息列表
        List<RepayApplySubmitReq.PayItem> payItems = Lists.newArrayList();
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayType(PayType.DEBIT_CARD);
        // 扣款卡id
        payItem.setPayInstrumentNo(enjoyManualDeductContext.getSubmitReq().getDeductCardId());
        payItem.setPayAmount(repayAmount);
        payItems.add(payItem);

        RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();
        repayApplySubmitReq.setUid(enjoyManualDeductContext.getUid());
        repayApplySubmitReq.setRequestSource(Constants.SYSTEMNAME);
        repayApplySubmitReq.setBizSerial(UUID.randomUUID().toString());
        repayApplySubmitReq.setRepayAmount(repayAmount);
        repayApplySubmitReq.setRepayType(RepayType.BY_AMOUNT);
        repayApplySubmitReq.setRepayWay(RepayWay.MANUAL_DEDUCT);
        repayApplySubmitReq.setBillNoList(stmtNoList);
        repayApplySubmitReq.setSceneCode(enjoyManualDeductContext.getSceneCode());
        repayApplySubmitReq.setStagePlanItemList(stagePlanItems);
        repayApplySubmitReq.setPayItemList(payItems);
        repayApplySubmitReq.setExtInfoMap(extInfoMap);
        return repayApplySubmitReq;
    }

}
