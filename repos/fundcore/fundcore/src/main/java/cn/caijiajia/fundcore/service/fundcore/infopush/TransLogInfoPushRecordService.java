package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayInfoPushBo;
import cn.caijiajia.fundcore.bo.common.RepayPushInfoResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.fundcore.infopush.GwPreInfoPushService.COMMONPUSHINFORESULT;
import static cn.caijiajia.fundcore.service.fundcore.infopush.SerialInpushGenerator.COMMON_SERIAL_KEY;

@Service
@Slf4j
public class TransLogInfoPushRecordService extends AbstractInfoPushRecordService <RepayInfoPushBo, TransLogInfoRecordIdentifier> {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Override
    public TransLogInfoRecordIdentifier init(RepayInfoPushBo repayInfoPushBo) {
        TransLog transLog;
        TransLogInfoRecordIdentifier attch = repayInfoPushBo.getAttch(TransLogInfoRecordIdentifier.class);
        if (attch != null) {
            return attch;
        }
        if (repayInfoPushBo.getAllRepay()) {
            transLog = earlySettle().initTransLog(repayInfoPushBo);
        } else {
            transLog = normalRepay().initTransLog(repayInfoPushBo);
        }
        transLogService.insertTransLog(transLog);
        return new TransLogInfoRecordIdentifier(transLog);
    }

    @Override
    protected InfoPushRecord done0(TransLogInfoRecordIdentifier transLogInfoRecordIdentifier, RepayInfoPushBo repayInfoPushBo) {
        TransLog transLog;
        if (repayInfoPushBo.getAllRepay()) {
            transLog = earlySettle().updateTransLog(transLogInfoRecordIdentifier.getBizSerial(), repayInfoPushBo);
        } else {
            transLog = normalRepay().updateTransLog(transLogInfoRecordIdentifier.getBizSerial(), repayInfoPushBo);
        }
        return new TransLogInfoPushRecord(repayInfoPushBo, transLog);
    }


    private interface TransLogProcess {
        TransLog initTransLog(RepayInfoPushBo repayInfoPushBo);

        TransLog updateTransLog(String bizSerial, RepayInfoPushBo repayInfoPushBo);
    }

    private abstract class TransLogProcessUpdate implements TransLogProcess {
        @Override
        public TransLog updateTransLog(String bizSerial, RepayInfoPushBo repayInfoPushBo) {
            RepayPushInfoResult attch = repayInfoPushBo.getAttch(COMMONPUSHINFORESULT, RepayPushInfoResult.class);
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            switch (attch.getStatus()) {
                case SUCCESS:
                    transLog.setResult(TransResultStatus.SUCCESS.toString());
                    transLog.setSerialNo(repayInfoPushBo.getAttch(COMMON_SERIAL_KEY, String.class));
                    break;
                case FAIL:
                    transLog.setResult(TransResultStatus.FAILED.toString());
                    break;
                case NOT_EXIST:
                    transLog.setResult(TransResultStatus.FAILED.toString());
                    transLog.setMessage("交易不存在");
                    break;
                default:
                    throw new CjjServerException(1001, String.format("交易状态为结束 bizSerial=%s 状态=%s", bizSerial, attch.getStatus()));

            }
            transLog.setMerchDate(new Date());
            transLog.setCreatedAt(null);
            transLog.setUpdatedAt(null);
            transLogService.updateTransLogByBizSerial(transLog, bizSerial);
            return transLog;
        }
    }

    private TransLogProcess normalRepay() {
        return new TransLogProcessUpdate() {
            @Override
            public TransLog initTransLog(RepayInfoPushBo repayInfoPushBo) {

                StagePlan stagePlan = repayInfoPushBo.getStagePlanList().get(0);
                String bizSerial = UUID.randomUUID().toString();
                TransLog transLog = new TransLog();
                transLog.setTransSerial(bizSerial);
                transLog.setBizSerial(bizSerial);
                transLog.setTransType(TransType.REPAY.toString());
                transLog.setSubTransType(TransType.REFUND.toString());
                transLog.setStageOrderNo(stagePlan.getStageOrderNo());
                transLog.setBeginStage(stagePlan.getStageNo());
                transLog.setEndStage(stagePlan.getStageNo());
                transLog.setResult(TransResultStatus.UNKNOWN.toString());
                transLog.setTryNo("0");
                transLog.setUid(repayInfoPushBo.getStageOrder().getUid());
                transLog.setAmount(repayInfoPushBo.getRepayAmount());
                transLog.setReconState(ReconResultStatus.UNRECON.toString());
                transLog.setBank(repayInfoPushBo.getBank());
                transLog.setDeductChannel(repayInfoPushBo.getBank());
                return transLog;
            }
        };
    }

    private TransLogProcess earlySettle() {
        return new TransLogProcessUpdate() {
            @Override
            public TransLog initTransLog(RepayInfoPushBo repayInfoPushBo) {
                List<StagePlan> planList= stagePlanService.getStagePlanByStageOrderNo(repayInfoPushBo.getStageOrder().getStageOrderNo()).stream().filter(plan -> !StagePlanStatusEnum.PAY_OFF.toString().equals(plan.getFundStatus())&&
                        !new DateTime(plan.getRepayDate()).plusDays(configs.getFundcoreRepayGracePeriod().getOrDefault(repayInfoPushBo.getBank(),3)).isBeforeNow()).sorted(Comparator.comparing(StagePlan::getStageNo)).collect(Collectors.toList());
                StagePlan stagePlan = planList.get(0);
                String bizSerial = UUID.randomUUID().toString();
                TransLog transLog = new TransLog();
                transLog.setTransSerial(bizSerial);
                transLog.setBizSerial(bizSerial);
                transLog.setTransType(TransType.REPAY.toString());
                transLog.setSubTransType(TransType.REFUND.toString());
                transLog.setStageOrderNo(stagePlan.getStageOrderNo());
                transLog.setBeginStage(stagePlan.getStageNo());
                transLog.setEndStage(repayInfoPushBo.getStageOrder().getTotalStage());
                transLog.setResult(TransResultStatus.UNKNOWN.toString());
                transLog.setTryNo("0");
                transLog.setUid(repayInfoPushBo.getStageOrder().getUid());
                transLog.setAmount(repayInfoPushBo.getRepayAmount());
                transLog.setReconState(ReconResultStatus.UNRECON.toString());
                transLog.setBank(repayInfoPushBo.getBank());
                transLog.setDeductChannel(repayInfoPushBo.getBank());
                return transLog;
        }

    };

}
}
