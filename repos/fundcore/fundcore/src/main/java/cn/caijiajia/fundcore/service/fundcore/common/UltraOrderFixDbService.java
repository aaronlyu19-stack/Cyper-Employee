package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.UltraOrderRebuildReq;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.mapper.UltraOrderFixLogMapper;
import cn.caijiajia.fundcore.mapper.UltraOrderFixMapper;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 与数据库有关的操作服务类
 *
 * @Author wangjingyuan
 * @Date 2020-03-06 17:55
 * @Version 1.0
 **/
@Slf4j
@Service
public class UltraOrderFixDbService extends BaseDbService {

    private static final String ULTRA_ORDER_BIZ_KEY = "fundcore_standard_ultra_order";

    @Autowired
    private Configs configs;
    @Autowired
    private UltraOrderFixLogMapper ultraOrderFixLogMapper;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private UltraOrderFixMapper ultraOrderFixMapper;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    /**
     * 数据如果存在则返回已存在的数据，如果不存在则执行插入
     *
     * @param req
     * @return
     */
    @Transactional
    public UltraOrderFixLog insertFixLogOrGet(UltraOrderResetStatusReq req) {
        UltraOrderFixLogExample example = new UltraOrderFixLogExample();
        initUltraOrderFixLogExampleCriteria().apply(example).andBizSerialEqualTo(req.getBizSerial());
        List<UltraOrderFixLog> logs = ultraOrderFixLogMapper.selectByExample(example);
        if (logs != null && logs.size() > 0) {
            return logs.get(0);
        } else {
            // 检查订单号是否已存在相关记录
            UltraOrderFixLogExample exampleByStageOrder = new UltraOrderFixLogExample();
            initUltraOrderFixLogExampleCriteria().apply(exampleByStageOrder).andStageOrderNoEqualTo(req.getStageOrderNo());
            List<UltraOrderFixLog> logsByStageOrder = ultraOrderFixLogMapper.selectByExample(exampleByStageOrder);
            // 查询是否已存在成功的记录
            UltraOrderFixLog successLog = logsByStageOrder.stream()
                    .filter(log -> StatusEnum.SUCCESS.name().equalsIgnoreCase(log.getStatus()))
                    .findAny().orElse(null);
            // 如果已存在通过其他请求成功的记录则抛出异常
            if (successLog != null) {
                log.info("业务流水{}无法继续发起：已通过业务流水{}设置为成功", req.getBizSerial(), successLog.getBizSerial());
                throw new CjjClientException(ErrorResponse.RESPONSE_ERROR_CODE, "订单已修复成功，无法重复处理");
            } else {
                // 执行插入操作
                UltraOrderFixLog newLog = new UltraOrderFixLog();
                newLog.setBank(req.getBank());
                newLog.setBizSerial(req.getBizSerial());
                newLog.setStageOrderNo(req.getStageOrderNo());
                newLog.setStageOrderNoNew(req.getNewStageOrderNo());
                newLog.setStatus(StatusEnum.INIT.name());
                newLog.setUid(req.getUid());
                ultraOrderFixLogMapper.insertSelective(newLog);
                return newLog;
            }
        }
    }

