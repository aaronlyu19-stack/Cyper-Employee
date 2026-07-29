package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanMsgTypeEnum;
import cn.caijiajia.hbloandeal.bo.loan.LendParams;
import cn.caijiajia.hbloandeal.common.constants.MsgTopic;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import cn.caijiajia.hbloandeal.service.PendingLendRequestService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountAddUpLimitService;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.loanproduct.common.constant.MessageTrigger;
import cn.caijiajia.loanproduct.common.dto.LendAuditMsg;
import cn.caijiajia.loanproduct.common.dto.LendFailMsg;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @ClassName PreLoanProducer
 * @Author wangzhenbin
 * @Date 2019/6/19 9:29 AM
 * @Version 1.0
 **/
@Component
@Slf4j
public class PreLoanProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private AccountAddUpLimitService accountAddUpLimitService;

    @Autowired
    private Configs configs;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    public void sendPreLoanMsg(PendingLendRequest pendingLendRequest, PreLoanMsgTypeEnum msgType) {
        if (LendTypeUtil.isLightPreLoan(pendingLendRequest.getLendType())) {
            LendParams lendParams = pendingLendRequestService.getLendParams(pendingLendRequest.getLendToken());
            sendLightPreLoanMsg(lendParams);
        } else {
            sendHeavyPreLoanMsg(pendingLendRequest.getUid(), msgType);
        }
    }

    public void sendLoanAuditRejectMsg(LendAuditMsg lendAuditMsg) {
        try {
            if (BusinessTypeEnum.BALANCE_TRANSFER.toString().equals(lendAuditMsg.getBusinessType()) ||
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.TRAFFIC_TRANSFER.toString().equals(lendAuditMsg.getBusinessType())) {
                lendAuditMsg.setTrigger(MessageTrigger.BT_LOAN_FAILED);
            }
            if (BusinessTypeEnum.CASH.toString().equals(lendAuditMsg.getBusinessType()) ||
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.TT_CASH.toString().equals(lendAuditMsg.getBusinessType())) {
                lendAuditMsg.setTrigger(MessageTrigger.CASH_LOAN_FAILED);
            }
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LOAN_FAILED, null, lendAuditMsg);
        } catch (Exception e) {
            log.error("Failed to send into queue: " + lendAuditMsg, e);
        }
    }

    public void sendHeavyPreLoanMsg(String uid, PreLoanMsgTypeEnum msgType) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("msgType", msgType.name());
        params.put("trigger", MsgTopic.EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG);
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG, null, params);
        } catch (Exception e) {
            log.error("Failed to EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG into queue: " + JSON.toJSONString(params), e);
        }
    }

    private void sendLightPreLoanMsg(LendParams lendParams) {
        CardBo creditCard = lendParams.getCreditCard();
        LendFailMsg lendFailMsg = LendFailMsg.builder()
                .uid(lendParams.getUid())
                .totalAmount(lendParams.getPrinciple())
                .totalStages(lendParams.getStage())
                .cardShortNo(StringUtils.right(creditCard.getCardNo(), 4))
                .availableLimit(lendParams.getAvailableLimit())
                .bankName(creditCard.getBankName())
                .trigger(MessageTrigger.BT_LOAN_FAILED_BY_BANK_JYD)
                .businessType(BusinessTypeEnum.BALANCE_TRANSFER.toString()).build();
        sendTTNoCreditLendFaildMsg(lendFailMsg);
    }

    private void sendTTNoCreditLendFaildMsg(LendFailMsg lendFailMsg) {
        try {
            String weixinNo = configs.getWeixinNo();
            lendFailMsg.setWeixinNo(weixinNo);
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LOAN_FAILED_BY_BANK, null, lendFailMsg);
        } catch (Exception e) {
            log.error("Failed to EXCHANGE_LOAN_FAILED_BY_BANK into queue: " + JSON.toJSONString(lendFailMsg), e);
        }
    }

}
