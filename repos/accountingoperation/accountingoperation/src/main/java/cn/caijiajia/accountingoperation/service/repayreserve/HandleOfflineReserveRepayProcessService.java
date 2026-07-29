package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.BizFlowKeyEnum;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveDetailReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.service.BizflowGrayService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import cn.caijiajia.accountingoperation.bizflow.BizFlowExeService;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveBuilderService;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SelectedBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.constant.ChargeOffStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.OverFlowPaymentExample;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 处理线下还款
 * @author: xiajiyun
 * @createDate: 2021-09-10 10:41 上午
 */
@Service
@Slf4j
public class HandleOfflineReserveRepayProcessService {

    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Autowired
    private OfflineRepayReserveBuilderService offlineRepayReserveBuilderService;

    @Autowired
    private OfflineReserveQueryService reserveQueryService;

    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    @Autowired
    private CheckCommonService checkCommonService;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private BizflowGrayService bizflowGrayService;

    /**
     * 启动线下还款bizflow处理流程
     *
     * @param bo 预约单对象
     * @param newMatchChargeUpLogSwitch 匹配新流程灰度开关
     */
    public void offlineReserveRunBizFlow(OfflineRepayReserveProcess bo, boolean newMatchChargeUpLogSwitch) {
        OfflineRepayReserveProcess reserveProcess = reserveQueryService.selectByPrimaryKey(bo.getId());
        if (!ReserveStatusEnum.MATCH.name().equals(reserveProcess.getReserveStatus())) {
            log.warn("match:预约单:{},预约信息已被处理", reserveProcess.getReserveNo());
            return;
        }
        OfflineRepayReserveContext reserveContext = offlineRepayReserveBuilderService.build(reserveProcess, newMatchChargeUpLogSwitch);
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.OFFLINE_RESERVE_REPAY_PROCESS;
        //发起业务流
        bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), reserveContext.getReserveNo(), ()->reserveContext);
    }

    /**
     * 修改描述
     *
     * @param reserveProcess
     */
    public void updateOfflineRepayReserveByErrorCode(OfflineRepayReserveProcess reserveProcess) {
        offlineRepayReserveStoreService.updateStatus(reserveProcess,
                null, ReserveErrorCodeEnum.AMT_NOT_ENOUGH, ReserveErrorCodeEnum.AMT_NOT_ENOUGH.getDesc());
    }


    /**
     * 释放冻结金额
     *
     * @param process
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public List<SelectedBo> updateOverFlowPaymentByFrozenAmount(OfflineRepayReserveProcess process) {
        // FIXME 为什么要重新查次数据库，并无更新逻辑
        OfflineRepayReserveProcess offlineRepayReserveProcess = offlineRepayReserveProcessMapper.selectByPrimaryKey(process.getId());
        List<SelectedBo> selectedBos = getSelectedBos(offlineRepayReserveProcess.getMatchBankSerialInfo());
        for (SelectedBo selectedBo : selectedBos) {
            OverFlowPayment record = new OverFlowPayment();
            record.setBankSerial(selectedBo.getBankSerial());
            // 本次需解冻金额，在sql中计算
            record.setFrozenAmount(selectedBo.getRepayAmount());
            int flag = overFlowPaymentMapper.updateByFrozenAmount(record, Arrays.asList(ChargeUpStatusEnum.CHARGE_UP_DOING.name(), ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name()));
            log.info("释放冻结金额结果 = {}:{}", flag, JSON.toJSONString(selectedBo));
            Checker.checkAndThrowException(flag != 1, "释放冻结金额失败");
        }
        return selectedBos;
    }

    public static List<SelectedBo> getSelectedBos(String matchBankSerialInfo) {
        List<SelectedBo> selectedBos = Lists.newArrayList();
        if (StringUtils.isNotBlank(matchBankSerialInfo)) {
            selectedBos = JSON.parseArray(matchBankSerialInfo, SelectedBo.class);
        }
        return selectedBos;
    }

    public static OfflineProcessExt getOfflineProcessExt(String extend) {
        OfflineProcessExt offlineProcessExt = null;
        if (StringUtils.isNotBlank(extend)) {
            offlineProcessExt = JSONObject.parseObject(extend, OfflineProcessExt.class);
        }
        return offlineProcessExt;
    }

    public static List<SelectedBo> getSelectedBos(List<String> matchBankSerialInfos) {
        List<SelectedBo> selectedBos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(matchBankSerialInfos)){
            for (String matchBankSerialInfo : matchBankSerialInfos) {
                if (StringUtils.isBlank(matchBankSerialInfo)){
                    continue;
                }
                selectedBos.addAll(JSON.parseArray(matchBankSerialInfo, SelectedBo.class));
            }
        }
        return selectedBos;
    }

    /**
     * 有冻结金额的流水，将状态再冻结
     *
     * @param selectedBos
     * @param isChargeOff 是否销账
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void updateOverFlowPaymentByStatus(List<SelectedBo> selectedBos, boolean isChargeOff) {
        log.info("selectedBos = {}", JSON.toJSONString(selectedBos));
        if (CollectionUtils.isNotEmpty(selectedBos)) {
            List<String> bankSerials = selectedBos.stream().map(SelectedBo::getBankSerial).collect(Collectors.toList());
            OverFlowPaymentExample example = new OverFlowPaymentExample();
            example.createCriteria().andBankSerialIn(bankSerials);
            List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
            overFlowPayments.forEach(overFlowPayment -> {
                if (overFlowPayment.getOverFlowAmount() < 0) {
                    throw new CjjClientException(9999, "溢缴款金额错误：小于0");
                }
                String status = overFlowPayment.getStatus();
                int frozenAmount = IntegerUtil.nullToZeroInt(overFlowPayment.getFrozenAmount());
                if (frozenAmount > 0 && !ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name().equals(status)) {
                    OverFlowPayment record = new OverFlowPayment();
                    record.setStatus(ChargeUpStatusEnum.CHARGE_UP_DOING.name());

                    OverFlowPaymentExample example2 = new OverFlowPaymentExample();
                    example2.createCriteria()
                            .andStatusEqualTo(status)
                            .andIdEqualTo(overFlowPayment.getId())
                            .andOverFlowAmountGreaterThanOrEqualTo(0);
                    int flag = overFlowPaymentMapper.updateByExampleSelective(record, example2);
                    log.info("有冻结金额的流水，销账后将状态再冻结 {}：{}", flag, JSON.toJSONString(overFlowPayment));
                    Checker.checkAndThrowException(flag != 1, "冻结状态失败");
                } else {
                    if (!isChargeOff) {
                        // 解锁挂帐流水表状态
                        OverFlowPayment overFlowPayment2 = new OverFlowPayment();
                        overFlowPayment2.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());

                        OverFlowPaymentExample example2 = new OverFlowPaymentExample();
                        example2.createCriteria()
                                .andIdEqualTo(overFlowPayment.getId())
                                .andStatusEqualTo(ChargeUpStatusEnum.CHARGE_UP_DOING.name());
                        int flag = overFlowPaymentMapper.updateByExampleSelective(overFlowPayment2, example2);
                        log.info("没有冻结金额的流水，解锁挂帐状态，：{},{}", overFlowPayment.getId(), JSON.toJSONString(overFlowPayment));
                        Checker.checkAndThrowException(flag != 1, "冻结状态失败");
                    }
                }
            });
        }
    }


    public List<OverFlowPayment> selectOverFlowPayment(List<String> bankSerials) {
        OverFlowPaymentExample example2 = new OverFlowPaymentExample();
        example2.createCriteria()
                .andBankSerialIn(bankSerials)
                .andStatusEqualTo(ChargeUpStatusEnum.CHARGE_UP_DOING.name());
        return overFlowPaymentMapper.selectByExample(example2);
    }


    /**
     * 重新试算还款金额
     *
     * @return
     */
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> getTrialResult(String uid,
                                                                                 OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                                                                                 Integer repayAmount) {
        List<OfflineRepayReserveTrialReq.TrialPlanInfo> trialPlanInfoList = new ArrayList<>();
        // 组装参数
        reserveRepayDetail.getOfflineRepayReserveDetailItems().forEach(offlineRepayReserveDetailItem -> {
            OfflineRepayReserveTrialReq.TrialPlanInfo planInfo = new OfflineRepayReserveTrialReq.TrialPlanInfo();
            planInfo.setOrderNo(offlineRepayReserveDetailItem.getOrderNo());
            planInfo.setPlanNo(offlineRepayReserveDetailItem.getStagePlanNo());
            planInfo.setLeftAmount(offlineRepayReserveDetailItem.getAmount());
            trialPlanInfoList.add(planInfo);
        });

        List<String> orderNoList = reserveRepayDetail.getOfflineRepayReserveDetailItems().stream().map(OfflineRepayReserveDetailItem::getOrderNo).collect(Collectors.toList());
        List<String> planNoList = reserveRepayDetail.getOfflineRepayReserveDetailItems().stream().map(OfflineRepayReserveDetailItem::getStagePlanNo).collect(Collectors.toList());

        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNoList, RangeType.T);
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        // 校验
        reserveCommonService.splitCommonCheck(trialPlanInfoList, loanList);
        // 重新试算
        return checkCommonService.getTrialResult(uid, respFeign, planNoList, repayAmount);
    }


    /**
     * 更新核心分期明细金额-订单制
     *
     * @param reserveNo
     * @param reserveRepayDetail
     * @param trialResult        订单制试算结果
     * @return
     */
    public int updateReserveDetailRepayAmount(String reserveNo,
                                              OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                                              List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult) {
        Checker.checkAndThrowException(reserveRepayDetail.getOfflineRepayReserveDetailItems().size() != trialResult.size(), "分期明细数量错误");
        int repayAmount = 0;
        List<OfflineReserveDetailReq.ReserveDetail> reserveDetails = new ArrayList<>();
        for (OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo : trialResult) {
            // 统计预约单实还金额
            repayAmount += IntegerUtil.nullToZeroInt(trialResultPlanInfo.getRepayAmount());
            OfflineReserveDetailReq.ReserveDetail reserveDetail = new OfflineReserveDetailReq.ReserveDetail();
            reserveDetail.setStagePlanNo(trialResultPlanInfo.getPlanNo());
            reserveDetail.setRepayAmount(trialResultPlanInfo.getRepayAmount());
            reserveDetails.add(reserveDetail);
        }

        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        OfflineReserveDetailReq offlineReserveDetailReq = new OfflineReserveDetailReq();
        offlineReserveDetailReq.setReserveNo(reserveNo);
        offlineReserveDetailReq.setReserveDetails(reserveDetails);
        offlineReserveDetailReq.setRepayAmount(repayAmount);
        log.info("更新核心分期明细金额 = {}", JSON.toJSONString(offlineReserveDetailReq));
        offlineReserveRepayClientProxy.updateReserveDetailRepayAmount(offlineReserveDetailReq, offlineRepayReserveInfoItem.getUid());
        return repayAmount;
    }


    /**
     * 更新核心分期明细金额-账单制
     *
     * @param reserveNo
     * @param reserveRepayDetail
     * @param enjoyTrailBOS      账单制试算结果
     * @return
     */
    public int updateReserveDetailRepayAmountByEnjoy(String reserveNo,
                                                     OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail,
                                                     List<EnjoyTrailBO> enjoyTrailBOS) {
//        Checker.checkAndThrowException(reserveRepayDetail.getOfflineRepayReserveDetailItems().size() != enjoyTrailBOS.size(), "分期明细数量错误");
        List<OfflineReserveDetailReq.ReserveDetail> reserveDetails = new ArrayList<>();
        int repayAmount = 0;
        for (EnjoyTrailBO enjoyTrailBO : enjoyTrailBOS) {
            OfflineReserveDetailReq.ReserveDetail reserveDetail = new OfflineReserveDetailReq.ReserveDetail();
            repayAmount += enjoyTrailBO.getRepayAmount();
            reserveDetail.setStagePlanNo(enjoyTrailBO.getTermId());
            reserveDetail.setRepayAmount(enjoyTrailBO.getRepayAmount());
            reserveDetails.add(reserveDetail);
        }
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        OfflineReserveDetailReq offlineReserveDetailReq = new OfflineReserveDetailReq();
        offlineReserveDetailReq.setReserveNo(reserveNo);
        offlineReserveDetailReq.setReserveDetails(reserveDetails);
        offlineReserveDetailReq.setRepayAmount(repayAmount);
        log.info("更新核心分期明细金额 = {}", JSON.toJSONString(offlineReserveDetailReq));
        offlineReserveRepayClientProxy.updateReserveDetailRepayAmount(offlineReserveDetailReq, offlineRepayReserveInfoItem.getUid());
        return repayAmount;
    }


}