    /**
     * 修复超放订单
     *
     * @param req
     * @param log
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public UltraOrderFixLog fixUltraOrderFlow(UltraOrderResetStatusReq req, UltraOrderFixLog log) {

        // 恢复订单状态为UNKOWN
        // 恢复trans_log为UNKOWN
        updateNewStageOrderNoAndStatus(req, StagePlanStatusEnum.UNKNOWN.name());

        // 如果有还款计划存在，更新还款计划表订单号
        stagePlanService.replaceStagePlanNo(req.getNewStageOrderNo(), req.getStageOrderNo());

        StageOrder curOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(req.getNewStageOrderNo());

        handleUltraOrder(curOrder, req, false);

        return log;
    }

    private void handleUltraOrder(StageOrder curOrder, UltraOrderResetStatusReq req, boolean isLightFund) {
        String lendBizKey = configs.getLendBsKey().get(req.getBank());
        buildUltraOrderFlow(req, curOrder, lendBizKey, isLightFund);

        // 设置UltraOrderFixLog为SUCCESS或FAILED
        UltraOrderFixLogExample ultraExample = new UltraOrderFixLogExample();
        initUltraOrderFixLogExampleCriteria().apply(ultraExample).andBizSerialEqualTo(req.getBizSerial());
        UltraOrderFixLog successLog = new UltraOrderFixLog();
        successLog.setStatus(StatusEnum.SUCCESS.name());
        successLog.setAssetId(curOrder.getAssetId());
        ultraOrderFixLogMapper.updateByExampleSelective(successLog, ultraExample);
    }

    public void buildUltraOrderFlow(UltraOrderResetStatusReq req, StageOrder stageOrder, String lendBizKey, boolean isLightFund) {
        LendForm lendForm = new LendForm();
        lendForm.setBank(stageOrder.getFund());
        lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
        lendForm.setAssetId(stageOrder.getAssetId());
        lendForm.setDebitCardNo(stageOrder.getLendCardNo());
        lendForm.setCreditCardNo(stageOrder.getLendCardNo());
        lendForm.setUid(stageOrder.getUid());
        lendForm.setBizSerial(stageOrder.getBizSerial());
        lendForm.setTotalStage(stageOrder.getTotalStage());
        lendForm.setAmount(stageOrder.getAmount());
        lendForm.setAnnualFeeRate(stageOrder.getInterestRate());
        lendForm.setAccountNo(stageOrder.getAccountNo());
        lendForm.setBizType(stageOrder.getBizType());
        lendForm.setProduct(stageOrder.getProduct());

        // 优先从stage_order中获取resp_info，否则重新构建
        LendProcessParam lendProcess = StringUtils.isNotBlank(stageOrder.getRespInfo()) ? JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class) : buildLendProcessParam(stageOrder);

        // 构建数据json
        JSONObject dataJson = buildDataJson(stageOrder);

        LendTransBo lendTransBo = LendTransBo.builder()
                .lendForm(lendForm)
                .lendProcess(lendProcess)
                .bank(stageOrder.getFund())
                .assetId(lendForm.getAssetId())
                .dataJson(dataJson)
                .bizSupport(BizSupportEnum.LEND)
                .assetId(stageOrder.getAssetId())
                .isUltraOrderFixProcess(true)
                .isLightOrderFixProcess(isLightFund)
                .UltraOrderLoanInterestStartDate(req.getLoanInterestStartDate())
                .build();
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(DecisionInputConstant.FACT_CHECK_IS_FUND_STANDARD, lendBizKey.startsWith("fundcore_standard") ? YesNoEnum.YES : YesNoEnum.NO);
        facts.put(DecisionInputConstant.FACT_IS_ULTRA_ORDER_FIX_PROCESS, YesNoEnum.YES);
        bizFlowFactory.runBizFlow(stageOrder.getFund(), ULTRA_ORDER_BIZ_KEY,
                req.getBizSerial(), facts, lendTransBo);
    }

    /**
     * 构建数据json
     * @param stageOrder 订单
     * @return 数据json
     */
    private JSONObject buildDataJson(StageOrder stageOrder) {
        JSONObject dataJson = new JSONObject();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(stageOrder.getUid(), stageOrder.getFund(), stageOrder.getAssetId(), null);
        dataJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
        return dataJson;
    }

