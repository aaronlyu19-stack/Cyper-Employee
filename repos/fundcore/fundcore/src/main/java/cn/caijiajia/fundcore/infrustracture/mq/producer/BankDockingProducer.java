package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.bankgateway.common.bo.FileTransferMsgBo;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.BankRabbitConstants;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.dto.LendAndCreditDto;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.income.SpecialCompensationNotice;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.infrustracture.mq.constant.MqExchangeConstant;
import cn.caijiajia.fundcore.infrustracture.mq.info.RepayResultMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.info.StageOrderLifeCycleMsgBo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * Created by heshuyuan on 17/11/22.
 */
@Slf4j
@Service
public class BankDockingProducer {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendPausedEmail(String  message) {
        try {
            rabbitTemplate.convertAndSend(CommonConstant.PAUSED_ORDER_EMAIL_SEND_EXCHANGE, null, message);
        } catch (Exception e) {
            log.warn("Failed to send pausedOrder email msg into queue: " + message, e);
        }
    }

    public void sendReconResult(ReconResultBo reconResultBo) {
        try {
            rabbitTemplate.convertAndSend(BankRabbitConstants.EXCHANGE_RECON_RESULT_MSG, null, reconResultBo);
        } catch (Exception e) {
            log.warn("Failed to send recon result msg into queue: " + JSON.toJSONString(reconResultBo), e);
        }
    }

    public void sendReconDiffInfo(ReconDiffInfoBo reconDiffInfoBo) {
        try {
            rabbitTemplate.convertAndSend(BankRabbitConstants.EXCHANGE_RECON_DIFF_INFO_MSG, null, reconDiffInfoBo);
        } catch (Exception e) {
            log.warn("Failed to send recon diff info msg into queue: " + JSON.toJSONString(reconDiffInfoBo), e);
        }
    }

    public void sendProfitAccountTrade(AccountTradeReq req) {
        try {
            rabbitTemplate.convertAndSend(BankRabbitConstants.EXCHANGE_PROFIT_ACCOUNT_TRADE_MSG, null, req);
        } catch (Exception e) {
            log.warn("Failed to send profit account trade msg into queue: " + JSON.toJSONString(req), e);
        }
    }

    public void sendLendAndCreditMsg(LendAndCreditDto lendAndCreditDto) {
        try {
            rabbitTemplate.convertAndSend(BankRabbitConstants.EXCHANGE_LEND_CREDIT_INFO, null, lendAndCreditDto);
        } catch (Exception e) {
            log.warn("Failed to send bank lendAndCredit msg into queue: " + JSON.toJSONString(lendAndCreditDto), e);
        }
    }

    public void sendCompensateIncomeMsg(CompensateIncomeMsg msg) {
        try {
            rabbitTemplate.convertAndSend(BankRabbitConstants.EXCHANGE_COMPENSATE_INCOME, null, msg);
        } catch (Exception e) {
            log.warn("Failed to send compensate income msg into queue: " + JSON.toJSONString(msg), e);
        }
    }

    public void sendLendFailReason(Date lendDate, String failReason, String bank, Integer amount, String uid, String stageOrderNo) {
        Map<String, Object> msg = Maps.newHashMap();
        msg.put("lendDate", lendDate);
        msg.put("failReason", failReason);
        msg.put("bank", bank);
        msg.put("uid", uid);
        msg.put("amount", amount);
        msg.put("stageOrderNo", stageOrderNo);
        try {
            rabbitTemplate.convertAndSend("pay.exchange.lendFailReason", null, msg);
        } catch (Exception e) {
            log.warn("Failed to send lend fail reason msg into queue: " + JSON.toJSONString(msg), e);
        }
    }

    public void sendBankRepayDateMsg(BankStageOrderBo bankStageOrderBo) {
        try {
            rabbitTemplate.convertAndSend("bankgateway.exchange.bankRepayDateInfo", null, bankStageOrderBo);
        } catch (Exception e) {
            log.warn("Failed to send bank repay date msg into queue: " + JSON.toJSONString(bankStageOrderBo), e);
        }
    }

