package cn.caijiajia.repayfront.audit.service.middlewareproxy.producer;

import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TNQBillQueryReq;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import cn.caijiajia.repayfront.audit.service.repay.process.dto.RepayAuditSubmitBpmContext;
import cn.caijiajia.repayfront.middleware.mq.producer.IRepayMqProducer;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditMonitorMsg;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditResultMsg;
import cn.caijiajia.repayfront.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayfront.service.flowtrace.RepayFrontFlowTraceProxy;
import cn.caijiajia.repayfront.util.MoneyUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Service
public class RepayAuditResultMsgHelper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    @Autowired
    private IRepayMqProducer repayMqProducer;
    @Autowired
    private RepayFrontFlowTraceProxy repayFrontFlowTraceProxy;
    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    public void sendMsgForAuditFinished(RepayAuditSubmitBpmContext repayAuditSubmitBpmContext, RepayAuditMonitorMsg repayAuditMonitorMsg) {
        String comment = StringUtils.trimToNull(repayAuditSubmitBpmContext.getArticleMatchInfo().getComment());
        RepayAuditResultMsg msg = assembleCommon(repayAuditMonitorMsg);
        TNQBillQueryReq tnqBillQueryReq = TNQBillQueryReq.builder().uid(repayAuditMonitorMsg.getUid()).billNos(Lists.newArrayList(repayAuditMonitorMsg.getRepayElementNo())).range(ContractQueryRangeEnum.LOAN.getRange()).build();
        TNQBillResp tnqBillResp = loanCoreFeignClient.tnqBill(tnqBillQueryReq);
        if (tnqBillResp != null && CollectionUtils.isNotEmpty(tnqBillResp.getLoanList())) {
            msg.setChannel(tnqBillResp.getLoanList().get(0).getChannel());
        }
        msg.setApproverType(repayAuditMonitorMsg.getApproverType());
        msg.setAuditStatus(repayAuditMonitorMsg.getAuditStatus());
        msg.setAuditSubmitDateStr(DATE_TIME_FORMATTER.format(LocalDateTime.ofInstant(repayAuditSubmitBpmContext.getAuditSubmitTime().toInstant(), ZoneId.systemDefault())));
        msg.setAmountStr(MoneyUtils.fen2YuanBigDecimal(repayAuditSubmitBpmContext.getRepayPolicyUserInfo().getRepayElementInfo().getOrderAmount()).toString());
        msg.setComment(TradeUtils.nvl(comment, "未通过审核，如有疑问您可在还呗App内咨询在线客服。"));

        //添加动态流程视图埋点日志
        repayFrontFlowTraceProxy.earlyAuditResult(FlowTraceBo.builder().uid(msg.getUid()).repayLifeToken(msg.getBizSerial()).build());

        repayMqProducer.sendRepayAuditResultMsg(msg);
    }

    private RepayAuditResultMsg assembleCommon(RepayAuditMonitorMsg repayAuditMonitorMsg) {
        RepayAuditResultMsg msg = new RepayAuditResultMsg();

        msg.setUid(repayAuditMonitorMsg.getUid());
        msg.setBizSerial(repayAuditMonitorMsg.getBizSerial());
        msg.setAuditBizType(repayAuditMonitorMsg.getAuditBizType());
        msg.setRepayCategory(repayAuditMonitorMsg.getRepayCategory());
        msg.setRepayElementNo(repayAuditMonitorMsg.getRepayElementNo());
        return msg;
    }
}