    private LendProcessParam buildLendProcessParam(StageOrder stageOrder) {
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        String responseInfo = creditInfo != null ? creditInfo.getResponseInfo() : null;
        CreditApplyResult creditApplyResult = StringUtils.isNotBlank(responseInfo) ? JSONObject.parseObject(creditInfo.getResponseInfo(), CreditApplyResult.class) : new CreditApplyResult();
        String creditApplyNo = StringUtils.isNotBlank(stageOrder.getCreditApplyNo()) ? stageOrder.getCreditApplyNo() : Objects.isNull(creditInfo) ? null : creditInfo.getRsv1();
        return LendProcessParam.builder()
                .stageOrder(stageOrder.getStageOrderNo())
                .applyNo(stageOrder.getTransSerial())
                .lendResult(QuotaHandleResult.builder()
                        .applyNo(stageOrder.getTransSerial())
                        .build())
                .creditResult(creditApplyResult)
                .creditApplyNo(creditApplyNo)
                .build();
    }

    /**
     * 根据业务流水号查询订单信息
     *
     * @param bizSerial
     * @return
     */
    public UltraOrderFixLog queryUltraOrderFixLog(String bizSerial) {
        UltraOrderFixLogExample example = new UltraOrderFixLogExample();
        initUltraOrderFixLogExampleCriteria().apply(example).andBizSerialEqualTo(bizSerial);
        List<UltraOrderFixLog> logs = ultraOrderFixLogMapper.selectByExample(example);
        return logs.stream().findAny().orElse(null);
    }

