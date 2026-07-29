package cn.caijiajia.fundcore.service.accountsfix.biz;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.ReIncomeAccountsReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStandardIncomeNotifyV2Service;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc ：标准入账 重入账处理器
 * @auth ：majc
 * @date ：2024/3/6
 **/
@Slf4j
@Component
public class StandReIncomeAccountsProcessor {

    @Autowired
    private IncomeNotifyServiceFactory incomeNotifyServiceFactory;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FundStandRepayDetailLogService fundStandRepayDetailLogService;

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private FundStandardIncomeNotifyV2Service fundStandardIncomeNotifyV2Service;

    public boolean ifSupport(StageOrder stageOrder) {
        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setBank(stageOrder.getFund());
        incomeNotify.setUid(stageOrder.getUid());
        if (fundStandardIncomeNotifyV2Service.support(incomeNotify)) {
            return true;
        }
        if (repayConfigs.getStandardCommIncomeNotifyBanks().contains(incomeNotify.getBank())) {
            return true;
        }
        return false;

    }

    public BaseAccountsFixResp reIncome(ReIncomeAccountsReq req, StageOrder stageOrder) {
        Map<Integer, StandRepayDetailLogBo> repayDetailLogBoMap = getRepayDetailLogList(req);
        if (MapUtils.isEmpty(repayDetailLogBoMap)) {
            throw new RuntimeException("未获取到对应的入账明细成分");
        }
        StandRepayDetailLogBo first = repayDetailLogBoMap.values().stream().findFirst().get();
        if (req.getBizSerial() == null) {
            req.setBizSerial(first.getLastIncomeSerial());
        }
        TransLog transLog = transLogService.selectTransLogByBizSerial(req.getBizSerial());
        check2FlagData(transLog);
        try {
            incomePush(req,repayDetailLogBoMap, stageOrder);
        } catch (Exception e) {
            log.warn("WriteOffAccountsProcessor,异常:{}", JSONObject.toJSONString(req), e);
        }
        return new BaseAccountsFixResp();
    }

    private void incomePush(ReIncomeAccountsReq req, Map<Integer, StandRepayDetailLogBo> repayDetailLogBoMap, StageOrder stageOrder) {

        Integer max = Collections.max(repayDetailLogBoMap.values().stream().map(StandRepayDetailLogBo::getStageNo).collect(Collectors.toList()));
        Date hbRepaidTimeDate = new Date();
        String hbRepaidTime = DateUtils.dateToString(hbRepaidTimeDate, DateStyle.YYYY_MM_DD_HH_MM_SS);
        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        incomeNotify.setBizSerial(Optional.ofNullable(req.getBizSerial()).orElse(UUID.randomUUID().toString()));
        incomeNotify.setCardBank(UUID.randomUUID().toString());
        incomeNotify.setCardNo(stageOrder.getLendCardNo());
        incomeNotify.setDeductChannel("PAYMENT");
        JSONObject ext = new JSONObject();
        ext.put("payFinishTime", hbRepaidTime);
        if (max == stageOrder.getTotalStage() && StagePlanStatusEnum.PAY_OFF.name().equals(Optional.ofNullable(repayDetailLogBoMap.get(max).getNotifyPlan()).orElse(new IncomeNotify.NotifyPlan()).getStatus())) {
            ext.put("settle", true);
        }
        ext.put("online", false);
        ext.put("multiShare", false);
        incomeNotify.setExt(ext.toJSONString());
        incomeNotify.setRepaymentDate(hbRepaidTimeDate);
        incomeNotify.setStageOrderNo(stageOrder.getStageOrderNo());
        incomeNotify.setUid(stageOrder.getUid());
        List<IncomeNotify.NotifyPlan> notifyPlans = Optional.ofNullable(incomeNotify.getNotifyPlans()).orElse(new ArrayList<>());
        repayDetailLogBoMap.values().stream().forEach(v -> {
            notifyPlans.add(v.getNotifyPlan());

        });
        incomeNotify.setNotifyPlans(notifyPlans);

        incomeNotifyServiceFactory.incomeNotify(incomeNotify);

    }

    private Map<Integer, StandRepayDetailLogBo> getRepayDetailLogList(ReIncomeAccountsReq req) {
        Map<Integer, StandRepayDetailLogBo> integerStandRepayDetailLogBoMap = fundStandRepayDetailLogService.listRepayLogByBizSerial(req.getBizSerial());
        if (!MapUtils.isEmpty(integerStandRepayDetailLogBoMap)) {
            return integerStandRepayDetailLogBoMap;
        }
        return fundStandRepayDetailLogService.repayDetailLogBoList(req.getStageOrderNo(), req.getStageNos());

    }

    private void check2FlagData(TransLog transLog) {
        if (transLog == null) {
            return;
        }
        if (transLog != null && TransType.INCOME.name().equals(transLog.getTransType()) && TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
            throw new RuntimeException("该笔入账已推送");
        }

        boolean ifSUCCESS = TransResultStatus.SUCCESS.name().equals(transLog.getResult());
        boolean ifIncome = TransType.INCOME.name().equals(transLog.getTransType());
        if (!ifSUCCESS && (ifIncome || !transLog.getBank().equals(transLog.getDeductChannel()))) {
            TransLog changeLog = new TransLog();
            changeLog.setTransSerial(transLog.getTransSerial());
            changeLog.setBizSerial(transLog.getBizSerial() + "_" + DateUtils.dateToString(new Date(), DateStyle.YYYYMMDDHHMMSS));
            changeLog.setResult(TransResultStatus.FAILED.name());
            transLogService.updateByPrimaryKeySelective(changeLog);
        }
    }
}
