package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.TransLogCondition;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.bizflow.BizFlowService;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import cn.caijiajia.loan.feignclient.util.CjjClientPreconditions;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;
import static java.util.stream.Collectors.toList;

/**
 * @author xubiao
 * @Date 2019.01.22
 */
@Slf4j
@Service
public class TransLogService extends BaseDbService {
    public static final TransLog EMPTY = new TransLog();

    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private CommonService commonService;

    private static final List<String> PROCESSING_STATUS = Lists.newArrayList(
            TransResultStatus.CREATED.toString(), TransResultStatus.UNKNOWN.toString(), TransResultStatus.PROCESSING.toString()
    );

    /**
     * 更新交易日志状态为失败
     *
     * @param bizSerial
     * @param failReason
     */
    public void updateTransLogFail(String bizSerial, String failReason, String respCode, String rejectPhase) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial);
        TransLog updateLog = new TransLog();
        updateLog.setResult(TransResultStatus.FAILED.toString());
        updateLog.setMerchDate(new Date());
        updateLog.setMessage(StringUtils.isNotBlank(failReason) && failReason.length() > 45 ? failReason.substring(0, 44) : failReason);
        updateLog.setRespInfo(failReason);
        updateLog.setRespCode(respCode);
        updateLog.setRejectPhase(rejectPhase);
        int updateNm = transLogMapper.updateByExampleSelective(updateLog, transLogExample);
        if (updateNm != 1) {
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, ErrorResponse.DB_UPDATE_ERROR_MSG);
        }
    }

    public void updateTransLogSuccess(String bizSerial, String message) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial);
        TransLog updateLog = new TransLog();
        updateLog.setResult(TransResultStatus.SUCCESS.toString());
        updateLog.setMessage(message);
        updateLog.setMerchDate(new Date());
        this.transLogMapper.updateByExampleSelective(updateLog, transLogExample);
    }

    /**
     * 更新交易日志为成功
     *
     * @param bizSerial
     * @param bank
     */
    public void updateTransLogSuccess(String bizSerial, String bank, Date merchDate, String respCode) {
        Date now = new Date();
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial);
        TransLog updateLog = new TransLog();
        updateLog.setResult(TransResultStatus.SUCCESS.toString());
        //todo 存放放款申请时间
        updateLog.setMerchDate(null != merchDate ? merchDate : now);
        updateLog.setName(bank);
        updateLog.setRespCode(respCode);
        //放款成功后统一更新message为SUCCESS
        updateLog.setMessage(TransResultStatus.SUCCESS.toString());
        int updateNm = transLogMapper.updateByExampleSelective(updateLog, transLogExample);
        if (updateNm != 1) {
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, ErrorResponse.DB_UPDATE_ERROR_MSG);
        }
    }

    public TransLogExample getTransLogByBizSerial(String bizSerial) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial);
        return transLogExample;
    }

    public TransLogExample getTransLogByBizSerial(String bizSerial, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial).andTransTypeEqualTo(transType);
        return transLogExample;
    }

    public TransLogExample getTransLogByOrderNo(String orderNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo).andTransTypeEqualTo(TranType.REPAY.toString()).andResultEqualTo(StatusEnum.SUCCESS.name());
        return transLogExample;
    }


    public TransLog findTransLogByBizSerial(String bizSerial) {
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return TransLogService.EMPTY;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLog findTransLogByBizSerial(String bizSerial, String transType) {
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial, transType);
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLog getTransLogNoBlobByBizSerial(String bizSerial) {
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        return CollectionUtils.isEmpty(transLogs) ? null : transLogs.get(0);
    }

    public TransLog getTransLogNoBlobByCondition(TransLogCondition condition) {
        TransLogExample transLogExample = getCondition(condition);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isEmpty(transLogs) ? null : transLogs.get(0);
    }

    private TransLogExample getCondition(TransLogCondition condition) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andBankEqualTo(condition.getBank())
                .andStageOrderNoEqualTo(condition.getStageOrderNo())
                .andBeginStageEqualTo(condition.getBeginStage())
                .andEndStageEqualTo(condition.getEndStage());
        return transLogExample;
    }

    public TransLog findTransLogNoBlobByBizSerial(String bizSerial) {
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return TransLogService.EMPTY;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLog selectRepayTransLogByOrderNo(String orderNo) {
        TransLogExample transLogByBizSerial = getTransLogByOrderNo(orderNo);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    /**
     * 根据serialNo查询transLog
     *
     * @param serialNo
     * @return
     */
    public TransLog selectRepayTransLogBySerialNo(String serialNo) {
        TransLogExample transLogByBizSerial = getRepayTransLogBySerialNo(serialNo);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    /**
     * 截取还款业务流水号
     *
     * @param bizSerial
     * @return
     */
    public TransLog findTransLogByRepayBizSerial(String bizSerial) {
        // 入账流水号拼接了-income等 需截取
        bizSerial = StringUtils.substringBefore(bizSerial, "-income");
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return TransLogService.EMPTY;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLogExample getRepayTransLogBySerialNo(String serialNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andSerialNoEqualTo(serialNo)
                .andTransTypeEqualTo(TranType.REPAY.toString())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        return transLogExample;
    }


    /**
     * 根据serialNo查询transLog
     *
     * @param serialNo 申请流水号
     * @return 根据serialNo查询transLog，多个取第一条
     */
    public TransLog selectTransLogBySerialNo(String serialNo) {
        TransLogExample transLogByBizSerial = getTransLogBySerialNo(serialNo);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    /**
     * 根据parentSerial查询transLog,并且取最新的一条
     *
     * @param parentSerial 特殊借据号
     * @param stageOrderNo 订单号
     * @return 根据serialNo查询transLog，多个取第一条
     */
    public TransLog selectTransLogByParentSerialAndStageOrderNo(String parentSerial, String stageOrderNo) {
        TransLogExample transLogByBizSerial = getTransLogByParentSerialAndStageOrderNo(parentSerial, stageOrderNo);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLogExample getTransLogByParentSerialAndStageOrderNo(String parentSerial, String stageOrderNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andParentSerialEqualTo(parentSerial)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        transLogExample.setOrderByClause("id desc");
        return transLogExample;
    }


    /**
     * 根据serialNo和订单号查询transLog
     *
     * @param serialNo     申请流水号
     * @param stageOrderNo 订单号
     * @return 根据serialNo查询transLog，多个取第一条
     */
    public TransLog selectTransLogBySerialNoAndStageOrderNo(String serialNo, String stageOrderNo) {
        TransLogExample transLogByBizSerial = getTransLogBySerialNoAndStageOrderNo(serialNo, stageOrderNo);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLog notReconBySerialNo(String serialNo, String stageOrderNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andSerialNoEqualTo(serialNo)
                .andStageOrderNoEqualTo(stageOrderNo)
                // 对账状态非成功的数据
                .andReconStateNotEqualTo(ReconResultStatus.SUCCESS.name());
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            transLogs = transLogs.stream().sorted(Comparator.comparing(TransLog::getCreatedAt).reversed()).collect(toList());
            TransLog transLog = transLogs.stream()
                    .filter(v -> StatusEnum.SUCCESS.name().equals(v.getResult()))
                    .findFirst()
                    .orElse(transLogs.get(0));
            return transLog;
        }
    }


    public TransLogExample getTransLogBySerialNoAndStageOrderNo(String serialNo, String stageOrderNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andSerialNoEqualTo(serialNo)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        return transLogExample;
    }

    public TransLogExample getTransLogBySerialNo(String serialNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andSerialNoEqualTo(serialNo)
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        return transLogExample;
    }


    public void updateTransLogByBizSerial(TransLog updateTransLog, String bizSerial) {
        updateTransLog.setMessage(updateTransLog.getMessage());
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial);
        transLogMapper.updateByExampleSelective(updateTransLog, transLogByBizSerial);
    }

    public void uploadTransLogSuccess(String bizSerial, Integer beginStage, Integer endStage) {
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial);
        uploadTransLogStatus(transLogByBizSerial, TransResultStatus.SUCCESS, beginStage, endStage);
    }

    public void upDateTransLogBizSerial(TransLog updateTransLog, String bizSerial, String transType) {
        updateTransLog.setBizSerial(updateTransLog.getBizSerial());
        TransLogExample transLogByBizSerial = getTransLogByBizSerial(bizSerial, transType);
        transLogMapper.updateByExampleSelective(updateTransLog, transLogByBizSerial);
    }

    private void uploadTransLogStatus(TransLogExample transLogExample, TransResultStatus transResultStatus, Integer beginStage, Integer endStage) {
        TransLog uploadTranslog = new TransLog();
        uploadTranslog.setResult(transResultStatus.toString());
        uploadTranslog.setEndStage(endStage);
        uploadTranslog.setBeginStage(beginStage);
        uploadTranslog.setMerchDate(new Date());
        transLogMapper.updateByExampleSelective(uploadTranslog, transLogExample);

    }

    public void uploadTransLogFail(String bizSerial, String remark) {
        String massage = remark;
        TransLog uploadTransLog = new TransLog();
        uploadTransLog.setResult(TransResultStatus.FAILED.toString());
        if (StringUtils.isNotBlank(remark) && remark.length() >= 45) {
            massage = massage.substring(0, 45);
        }
        uploadTransLog.setMessage(massage);
        uploadTransLog.setMerchDate(new Date());
        uploadTransLogSelective(getTransLogByBizSerial(bizSerial), uploadTransLog);
    }

    private void uploadTransLogSelective(TransLogExample transLogExample, TransLog uploadTransLog) {
        transLogMapper.updateByExampleSelective(uploadTransLog, transLogExample);
    }

    public Boolean isCurrentTranLogDone(String bizSerial) {
        return isCurrentTranLogDone(findTransLogByBizSerial(bizSerial));
    }

    public Boolean isCurrentTranLogDone(TransLog transLog) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample)
                .andUidEqualTo(transLog.getUid())
                .andTransTypeEqualTo(transLog.getTransType())
                .andCreatedAtGreaterThan(transLog.getCreatedAt())
                .andResultIn(PROCESSING_STATUS);
        return transLogMapper.countByExample(transLogExample) > 0;
    }

    public void insertTransLog(TransLog transLog) {
        transLogMapper.insertSelective(transLog);
    }

    public Boolean existSyncRepayPlan(String stageOrderNo, String transType) {
        return transLogMapper.countByExample(createExistSyncRepayPlanExample(stageOrderNo, transType)) > 0;
    }

    public TransLogExample createExistSyncRepayPlanExample(String stageOrderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andTransTypeEqualTo(transType)
                .andResultEqualTo(TransResultStatus.UNKNOWN.toString());
        transLogExample.setOrderByClause("updated_at desc limit 1");
        return transLogExample;
    }

    public TransLog existSyncRepayPlanTransLog(String stageOrderNo, String transType) {
        List<TransLog> transLogs = transLogMapper.selectByExample(createExistSyncRepayPlanExample(stageOrderNo, transType));
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    public TransLog getByOrderNoAndType(String stageOrderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andTransTypeEqualTo(transType);
        transLogExample.setOrderByClause("updated_at desc limit 1");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }


    // 用于创建同步给资方还款信息记录
    public void createSyncRepayTransLog(RepayTransBo repayTransBo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(repayTransBo.getBizSerial());
        if (transLogMapper.countByExample(transLogExample) == 0) {
            TransLog transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(repayTransBo.getBizSerial());
            transLog.setUid(repayTransBo.getRepayReq().getUid());
            transLog.setStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
            transLog.setTransType("SYNC_REPAY");
            transLog.setSubTransType("SYNC_REPAY");
            transLog.setResult(TransResultStatus.UNKNOWN.toString());
            transLog.setBank(repayTransBo.getBank());
            transLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            this.transLogMapper.insertSelective(transLog);
        }
    }

    /**
     * 查询还款transLog
     *
     * @param orderNo
     * @param subTransType
     * @return
     */
    public List<TransLog> getRepaySubTypeTransLogs(String orderNo, String subTransType) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(orderNo).andTransTypeEqualTo(TransType.REPAY.name())
                .andSubTransTypeEqualTo(subTransType).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }

    public List<TransLog> listByOrderNoAndTransType(String orderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(orderNo).andTransTypeEqualTo(transType);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }

    /**
     * 查询还款状态为unkonwn,且不等于当前订单的创建时间最早的transLog
     *
     * @param uid
     * @param transType
     * @param result
     * @return
     */
    public TransLog getTransLog(String uid, String transType, String result) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andUidEqualTo(uid).andTransTypeEqualTo(transType)
                .andResultEqualTo(result);
        transLogExample.setOrderByClause("created_at asc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    public List<TransLog> getRepayTransLogsBySubTypes(String orderNo, List<String> subTransType) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(orderNo).andTransTypeEqualTo(TransType.REPAY.name())
                .andSubTransTypeIn(subTransType).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }


    public List<TransLog> listTransLogByStageRange(String orderNo, String bank, Integer stageNo) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(orderNo)
                .andBankEqualTo(bank)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andBeginStageLessThanOrEqualTo(stageNo)
                .andEndStageGreaterThanOrEqualTo(stageNo);
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }

    public void updateByPrimaryKeySelective(TransLog transLog) {
        transLogMapper.updateByPrimaryKeySelective(transLog);
    }

    public TransLog selectLendLogByOrderNo(String stageOrderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andTransTypeEqualTo(transType).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        return transLogMapper.selectByExample(transLogExample).get(0);
    }

    public TransLog selectRepayTransLogByBizSerial(String bizSerial, String transType) {
        TransLogExample transLogExample = getRepayTransLogByBizSerial(bizSerial, transType);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    public TransLogExample getRepayTransLogByBizSerial(String bizSerial, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial).andTransTypeEqualTo(transType);
        return transLogExample;
    }

    public TransLog getTransLogSuccessByBizSerial(String bizSerial) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andTransTypeEqualTo(TranType.REPAY.name())
                .andBizSerialEqualTo(bizSerial)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    public TransLog getWithBLOBsSuccessByBizSerial(String bizSerial) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andTransTypeEqualTo(TranType.REPAY.name())
                .andBizSerialEqualTo(bizSerial)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }


    public TransLog queryTransLogBySerialNo(String serialNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andSerialNoEqualTo(serialNo);
        transLogExample.setOrderByClause("updated_at desc limit 1");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    public String getThirdSerial(String stageOrderNo, Integer stageNo) {
        CjjClientPreconditions.isTrue(BankEnum.FUQIHXB.toString().equals(DbKeyThreadlocalStore.getBankThreadLocal()), "该工能仅支持华夏");
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andTransTypeEqualTo(TransType.INCOME.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            throw new CjjClientException(1001, "该订单号没有入账记录=" + stageOrderNo);
        } else {
            TransLog transLog = transLogs.stream().filter(log -> log.getBeginStage() <= stageNo && stageNo <= log.getEndStage()).findFirst().orElseThrow(() -> new CjjServerException(1001, "未找到该记录匹配的入账信息=" + stageOrderNo + "期数" + stageNo));
            IncomeNotify flowParams = (IncomeNotify) bizFlowService.getFlowParams(transLog.getBizSerial());
            return flowParams.getThidPartSerial();
        }
    }

    /**
     * 替换订单号
     *
     * @param newStageOrderNo
     * @param stageOrderNo
     */
    public void replaceStageOrderNo(String newStageOrderNo, String stageOrderNo) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andStageOrderNoEqualTo(stageOrderNo);
        TransLog transLog = new TransLog();
        transLog.setStageOrderNo(newStageOrderNo);
        transLogMapper.updateByExampleSelective(transLog, example);
    }

    public void updateTransLogFailByBizSerials(List<String> bizSerials, String msg) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andBizSerialIn(bizSerials);
        TransLog updateLog = new TransLog();
        updateLog.setResult(TransResultStatus.FAILED.name());
        updateLog.setMessage(msg);
        transLogMapper.updateByExampleSelective(updateLog, transLogExample);
    }

    /**
     * 根据parentSerial批量更新translog状态
     *
     * @param bizSerials
     * @param status
     */
    public void updateTransLogStatusByParentSerials(String bizSerials, String status) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andParentSerialEqualTo(bizSerials);
        TransLog updateLog = new TransLog();
        updateLog.setResult(status);
        transLogMapper.updateByExampleSelective(updateLog, transLogExample);
    }

    /**
     * 根据parentSerial批量更新translog还款流水号
     *
     * @param bizSerials
     * @param repayApplyNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateTransLogSerialNoByParentSerials(String bizSerials, String repayApplyNo) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andParentSerialEqualTo(bizSerials);
        TransLog updateLog = new TransLog();
        updateLog.setSerialNo(repayApplyNo);
        transLogMapper.updateByExampleSelective(updateLog, transLogExample);
    }


    /**
     * 插入撞库的transLog数据，默认撞库类型
     *
     * @param uid    用户id
     * @param result 撞库结果
     * @return int 插入数量
     */
    public int insertOrUpdatedCreditAdmissionLog(String uid, CreditAccessResult result) {
        TransLogBo transLogBo = TransLogBo.builder()
                .uid(uid)
                .bizSerial(uid)
                .result(result)
                .transType(TransType.CREDIT_ADMISSION)
                .subTransType(TransType.CREDIT_ADMISSION)
                .build();
        return insertOrUpdatedCreditAdmissionLog(transLogBo);
    }

    /**
     * 插入撞库流水数据
     *
     * @param transLogBo 交易流水对象
     * @return 插入数量
     */
    public int insertOrUpdatedCreditAdmissionLog(TransLogBo transLogBo) {

        int resultValue = 0;
        try {
            TransLog transLog = new TransLog();
            transLog.setUid(transLogBo.getUid());
            transLog.setTransType(transLogBo.getTransType().name());
            transLog.setSubTransType(transLogBo.getSubTransType().name());
            transLog.setResult(transLogBo.getResult().getIsAlreadyCredit() ? "FAILED" : "SUCCESS");
            // 区分内外部原因，这里是撞库拒绝，算是内部原因
            String message = transLogBo.getResult().getRetMsg();
            if (transLogBo.getResult().getIsAlreadyCredit()) {
                message = commonService.buildReason(transLogBo.getResult().getRetMsg(), null);
            } else {
                if (StringUtils.isNotBlank(message) && message.length() >= 45) {
                    message = message.substring(0, 45);
                }
            }
            transLog.setMessage(message);
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setRespInfo(JSONObject.toJSONString(transLogBo.getResult()));
            transLog.setBizSerial(transLogBo.getBizSerial());
            transLog.setTransSerial(UUID.randomUUID().toString());
            return transLogMapper.insertSelective(transLog);
        } catch (Exception e) {
            log.warn("插入撞库结果失败，uid:{},撞库结果:{}", transLogBo.getUid(), JSONObject.toJSON(transLogBo.getResult()), e);
        }
        return resultValue;
    }

    public int insertOrUpdatedCreditAdmissionLogByBank(String uid, CreditAccessResult result, String bank) {
        TransLog transLog = new TransLog();
        transLog.setUid(uid);
        transLog.setTransType(TransType.CREDIT_ADMISSION.name());
        transLog.setSubTransType(TransType.CREDIT_ADMISSION.name());
        transLog.setResult("0".equals(result.getAccess()) ? "FAILED" : "SUCCESS");
        // 区分内外部原因，这里是撞库拒绝，算是内部原因
        String message = result.getRetMsg();
        if ("1".equals(result.getUserStu())) {
            message = commonService.buildReason(result.getRetMsg(), null);
        } else {
            if (StringUtils.isNotBlank(message) && message.length() >= 45) {
                message = message.substring(0, 45);
            }
        }
        transLog.setMessage(message);
        transLog.setBank(bank);
        transLog.setRespInfo(JSONObject.toJSONString(result));
        transLog.setRespCode(result.getRetCode());
        transLog.setBizSerial(uid);
        transLog.setTransSerial(UUID.randomUUID().toString());
        return transLogMapper.insertSelective(transLog);
    }

    public int insertOrUpdatedLendAdmissionLogByBank(String uid, CreditAccessResult result, String bank) {
        TransLog transLog = new TransLog();
        transLog.setUid(uid);
        transLog.setTransType(TransType.LEND_ADMISSION.name());
        transLog.setSubTransType(TransType.LEND_ADMISSION.name());
        transLog.setResult("0".equals(result.getAccess()) ? "FAILED" : "SUCCESS");
        // 区分内外部原因，这里是撞库拒绝，算是内部原因
        String message = result.getRetMsg();
        if ("1".equals(result.getUserStu())) {
            message = commonService.buildReason(result.getRetMsg(), null);
        } else {
            if (StringUtils.isNotBlank(message) && message.length() >= 45) {
                message = message.substring(0, 45);
            }
        }
        transLog.setMessage(message);
        transLog.setBank(bank);
        transLog.setRespInfo(JSONObject.toJSONString(result));
        transLog.setRespCode(result.getRetCode());
        transLog.setBizSerial(uid);
        transLog.setTransSerial(UUID.randomUUID().toString());
        return transLogMapper.insertSelective(transLog);
    }

    /**
     * 查询最近的一次撞库结果
     */
    public TransLog selectCreditAdmissionLogRecent(String uid) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andBizSerialEqualTo(uid).andTransTypeEqualTo(TransType.CREDIT_ADMISSION.name());
        example.setOrderByClause("updated_at desc limit 1");
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        return CollectionUtils.isEmpty(transLogs) ? null : transLogs.get(0);
    }

    /**
     * 根据uid查询批扣成功的记录
     */
    public List<TransLog> queryTransLogByUid(String uid) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andUidEqualTo(uid).andTransTypeEqualTo(TransType.BATCH_DEDUCT.name()).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        example.setOrderByClause("updated_at desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        return transLogs;
    }

    /**
     * 插入批扣回调数据
     */
    public int insertBatchDeductData(StageOrder stageOrder, RepayResult repayResult) {
        TransLog transLog = new TransLog();
        transLog.setUid(stageOrder.getUid());
        transLog.setTransType(TransType.BATCH_DEDUCT.name());
        transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
        transLog.setResult(repayResult.getStatus().name());
        String message = repayResult.getRetMsg();
        if (StringUtils.isNotBlank(message) && message.length() >= 45) {
            message = message.substring(0, 45);
        }
        Optional.ofNullable(message).ifPresent(msg -> transLog.setMessage(msg));
        transLog.setMerchDate(new Date());
        transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setRespInfo(JSONObject.toJSONString(repayResult));
        transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setStageOrderNo(stageOrder.getStageOrderNo());
        Optional.ofNullable(repayResult.getRepayAmount()).ifPresent(amount -> transLog.setAmount(amount.intValue()));
        Optional.ofNullable(repayResult.getRepayNo()).ifPresent(repayNo -> transLog.setBizSerial(repayNo));
        if (StringUtils.isBlank(transLog.getBizSerial())) {
            transLog.setBizSerial(UUID.randomUUID().toString());
        }
        transLog.setTransSerial(UUID.randomUUID().toString());
        if (CollectionUtils.isNotEmpty(repayResult.getPlanNos())) {
            List<Integer> stageNos = repayResult.getPlanNos();
            stageNos.sort(Integer::compareTo);
            transLog.setBeginStage(stageNos.get(0));
            transLog.setEndStage(stageNos.get(stageNos.size() - 1));
        } else {
            if (StringUtils.isNotBlank(repayResult.getRepayStartStage())) {
                transLog.setBeginStage(Integer.valueOf(repayResult.getRepayStartStage()));
            }
            if (StringUtils.isNotBlank(repayResult.getRepayEndStage())) {
                transLog.setEndStage(Integer.valueOf(repayResult.getRepayEndStage()));
            }
        }
        return transLogMapper.insertSelective(transLog);
    }

    public TransLog selectTransLogByBizSerial(String bizSerial) {
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(getTransLogByBizSerial(bizSerial));
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    /**
     * 创建还款交易流水
     *
     * @param stagePlanList
     * @param repaySuccessInfo
     * @param suffix
     * @return
     */
    public String createRepayTransLog(List<StagePlan> stagePlanList, RepaySuccessInfo repaySuccessInfo, String suffix) {
        List<Integer> integerList = stagePlanList.stream().map(StagePlan::getStageNo).collect(toList());
        TransLog settleLog = new TransLog();
        settleLog.setTransSerial(UUID.randomUUID().toString());
        if (stagePlanList.size() == 1) {
            StagePlan curStagePlan = stagePlanList.get(0);
            settleLog.setBizSerial(curStagePlan.getStageOrderNo() + "_" + curStagePlan.getStageNo() + suffix);
        } else {
            settleLog.setBizSerial(stagePlanList.get(0).getStageOrderNo() + suffix);
        }
        settleLog.setUid(repaySuccessInfo.getUid());
        settleLog.setStageOrderNo(stagePlanList.get(0).getStageOrderNo());
        settleLog.setBeginStage(Collections.min(integerList));
        settleLog.setEndStage(Collections.max(integerList));
        settleLog.setTransType(TranType.REPAY.toString());
        settleLog.setSubTransType(repaySuccessInfo.getBank().name() + "_" + TranType.REPAY.toString());
        settleLog.setResult(TransResultStatus.UNKNOWN.toString());
        settleLog.setBank(repaySuccessInfo.getBank().name());
        settleLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        this.transLogMapper.insertSelective(settleLog);
        return settleLog.getBizSerial();
    }

    public TransLog selectTransLogSuccessByBizSerials(List<String> incomeSerialList, String bank) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andTransTypeEqualTo(TranType.REPAY.name())
                .andBizSerialIn(incomeSerialList)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString()).andDeductChannelEqualTo(bank);
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    public List<TransLog> selectTransLogs(TransLogExample transLogExample) {
        return transLogMapper.selectByExample(transLogExample);
    }

    public List<TransLog> selectTransLogsWithBlobs(TransLogExample transLogExample) {
        return transLogMapper.selectByExampleWithBLOBs(transLogExample);
    }

    public int countByExample(TransLogExample transLogExample) {
        return transLogMapper.countByExample(transLogExample);
    }

    /**
     * 记录资方准入结果日志
     *
     * @param uid
     * @param preLendCheckResult
     * @param bank
     */
    public void insertLoanCheckLog(String uid, PreLendCheckResult preLendCheckResult, String bank) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setUid(uid);
        transLog.setTransType(TransType.FUND_LOAN_CHECK.name());
        transLog.setSubTransType(bank + "_" + TransType.FUND_LOAN_CHECK.name());
        transLog.setBank(bank);
        transLog.setMerchDate(new Date());
        transLog.setResult(preLendCheckResult.getAllowed() ? TransResultStatus.SUCCESS.name() : TransResultStatus.FAILED.name());
        transLogMapper.insertSelective(transLog);
    }

    public void updateTransLogByBizSerialAndTransType(TransLog transLog, String bizSerial, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample)
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType);
        transLogMapper.updateByExampleSelective(transLog, transLogExample);
    }

    public TransLog selectTransLogByOrderNoAndTransType(String stageOrderNo, String transType) {
        List<TransLog> transLogs = selectTransLogListByOrderNoAndTransType(stageOrderNo, transType);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    /**
     * 根据订单号和交易类型选择交易日志列表
     *
     * @param stageOrderNo 阶段订单号，用于查询特定阶段的交易日志
     * @param transType 交易类型，用于过滤出特定类型的交易日志
     * @return 返回符合查询条件的交易日志列表
     */
    public List<TransLog> selectTransLogListByOrderNoAndTransType(String stageOrderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andTransTypeEqualTo(transType);
        return transLogMapper.selectByExample(transLogExample);
    }


    public void insertSelective(TransLog transLog) {
        if (transLog.getBank() == null) {
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        transLogMapper.insertSelective(transLog);
    }

    public void updateTransLogByTransTypeAndOrderNos(TransLog updateLog, String transType, List<String> orderNos) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andTransTypeEqualTo(transType).andStageOrderNoIn(orderNos);
        transLogMapper.updateByExampleSelective(updateLog, transLogExample);
    }

    public TransLog selectByPrimaryKey(String transSerial) {
        return transLogMapper.selectByPrimaryKey(transSerial);
    }

    public List<TransLog> getCurrentDateRepayLog(String stageOrderNo, String transType, Date createdAtLessThan, Date createdAt) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andTransTypeEqualTo(transType).andCreatedAtLessThan(createdAtLessThan)
                .andCreatedAtGreaterThan(createdAt);
        return transLogMapper.selectByExample(transLogExample);
    }

    public List<TransLog> getLogByOrderNoAndTypeAndResult(String stageOrderNo, String transType, String result, String orderBy) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo)
                .andTransTypeEqualTo(transType)
                .andResultEqualTo(result);
        if (StringUtils.isNotBlank(orderBy)) {
            transLogExample.setOrderByClause(orderBy);
        }
        return transLogMapper.selectByExample(transLogExample);
    }

    /**
     * 插入批扣回调数据
     */
    public int batchInsertBatchDeductData(TransLog transLog) {
        return transLogMapper.insertSelective(transLog);
    }

    public TransLog getRepayTransLogsByStageOrder(String orderNo, Integer beginStage) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo)
                .andTransTypeIn(Lists.newArrayList(TransType.BATCH_DEDUCT.name(), TransType.REPAY.name()))
                .andBeginStageEqualTo(beginStage).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    public List<TransLog> getRepayTransLogsByStageOrderAndStatus(String orderNo, Integer beginStage) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(TransType.DEBT_REPAY.name())
                .andBeginStageLessThan(beginStage).andResultEqualTo(TransResultStatus.UNKNOWN.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }

    public List<TransLog> getRepayTransLogsByStageOrderAndStatusAndBeginStage(String orderNo, Integer beginStage) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo)
                .andBeginStageEqualTo(beginStage).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }

    public List<TransLog> ifExistsRepayTransLogsSyncSuccess(String orderNo, Integer beginStage) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(TransType.DEBT_REPAY.name())
                .andBeginStageEqualTo(beginStage).andResultIn(Arrays.asList(TransResultStatus.SUCCESS.toString(), TransResultStatus.UNKNOWN.toString()));
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return transLogs;
    }

    public TransLog findLogByTransTypeAndEndStage(String orderNo, String transType, Integer endStage, String subTransType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(transType).andEndStageEqualTo(endStage);
        if (StringUtils.isNotBlank(subTransType)) {
            criteria.andSubTransTypeEqualTo(subTransType);
        }
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            return transLogs.get(0);
        }
        return null;
    }

    public TransLog findLogByTransTypeAndStage(String orderNo, String transType, Integer stageNo, String subTransType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample)
                .andStageOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(transType)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andBeginStageLessThanOrEqualTo(stageNo)
                .andEndStageGreaterThanOrEqualTo(stageNo);
        if (StringUtils.isNotBlank(subTransType)) {
            criteria.andSubTransTypeEqualTo(subTransType);
        }
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            return transLogs.get(0);
        }
        return null;
    }

    /**
     * 根据uid和交易类型获取对应数据
     *
     * @param uid
     * @param transType
     * @return
     */
    public TransLog getTransLog(String uid, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andUidEqualTo(uid).andTransTypeEqualTo(transType);
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            return transLogs.get(0);
        }
        return null;
    }

    public List<TransLog> getTransLogListByBatchNo(String batchNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria().apply(transLogExample).andBatchNoEqualTo(batchNo);
        if (StringUtils.isNotBlank(transType)) {
            criteria.andTransTypeEqualTo(transType);
        }
        return transLogMapper.selectByExample(transLogExample);
    }

    public TransLog getLogByOrderNoAndStageNoAndTransType(String stageOrderNo, Integer beginStageNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andBeginStageEqualTo(beginStageNo);
        if (StringUtils.isNotBlank(transType)) {
            criteria.andTransTypeEqualTo(transType);
        }
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;

    }

    public TransLog getLogBlobByOrderNoAndStageNoAndTransType(String stageOrderNo, Integer beginStageNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo).andBeginStageEqualTo(beginStageNo);
        if (StringUtils.isNotBlank(transType)) {
            criteria.andTransTypeEqualTo(transType);
        }
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;

    }

    public TransLog getLogByOrderNoAndStageNoRangeAndTransType(String stageOrderNo, Integer stageNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo)
                .andBeginStageLessThanOrEqualTo(stageNo)
                .andEndStageGreaterThanOrEqualTo(stageNo);
        if (StringUtils.isNotBlank(transType)) {
            criteria.andTransTypeEqualTo(transType);
        }
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;

    }

    public TransLog getSuccessLogByOrderNoAndStageNoAndTransType(String stageOrderNo, Integer beginStageNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo)
                .andBeginStageEqualTo(beginStageNo).andResultEqualTo("SUCCESS");
        if (StringUtils.isNotBlank(transType)) {
            criteria.andTransTypeEqualTo(transType);
        }
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;

    }


    public TransLog getByStageNoAndType(String stageOrderNo, Integer stageNo, List<String> transTypeList) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample).andStageOrderNoEqualTo(stageOrderNo)
                .andBeginStageLessThanOrEqualTo(stageNo)
                .andEndStageGreaterThanOrEqualTo(stageNo)
                .andResultEqualTo(TransResultStatus.SUCCESS.name())
                .andTransTypeIn(transTypeList);
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        return CollectionUtils.isNotEmpty(transLogs) ? transLogs.get(0) : null;
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateLendReconResult(String stageOrderNo, ReconResultStatus resultStatus) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria()
                .apply(transLogExample)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andResultEqualTo(TransResultStatus.SUCCESS.name())
                .andTransTypeEqualTo(TransType.LEND.name());
        TransLog transLog = new TransLog();
        transLog.setReconState(resultStatus.name());
        return transLogMapper.updateByExampleSelective(transLog, transLogExample);
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateRepayReconResult(String transSerial, ReconResultStatus resultStatus) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria()
                .apply(transLogExample)
                .andTransSerialEqualTo(transSerial);
        TransLog transLog = new TransLog();
        transLog.setReconState(resultStatus.name());
        return transLogMapper.updateByExampleSelective(transLog, transLogExample);
    }

    public List<TransLog> getRepaySucLogByDate(List<String> transTypes, Date merchDate) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andTransTypeIn(transTypes).andMerchDateEqualTo(merchDate).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        return transLogMapper.selectByExample(transLogExample);
    }

    public TransLog findSuccessTransLogWithBLOBsByOrderNo(String orderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo).andTransTypeEqualTo(transType).andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return TransLogService.EMPTY;
        } else {
            return transLogs.get(0);
        }
    }

    public TransLog findByOrderNoAndFailed(String orderNo, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        initTransLogExampleCriteria().apply(transLogExample).andStageOrderNoEqualTo(orderNo).andTransTypeEqualTo(transType).andResultEqualTo(TransResultStatus.FAILED.name());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return TransLogService.EMPTY;
        } else {
            return transLogs.get(0);
        }
    }


    /**
     * 带大字段，resp_info
     */
    public TransLog selectTransLogBySerialNoWithBLOBs(String serialNo) {
        TransLogExample transLogByBizSerial = getTransLogBySerialNo(serialNo);
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogByBizSerial);
        if (CollectionUtils.isEmpty(transLogs)) {
            return null;
        } else {
            return transLogs.get(0);
        }
    }

    public List<TransLog> selectSuccessLogListByBizSerials(List<String> incomeSerialList) {
        TransLogExample example = new TransLogExample();
        initTransLogExampleCriteria().apply(example).andTransTypeEqualTo(TranType.REPAY.name())
                .andBizSerialIn(incomeSerialList)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        example.setOrderByClause("id desc");
        return transLogMapper.selectByExample(example);
    }

    /**
     * 放款卡单的时候更新tranlog表的message
     */
    public void updateTransLogByBizSerials(String bizSerial, QuotaHandleResult result) {
        if (StringUtils.isNotBlank(result.getRetMsg())) {
            TransLog transLog = findTransLogByBizSerial(bizSerial);
            if (StringUtils.isBlank(transLog.getMessage())) {
                if (result.getRetMsg().length() >= 45) {
                    transLog.setMessage(result.getRetMsg().substring(0, 45));
                } else {
                    transLog.setMessage(result.getRetMsg());
                }
                updateTransLogByBizSerial(transLog, bizSerial);
            }
        }
    }

    public List<TransLog> listByOrderAndTransType(String orderNo, String bank, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(orderNo)
                .andBankEqualTo(bank)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andTransTypeEqualTo(transType);
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        return transLogs;
    }

    public List<TransLog> listByBuyBack(String bank, Date execDate) {
        LocalDate localDate = LocalDate.fromDateFields(execDate);
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andBankEqualTo(bank)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andTransTypeEqualTo(AssetLabelEnum.BUYBACK.name())
                .andMerchDateBetween(localDate.toDate(), localDate.plusDays(1).toDate());
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        return transLogs;
    }

    public List<TransLog> queryLogByOrderNoAndStage(String orderNo, Integer stage) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria()
                .apply(transLogExample)
                .andStageOrderNoEqualTo(orderNo);

        if (stage != null) {
            criteria.andBeginStageLessThanOrEqualTo(stage)
                    .andEndStageGreaterThanOrEqualTo(stage);
        }
        return transLogMapper.selectByExample(transLogExample);
    }

    public TransLog aiBankDcpQueryLogByParentSerial(String parentSerial, String bank) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andParentSerialEqualTo(parentSerial).andBankEqualTo(bank);
        List<TransLog> transLogs = selectTransLogs(example);
        // 校验多笔订单的还款状态是否一致
        List<String> collect = transLogs.stream().map(TransLog::getResult).distinct().collect(toList());
        if (CollectionUtils.isNotEmpty(transLogs) && CollectionUtils.isNotEmpty(collect)
                && collect.size() == 1) {
            return transLogs.get(0);
        }
        return null;
    }

    public List<TransLog> selectTranslogByParentSerial(String parentSerial, String bank) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andParentSerialEqualTo(parentSerial).andBankEqualTo(bank);
        List<TransLog> transLogs = selectTransLogs(example);
        // 校验多笔订单的还款状态是否一致
        List<String> collect = transLogs.stream().map(TransLog::getResult).distinct().collect(toList());
        if (CollectionUtils.isNotEmpty(transLogs) && CollectionUtils.isNotEmpty(collect)
                && collect.size() == 1) {
            return transLogs;
        }
        return null;
    }

    public List<TransLog> getOverTimeRepayTransLog(String bank, String hour) {
        List<TransLog> transLogList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Calendar calendarHourmax = Calendar.getInstance();
            Calendar calendarHourmin = Calendar.getInstance();
            TransLogExample transLogExample = new TransLogExample();
            calendarHourmax.add(Calendar.HOUR, -12 * (i + 1));
            calendarHourmin.add(Calendar.HOUR, -12 * (i + 1) - 12);
            transLogExample.createCriteria()
                    .andCreatedAtBetween(calendarHourmin.getTime(), calendarHourmax.getTime())
                    .andResultEqualTo(StagePlanStatusEnum.UNKNOWN.name())
                    .andBankEqualTo(bank)
                    .andTransTypeEqualTo(TransType.INCOME.name());
            transLogList.addAll(transLogMapper.selectByExample(transLogExample));
        }
        return transLogList;
    }

    /**
     * 根据交易流水号+银行编码+业务类型更新交易状态为失败
     *
     * @param bizSerial
     * @param bank
     * @param transType
     * @param message
     * @author bazhandao
     * @date 2023-11-23
     */
    public void updateTransLog2Failed(String bizSerial, String bank, String transType, String message) {
        // update trans_log set result = 'FAILED' where biz_serial = '' and bank = '' and trans_type = '' and result = 'UNKNOWN';
        TransLog uploadTransLog = new TransLog();
        uploadTransLog.setResult(TransResultStatus.FAILED.toString());
        if (StringUtils.isNotBlank(message)) {
            if (message.length() >= 45) {
                message = message.substring(0, 45);
            }
            uploadTransLog.setMessage(message);
        }
        uploadTransLog.setResult(TransResultStatus.FAILED.name());

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andBankEqualTo(bank)
                .andTransTypeEqualTo(transType)
                .andResultEqualTo(TransResultStatus.UNKNOWN.name());
        transLogMapper.updateByExampleSelective(uploadTransLog, transLogExample);
    }

    /**
     * 根据bizSerial查询是否有回购的记录
     *
     * @param bizSerial
     * @param transType
     * @return
     */
    public int getTransLogListByBizSerial(String bizSerial, String transType) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = initTransLogExampleCriteria().apply(transLogExample).andBizSerialEqualTo(bizSerial);
        if (StringUtils.isNotBlank(transType)) {
            criteria.andTransTypeEqualTo(transType);
        }
        return transLogMapper.countByExample(transLogExample);
    }

    /**
     * 根据流水号加bank获取交易记录
     *
     * @param bizSerial
     * @param bank
     * @return
     */
    public TransLog queryTransLogByBizSerialAndBank(String bizSerial, String bank) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(bizSerial).andBankEqualTo(bank);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        return MoreCollectionUtils.getFirst(transLogs);
    }

    /**
     * 将扣款流水置成功，同时创建入账流水
     * @param parentSerial
     * @param repayTransBoList
     * @param message
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateTransLogSuccessAndInsertIncomeLog(String parentSerial, List<RepayTransBo> repayTransBoList, String message) {
        for (RepayTransBo repayTransBo : repayTransBoList) {
            TransLog repayTranslog = findTransLogByBizSerial(repayTransBo.getBizSerial());
            String bizSerial = repayTranslog.getBizSerial() + "_income";
            repayTransBo.setBizSerial(bizSerial);
            repayTranslog.setParentSerial(parentSerial);
            updateTransLogSuccessAndInsertIncomeLog(bizSerial, repayTranslog, message);
        }
    }

    /**
     *  将扣款流水置成功，同时创建入账流水
     *
     * @param bizSerial
     * @param repayTranslog
     * @param message
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateTransLogSuccessAndInsertIncomeLog(String bizSerial, TransLog repayTranslog, String message) {
        // 更新扣款的结果
        updateTransLogSuccess(repayTranslog.getBizSerial(), message);

        TransLog incomeTransLog = new TransLog();
        BeanUtils.copyProperties(repayTranslog, incomeTransLog);
        incomeTransLog.setTransSerial(UUID.randomUUID().toString());
        incomeTransLog.setBizSerial(bizSerial);
        incomeTransLog.setTransType(TransType.INCOME.name());
        incomeTransLog.setSubTransType(ONLINE.name());
        incomeTransLog.setResult(StatusEnum.UNKNOWN.name());
        incomeTransLog.setCreatedAt(new Date());
        incomeTransLog.setUpdatedAt(new Date());
        insertTransLog(incomeTransLog);
    }

    /**
     * 插入小贷无担保交易同步记录流水
     * @param entryNotifyDto 入账流水DTO
     * @param commonResult 同步还款结果
     */
    public void insertEntryNotify(EntryNotifyDto entryNotifyDto, CommonResult commonResult) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(entryNotifyDto.getBizSerial());
        transLog.setUid(entryNotifyDto.getUid());
        transLog.setAmount(entryNotifyDto.getRepayAmount());
        transLog.setTransType(TransType.SYNC_REPAY.name());
        transLog.setResult(commonResult.getStatus().name());
        transLog.setBank(entryNotifyDto.getBank());
        transLog.setMerchDate(new Date());
        insertSelective(transLog);
    }
}