    /**
     * 设置log为失败
     *
     * @param bizSerial
     * @param ex
     */
    public void fail(String bizSerial, Exception ex) {
        CjjClientException eCjj;
        if (!(ex instanceof CjjClientException)) {
            eCjj = new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, ex.getMessage());
        } else {
            eCjj = (CjjClientException) ex;
        }
        // 修改日志为失败并记录错误信息
        UltraOrderFixLogExample example = new UltraOrderFixLogExample();
        initUltraOrderFixLogExampleCriteria().apply(example).andBizSerialEqualTo(bizSerial);
        UltraOrderFixLog log = new UltraOrderFixLog();
        log.setStatus(StatusEnum.FAIL.name());
        log.setRetCode(String.valueOf(eCjj.getCode()));
        String retMessage = Strings.isNullOrEmpty(eCjj.getMessage()) ? "未知异常" : eCjj.getMessage();
        retMessage = retMessage.substring(0, retMessage.length() > 200 ? 200 : retMessage.length());
        log.setRetMsg(retMessage);
        ultraOrderFixLogMapper.updateByExampleSelective(log, example);
    }

    /**
     * 获取订单及状态对应的所有记录
     *
     * @param stageOrderNo
     * @param curStatus
     * @return
     */
    public List<UltraOrderFixLog> queryUltraOrderFixLog(String stageOrderNo, StatusEnum curStatus) {
        UltraOrderFixLogExample example = new UltraOrderFixLogExample();
        initUltraOrderFixLogExampleCriteria().apply(example).andStageOrderNoEqualTo(stageOrderNo).andStatusEqualTo(curStatus.name());
        return ultraOrderFixLogMapper.selectByExample(example);
    }

    /**
     * 重新创建订单
     *
     * @param req
     */
    @Transactional
    public void rebuildOrder(UltraOrderRebuildReq req, Consumer consumer) {
        // 更新订单表订单号
        stageOrderService.replaceStageOrderNo(req.getNewStageOrderNo(), req.getStageOrderNo());
        // 更新还款计划表订单号
        stagePlanService.replaceStagePlanNo(req.getNewStageOrderNo(), req.getStageOrderNo());
        // 更新业务流水表订单号
        transLogService.replaceStageOrderNo(req.getNewStageOrderNo(), req.getStageOrderNo());

        // 更新修复订单日志表
        UltraOrderFixLogExample ultraExample = new UltraOrderFixLogExample();
        initUltraOrderFixLogExampleCriteria().apply(ultraExample).andStageOrderNoEqualTo(req.getStageOrderNo()).andStatusEqualTo(StatusEnum.SUCCESS.name());
        UltraOrderFixLog ultraOrderFixLog = new UltraOrderFixLog();
        ultraOrderFixLog.setStageOrderNoNew(req.getNewStageOrderNo());
        ultraOrderFixLogMapper.updateByExampleSelective(ultraOrderFixLog, ultraExample);
        // 执行指定内容
        consumer.accept(req);
    }

    private int updateNewStageOrderNoAndStatus(UltraOrderResetStatusReq req, String orderStatus) {
        String newStageOrderNo = req.getNewStageOrderNo();
        String stageOrderNo = req.getStageOrderNo();
        String bank = req.getBank();
        int orderNum = ultraOrderFixMapper.updateUltraStageOrder(newStageOrderNo, stageOrderNo, bank, orderStatus);
        int transLogNum = ultraOrderFixMapper.updateUltraTransLog(newStageOrderNo, stageOrderNo, bank, orderStatus);

        return orderNum + transLogNum;
    }

    @Transactional(rollbackFor = Exception.class)
    public UltraOrderFixLog fixUltraLightOrderFlow(UltraOrderResetStatusReq req, UltraOrderFixLog log) {
        StageOrder curOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(req.getStageOrderNo());
        if (Lists.newArrayList(StageOrderStatus.LENDING.toString()).contains(req.getOrderStatus())) {
            ultraOrderFixMapper.updateUltraStageOrder(curOrder.getStageOrderNo(), curOrder.getStageOrderNo(), curOrder.getFund(), StageOrderStatus.UNKNOWN.toString());
            handleUltraOrder(curOrder, req, true);
        } else {
            ultraOrderFixMapper.updateUltraStageOrder(curOrder.getStageOrderNo(), curOrder.getStageOrderNo(), curOrder.getFund(), req.getOrderStatus());
            if (StageOrderStatus.PAY_OFF.toString().equals(req.getOrderStatus())) {
                // 修改分期
                List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(curOrder.getStageOrderNo());
                stagePlanByStageOrderNo.stream().filter(stagePlan -> StageOrderStatus.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList()).forEach(plan -> {
                    StagePlan updatePlan = new StagePlan();
                    updatePlan.setId(plan.getId());
                    //更新资方还款时间，还呗还款时间
                    updatePlan.setFundRepaidTime(new Date());
                    updatePlan.setHbRepaidTime(new Date());
                    updatePlan.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                    updatePlan.setHbStatus(StageOrderStatus.PAY_OFF.toString());
                    stagePlanService.updateByPrimaryKeySelective(updatePlan);
                });
            } else {
                stagePlanService.deletePlansByOrderNo(curOrder.getStageOrderNo());
                repayPlanService.deletePlansByOrderNo(curOrder.getStageOrderNo());
                repayPlanSnapshotService.deletePlansByOrderNo(curOrder.getStageOrderNo());
                updateLendTransLog2Failed(curOrder.getStageOrderNo());
            }

        }

        return log;
    }

    /**
     * 将置为失败的订单放款流水的状态也置为失败
     * @param stageOrderNo 订单号
     */
    private void updateLendTransLog2Failed(String stageOrderNo) {
        TransLog transLog = transLogService.getByOrderNoAndType(stageOrderNo, TranType.LEND.toString());
        if (Objects.isNull(transLog)) {
            log.warn("订单对应的放款流水记录不存在,请检查数据, stageNo: {}",stageOrderNo);
            return;
        }
        if (!transLog.getResult().equals(TransResultStatus.SUCCESS.toString())){
            log.warn("订单对应的放款流水记录不为成功状态,不进行处理, stageNo: {}",stageOrderNo);
            return;
        }
        try {
            log.info("updateLendTransLog2Failed stageOrderNo: {}", stageOrderNo);
            transLogService.updateTransLogFail(transLog.getBizSerial(), "修单置为失败", null, RejectPhaseEnum.MANUAL_FAILED.name());
        } catch (Exception e) {
            log.error("updateLendTransLog2Failed error bizSerial: {}, stageNo: {}",transLog.getBizSerial(),stageOrderNo, e);
        }
    }
}
