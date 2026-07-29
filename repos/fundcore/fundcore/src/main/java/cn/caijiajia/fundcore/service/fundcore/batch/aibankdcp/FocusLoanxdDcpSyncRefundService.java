package cn.caijiajia.fundcore.service.fundcore.batch.aibankdcp;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.refund.RefundTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonRefundService;
import cn.caijiajia.fundcore.service.fundcore.refund.AibankdcpRefundService;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 黄士民
 * @deprecated 小贷 dcop 退款服务类
 * @date 2024/12/12 14:17
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.FOCUS_LOAN_XD)
public class FocusLoanxdDcpSyncRefundService extends CommonRefundService {

    @Autowired
    private AibankdcpRefundService aibankdcpRefundService;

    @Override
    public Integer getCount(Date date) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andTransTypeEqualTo(TransType.REFUND.name()).andResultEqualTo(StatusEnum.INIT.name())
                .andMerchDateEqualTo(date).andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        return this.transLogService.countByExample(example);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {


        TransLogExample example = new TransLogExample();
        example.createCriteria().andTransTypeEqualTo(TransType.REFUND.name())
                .andResultEqualTo(StatusEnum.INIT.name()).andMerchDateEqualTo(date).andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        example.setOrderByClause("id limit " + begin + "," + limit);

        List<TransLog> transLogs = this.transLogService.selectTransLogsWithBlobs(example);

        transLogs.stream().filter(transLog -> {
            String rsv1 = transLog.getRsv1();
            try {
                IncomeNotify incomeNotify = JSONObject.parseObject(transLog.getRespInfo(), IncomeNotify.class);
                rsv1 = incomeNotify.getExt();
            } catch (Exception e) {
                log.warn("退货转换respInfo异常", e);
            }
            //是否全部退货，全部退货不处理
            return StringUtils.isBlank(rsv1) || !TransType.REFUND_ALL.name().equals(JSONObject.parseObject(rsv1).getString("refundType"));
        }).forEach(transLog -> {
            //判断是否有退货成功的流水，如果存在则跳过
            if (!existsSuccessTransLog(transLog) && !isStageOrderSettleUp(transLog.getStageOrderNo())) {

                List<StagePlan> stagePlans = this.stagePlanService.getStagePlanByStageOrderNo(transLog.getStageOrderNo());
                stagePlans = stagePlans.stream().filter(stagePlan -> StagePlanStatus.LENDING.name().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
                // 将资方已结清的排除，重新设置起始期次
                List<Integer> integers = stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());

                // 排除正在推送入账的分期
                List<TransLog> transLogList = transLogService.selectTransLogListByOrderNoAndTransType(transLog.getStageOrderNo(), TransType.INCOME.name());
                if (CollectionUtils.isNotEmpty(transLogList)) {
                    List<Integer> incomeList = transLogList.stream().map(TransLog::getBeginStage).collect(Collectors.toList());
                    integers.removeAll(incomeList);
                }

                transLog.setBeginStage(Collections.min(integers));

                changeTransLogStatusUnknown(transLog);

                StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());

                aibankdcpRefundService.createRepayBizFlowTask(transLog.getBank(), stagePlans, stageOrder, transLog.getBizSerial(), false, new JSONObject());
            } else {
                log.info("该笔订单已处理过，无需再次处理,{}", JSON.toJSONString(transLog));
                this.transLogService.updateTransLogSuccess(transLog.getBizSerial(), "该笔订单已处理过，无需再次处理");
            }

        });

    }

    private boolean existsSuccessTransLog(TransLog transLog) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andTransTypeEqualTo(TransType.REFUND.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name())
                .andStageOrderNoEqualTo(transLog.getStageOrderNo()).andBankEqualTo(transLog.getBank());
        List<TransLog> transLogs = this.transLogService.selectTransLogsWithBlobs(example);
        return CollectionUtils.isNotEmpty(transLogs);
    }

    private boolean isStageOrderSettleUp(String stageOrderNo) {
        StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        return StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus());
    }

    @Override
    public void handleTaskByOrderNo(String orderNo) {

        TransLogExample example = new TransLogExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(TransType.REFUND.name()).andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<TransLog> transLogs = this.transLogService.selectTransLogsWithBlobs(example);
        if (CollectionUtils.isNotEmpty(transLogs) && transLogs.stream().anyMatch(transLog -> StatusEnum.UNKNOWN.name().equals(transLog.getResult()))) {
            log.warn("{}，该笔订单已存在处理中的退货请求，本次请求不再处理", orderNo);
            return;
        }

        StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = this.stagePlanService.getStagePlanByStageOrderNo(orderNo);
        stagePlans = stagePlans.stream().filter(stagePlan -> StagePlanStatus.LENDING.name().equals(stagePlan.getFundStatus())).collect(Collectors.toList());

        TransLog transLog = addTransLogInfo(orderNo, stageOrder.getUid(), stagePlans.stream().min(Comparator.comparing(StagePlan::getStageNo)).get().getStageNo(), stagePlans.stream().max(Comparator.comparing(StagePlan::getStageNo)).get().getStageNo());

        aibankdcpRefundService.createRepayBizFlowTask(stageOrder.getFund(), stagePlans, stageOrder, transLog.getBizSerial(), false, new JSONObject());


    }

    private TransLog addTransLogInfo(String stageOrderNo, String uid, int beginStage, int endStage) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UuidUtils.getUuid());
        transLog.setBizSerial(UuidUtils.getUuid());
        transLog.setTransType(TransType.REFUND.name());
        transLog.setSubTransType(TransType.REFUND.name());
        transLog.setBatchNo(transLog.getBizSerial());
        transLog.setStageOrderNo(stageOrderNo);
        transLog.setBeginStage(beginStage);
        transLog.setEndStage(endStage);
        transLog.setResult(StatusEnum.UNKNOWN.name());
        transLog.setUid(uid);
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setDeductChannel("PAYMENT");
        transLog.setMerchDate(new Date());
        this.transLogService.insertTransLog(transLog);
        return transLog;
    }

    private void changeTransLogStatusUnknown(TransLog transNog) {

        TransLog transLog = new TransLog();
        transLog.setBizSerial(transNog.getBizSerial());
        transLog.setResult(StatusEnum.UNKNOWN.name());
        transLog.setBeginStage(transNog.getBeginStage());
        this.transLogService.updateTransLogByBizSerial(transLog, transNog.getBizSerial());
    }

    private RefundTransBo buildRefundTransBo(String stageOrderNo, Date holdDate) {
        return RefundTransBo.builder()
                .stageOrderNo(stageOrderNo)
                .isHold(true)
                .holdDate(holdDate)
                .isRefundAll(false).build();
    }
}