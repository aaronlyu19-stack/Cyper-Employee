package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductBatchManage;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BatchDeductSubmitStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductBatch;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.service.ADFunctions;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 提交扣款
 * @author: moruihai
 * @create: 2021-08-03 11:09
 **/

@Service("manualDeductSubmitDeductProcess")
@Slf4j
public class ManualDeductSubmitDeductProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private Configs configs;
    @Autowired
    private CheckCommonService checkCommonService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private ManualDeductBatchManage manualDeductBatchManage;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        log.info("manualDeductSubmitDeductProcess, deductNo = {}", manualDeductContext.getDeductNo());
        // 重新校验repayfront，主要是防止打包扣款情况
        boolean skipCheckRepayfront = checkCommonService.skipCheckRepayfront(manualDeductContext.getOrdersInfoList(), manualDeductContext.getCurrentSplitFactBo(), RepayWay.MANUAL_DEDUCT);
        if (!skipCheckRepayfront) {
            log.info("调用账务检验 bizserial[{}]", manualDeductContext.getDeductNo());
            checkRepayfront(manualDeductContext);
        }

        String key = adFunctions.getDeductCardCntnKey(manualDeductContext.getRepayApplySubmitReq().getPayItemList().get(0).getPayInstrumentNo(), DateUtil.conver2Str(new Date()));
        try {
            distributedLock.lock(key);
            Long deductNum = getDeductCardNum(key);
            if (deductNum >= configs.getManualDeductConfigBo().getCardMaxDeductNum()) {
                throw new CjjClientException(12001, "扣款卡次数超过当天阀值");
            }
            RepayApplySubmitReq repayApplySubmitReq = manualDeductContext.getRepayApplySubmitReq();
            // 贷后批量接口推送的数据，调度的频率较高，提交RE前加入防并发校验
            bachDataCheckStatus(manualDeductContext);
            // 提交RE扣款
            RepayApplySubmitResp repayApplySubmitResp = repayFeignClientProxy.repayApply(repayApplySubmitReq);
            manualDeductContext.setRepayApplySubmitResp(repayApplySubmitResp);
            if (repayApplySubmitResp != null && !repayApplySubmitResp.getStatus().isInitAbort()) {
                // 状态
                ManualDeductResultEnum manualDeductResultEnum = manualDeductCommonService.convertDeductResult(manualDeductContext.getRepayApplySubmitResp().getStatus());
                String errorMsg = null;
                if (ManualDeductResultEnum.FAILURE.equals(manualDeductResultEnum)) {
                    errorMsg = StringUtils.left(manualDeductContext.getRepayApplySubmitResp().getDesc(), 120);
                }
                //manual_deduct_data_record
                ManualDeductDataRecord manualDeductDataRecord = manualDeductCommonService.buildManualDeductDataRecord(manualDeductContext, manualDeductResultEnum, errorMsg);
                // manual_deduction_flow
                String status = manualDeductContext.getRepayApplySubmitResp().getStatus().name();
                String caption = manualDeductContext.getRepayApplySubmitResp().getStatus().getCaption();
                List<ManualDeductionFlow> manualDeductionFlows = manualDeductCommonService.buildManualDeductionFlow(manualDeductContext, status, caption);
                //保存提交信息
                manualDeductCommonService.saveManualDeductSubmitInfo(manualDeductDataRecord, manualDeductionFlows);
            } else {
                throw new CjjClientException(12001, repayApplySubmitResp == null ? "还款申请返回异常!" : repayApplySubmitResp.getDesc());
            }

        } catch (Exception e) {
            log.warn("处理发生错误:", e);
            manualDeductContext.setCurrentManualDeductResultEnum(ManualDeductResultEnum.SUBMIT_RE_FAILURE);
            throw new CjjClientException(12001, e.getMessage());
        } finally {
            distributedLock.unlock(key);
        }
        return createSuccessProcessResult();
    }

    /**
     * 重新校验repayfront，主要是防止打包扣款情况
     *
     * @param manualDeductContext
     */
    private void checkRepayfront(ManualDeductContext manualDeductContext) {
        try {
            // 需要重新调用repayfront 进行规则校验，防止逾期查询，包含逾期与未到期打包还款，拆单后需要重新校验
            trailCallRepayFront(manualDeductContext, manualDeductContext.getRepayApplySubmitReq());
        } catch (Exception e) {
            if (manualDeductContext.getIsSettlePlan() != null && manualDeductContext.getIsSettlePlan()) {
                // 当前处理的分期是否结清分期，如果是repayfront校验未通过需要插入一条历史数据
                String errorMsg = StringUtils.left(e.getMessage(), 120);
                //manual_deduct_data_record
                ManualDeductDataRecord manualDeductDataRecord = manualDeductCommonService.buildManualDeductDataRecord(manualDeductContext, ManualDeductResultEnum.FAILURE, errorMsg);
                // manual_deduction_flow
                String status = RepayStatus.FAILURE.name();
                //保存提交信息
                List<ManualDeductionFlow> manualDeductionFlows = manualDeductCommonService.buildManualDeductionFlow(manualDeductContext, status, errorMsg);
                manualDeductCommonService.saveManualDeductSubmitInfo(manualDeductDataRecord, manualDeductionFlows);
                log.info("manualDeductContext.getIsSettlePlan() = true, 插入记录成功");
            }
            throw e;
        }
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitDeductProcess;
    }


    /**
     * 调repayfront
     *
     * @param manualDeductContext
     */
    public void trailCallRepayFront(ManualDeductContext manualDeductContext, RepayApplySubmitReq repayApplySubmitReq) {
        // 试算结果
        List<TrailPlanInfoBo> trailPlanInfoBos = manualDeductContext.getTrailPlanInfoBos();
        Map<String, TrailPlanInfoBo> trailPlanMap = trailPlanInfoBos.stream().collect(Collectors.toMap(TrailPlanInfoBo::getStagePlanNo, Function.identity()));

        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
        Map<String, List<RepayApplySubmitReq.StagePlanItem>> listMap = repayApplySubmitReq.getStagePlanItemList()
                .stream().collect(Collectors.groupingBy(RepayApplySubmitReq.StagePlanItem::getStageOrderNo));
        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        listMap.forEach((k, v) -> {
            RepayOrderVo vo = new RepayOrderVo();
            vo.setUid(ordersInfoMap.get(k).getUid());
            vo.setOrderNo(k);
            vo.setAssetId(ordersInfoMap.get(k).getAssetId());
            vo.setBank(ordersInfoMap.get(k).getBank());
            List<StagePlanVo> stagePlanVos = v.stream().map(it -> {
                String stagePlanNo = it.getStagePlanNo();
                TrailPlanInfoBo trailPlanInfoBo = trailPlanMap.get(stagePlanNo);
                StagePlanVo planVo = new StagePlanVo();
                planVo.setPlanNo(stagePlanNo);
                planVo.setStageNo(planInfoMap.get(stagePlanNo).getStageNo());
                if (trailPlanInfoBo != null) {
                    planVo.setLeftAmount(trailPlanInfoBo.getTotalLeftAmount());
                    planVo.setRepayAmount(trailPlanInfoBo.getTrailLeftAmount());
                    // 担保费
                    planVo.setWarrantyFee(trailPlanInfoBo.getLeftWarrantyFee());
                    // 内部担保费
                    planVo.setWarrantyFeeIn(trailPlanInfoBo.getInLeftWarrantyFee());
                    // 外部担保费
                    planVo.setWarrantyFeeOut(trailPlanInfoBo.getOutLeftWarrantyFee());
                    // 提前结清手续费
                    planVo.setEarlySettleFee(trailPlanInfoBo.getLeftEarlySettleFee());
                    // 本金
                    planVo.setPrincipal(trailPlanInfoBo.getLeftPrincipal());
                    // 剩余本金
                    planVo.setLeftPrincipalAfterRepay(trailPlanInfoBo.getLeftPrincipalAfterRepay());
                }
                return planVo;
            }).collect(Collectors.toList());
            vo.setStagePlanVos(stagePlanVos);
            repayOrderVoList.add(vo);
        });
        log.info("manualDeductSubmitDeductProcess, 试算提交调用repayCheckV2_0_0, 请求参数 = {}", JSON.toJSONString(repayOrderVoList));
        checkCommonService.callRepayFront(RepayWay.MANUAL_DEDUCT, repayOrderVoList);
    }

    /**
     * 贷后批量接口推送的数据，数据调度的频率较高，加入防并发校验
     *
     * @param manualDeductContext
     */
    private void bachDataCheckStatus(ManualDeductContext manualDeductContext) {
        String uid = manualDeductContext.getUid();
        String batchNo = manualDeductContext.getBatchNo();
        Long batchId = manualDeductContext.getBatchId();
        log.info("batchNo = {}, batchId = {}", batchNo, batchId);
        if (StringUtils.isBlank(batchNo) || Objects.isNull(batchId)) {
            return;
        }
        String redisKey = String.format(Constants.MANUAL_BATCH_KEY, batchId);
        try {
            distributedLock.lock(redisKey);
            // 校验重复提交
            ManualDeductBatch manualDeductBatch = manualDeductBatchManage.queryBachNoById(batchId);
            String str = String.format("批次id = %s", batchId);
            Checker.checkAndThrowException(Objects.isNull(manualDeductBatch), str + "，不存在");
            if (BatchDeductSubmitStatusEnum.isFinalStatus(manualDeductBatch.getHandleStatus())) {
                throw new CjjClientException(9999, str + "重复提交");
            }
            // 校验是否锁单
            checkOrderNoStatus(uid, manualDeductBatch.getOrderNo());
        } catch (Exception e) {
            log.info("bachDataCheckStatus异常：", e);
            throw e;
        } finally {
            distributedLock.unlock(redisKey);
        }

    }

    /**
     * 校验是否锁单
     * @param uid
     * @param orderNo
     */
    private void checkOrderNoStatus(String uid, String orderNo) {
        TNQBillRespFeign tnqBillRespFeign = tnqBillClientProxy.findByUidOrOrder(uid, Collections.singletonList(orderNo), RangeType.T);
        LoanInfoNewItemFeign loanInfoNewItemFeign = tnqBillRespFeign.getLoanList().get(0);
        // 如果分期处理还款中，需要继续等待
        List<LoanTermNewItemFeign> collect = loanInfoNewItemFeign.getTermList()
                .stream().filter(o -> Constants.PAY_FLAG.equals(o.getPayFlag()))
                .collect(Collectors.toList());
        Checker.checkAndThrowException(CollectionUtils.isNotEmpty(collect), String.format("%s, 订单正在还款中，稍后再试", orderNo));
    }

}