    public void sendPlanSynSuccess() {
        Map<String, Object> msg = Maps.newHashMap();
        msg.put("Date", new Date());
        msg.put("bank", DbKeyThreadlocalStore.getBankThreadLocal());
        try {
            rabbitTemplate.convertAndSend("fundcore.exchange.bankPlanSynSuccess", null, msg);
        } catch (Exception e) {
            throw new CjjServerException(1001, "Failed to send plan  into queue:" + JSON.toJSONString(msg), e);
        }
    }

    public void sendSpecialCompensationNotice(SpecialCompensationNotice specialCompensationNotice) {
        try {
            rabbitTemplate.convertAndSend("accountsettlement.exchange.specialCompensationNotice", null, specialCompensationNotice);
        } catch (Exception e) {
            log.warn("Failed to send specialCompensationNotice income msg into queue: " + JSON.toJSONString(specialCompensationNotice), e);
        }
    }

    /**
     * 发送消息至RE
     *
     * @param repayApplySubmitReq
     */
    public void sendBatchDeductNotify(RepayApplySubmitReq repayApplySubmitReq) {
        try {
            rabbitTemplate.convertAndSend("fundcore.exchange.batchDeduct.success.notify", null, repayApplySubmitReq);
        } catch (Exception e) {
            log.warn("Failed to send re batch deduction msg into queue: " + JSON.toJSONString(repayApplySubmitReq), e);
        }
    }

    public void sendDxalBankCompensatoryFilePath(String filePath) {
        Map<String, String> map = Maps.newHashMap();
        try {

            map.put("filePath", filePath);
            rabbitTemplate.convertAndSend("fundcore.dxalbank.compensatory.file", null, map);
        } catch (Exception e) {
            log.warn("Failed to send re batch deduction msg into queue: " + JSON.toJSONString(map), e);
        }
    }

    public void sendRepayResultMsg(RepayResultMsgBo repayResultMsgBo) {
        try {
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_REPAY_RESULT, null, repayResultMsgBo);
        } catch (Exception e) {
            log.warn("Failed to send fundcore repay resylt msg into queue: ", e);
        }
    }

    public void sendCreditFinishMsg(CreditInfoMsg creditInfoMsg) {
        try {
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_CREDIT_FINISH_RESULT, null, creditInfoMsg);
        } catch (Exception e) {
            log.warn("Failed to send fundcore repay resylt msg into queue: ", e);
        }
    }



    /**
     * 发送节点状态
     * @param stageOrderLifeCycleMsgBo
     */
    public void sendBizFlowStatusMsg(StageOrderLifeCycleMsgBo stageOrderLifeCycleMsgBo) {
        try {
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_BIZ_FLOW_STATUS_CHANGE, null, stageOrderLifeCycleMsgBo);
        } catch (Exception e) {
            log.warn("failed to send bizflow status msg into queue: ", e);
        }
    }

    /**
     * 发送节点状态
     * @param fileTransferMsgBo
     */
    public void sendFileTransferMsg(FileTransferMsgBo fileTransferMsgBo) {
        try {
            log.info("send file transfer msg {}", JSON.toJSONString(fileTransferMsgBo));
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_FUND_FILE_TRANSFER, null, fileTransferMsgBo);
        } catch (Exception e) {
            log.warn("send file transfer msg into queue error", e);
        }
    }

    /**
     * 发送灰度对比消息
     * @param grayCompareMessageBo 灰度对比消息BO
     */
    public void sendGrayCompareMsg(cn.caijiajia.fundcore.bo.common.GrayCompareMessageBo grayCompareMessageBo) {
        try {
            log.info("[灰度-消息发送] 发送灰度对比消息, bizIdentifier={}, uid={}, bank={}, assetId={}",
                    grayCompareMessageBo.getBizIdentifier(),
                    grayCompareMessageBo.getUid(),
                    grayCompareMessageBo.getBank(),
                    grayCompareMessageBo.getAssetId());
            rabbitTemplate.convertAndSend(MqExchangeConstant.EXCHANGE_GRAY_COMPARE, null, grayCompareMessageBo);
        } catch (Exception e) {
            log.warn("[灰度-消息发送] 发送灰度对比消息失败, bizIdentifier={}, uid={}, bank={}, assetId={}",
                    grayCompareMessageBo.getBizIdentifier(),
                    grayCompareMessageBo.getUid(),
                    grayCompareMessageBo.getBank(),
                    grayCompareMessageBo.getAssetId(), e);
        }
    }

}
