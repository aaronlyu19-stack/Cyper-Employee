package cn.caijiajia.fundcore.infrustracture.mq.focusloan;

import cn.caijiajia.fundcore.bo.riskbizcore.AdjustAuditResultMsg;
import cn.caijiajia.fundcore.bo.riskbizcore.LoanAuditResultMsg;
import cn.caijiajia.fundcore.bo.riskbizcore.RiskAuditStatusMsg;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.rediskey.RedisKey;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.focsuloanxd.SubjectCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.CommonConstant.KEY_JOIN;

/**
 * 小贷多主体消费者
 *
 * @author 黄士民
 * @date 2024/9/30 16:06
 */
@Slf4j
@Component
public class FocusLoanXdConsumer {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private BankSupportCheckService bankSupportCheckService;
    @Autowired
    private Configs configs;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LendLogService lendLogService;

    /**
     * 接收riskbizcore贷前审核结果消息
     * <p>
     * 风险会传所有的征信机构，资金需过滤
     *
     * @param message
     */
    public void receiveAuditResultMsg(@Payload Object message) {
        String messageStr = JSONObject.toJSONString(message);
        log.info("接收到风险审核结果消息 message={}", messageStr);
        RiskAuditStatusMsg riskAuditStatusMsg = JSONObject.parseObject(messageStr, RiskAuditStatusMsg.class);

        String lockKey = "auditResultMsg:" + riskAuditStatusMsg.getLawId();
        try {
            distributedLock.lock(lockKey);
            for (String subjectCode : riskAuditStatusMsg.getSubjectCodes()) {
                String bankEnum = SubjectCodeEnum.valueOfByType(subjectCode);
                handlerAuditResult(riskAuditStatusMsg, bankEnum);
            }

        } catch (Exception e) {
            log.warn("receiveAuditResultMsg error:" + JSONObject.toJSONString(message), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }

    }

    /**
     * 处理贷前审核结果
     *
     * @param riskAuditStatusMsg
     * @param bankEnum
     */
    private void handlerAuditResult(RiskAuditStatusMsg riskAuditStatusMsg, String bankEnum) {
        try {
            // 判断当前应用是否支持
            if (!bankSupportCheckService.isAppSupportBank(bankEnum)) {
                return;
            }
            DbKeyThreadlocalStore.setBankThreadLocal(bankEnum);
            List<CreditPortrait> creditPortraitList = creditPortraitService.queryCreditPortraitByBizSerialAndBank(riskAuditStatusMsg.getLawId(), bankEnum);
            if (CollectionUtils.isEmpty(creditPortraitList)) {
                log.warn("未查询到人行审核记录，lawId = {},bank = {}", riskAuditStatusMsg.getLawId(), bankEnum);
                return;
            }
            creditPortraitList.forEach(creditPortrait -> {
                String bank = creditPortrait.getBank();
                String auditKey = String.format(RedisKey.FOCUS_LOAN_XD_CREDIT_REDIS_KEY, bank, riskAuditStatusMsg.getUid(), riskAuditStatusMsg.getLawId());
                redisSerivce.set(auditKey, JSONObject.toJSONString(riskAuditStatusMsg), 10, TimeUnit.MINUTES);
                String bizSerial = StringUtils.isBlank(creditPortrait.getCreditType())
                        ? riskAuditStatusMsg.getLawId() : riskAuditStatusMsg.getLawId() + KEY_JOIN + creditPortrait.getCreditType();
                restoreBizFlow(bizSerial, bank);
            });
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void restoreBizFlow(String bizSerial, String bank) {
        // 可直接拉起业务流，增加时效
        String bizKey = configs.getUniteRiskControlBsKey().get(bank);
        bfTaskThreadFactory.restoreTask(bizSerial, bizKey, bank);
    }

    /**
     * 接受风控调额审核结果消息
     *
     * @param message
     */
    public void receiveAdjustAuditResultMsg(@Payload Object message) {
        String messageStr = JSONObject.toJSONString(message);
        log.info("接收到调额审核结果消息 message={}", messageStr);
        AdjustAuditResultMsg adjustAuditResultMsg = JSONObject.parseObject(messageStr, AdjustAuditResultMsg.class);

        String lockKey = "receiveAdjustAuditResultMsg:" + adjustAuditResultMsg.getBizSerialNo();
        try {
            distributedLock.lock(lockKey);
            for (String subjectCode : adjustAuditResultMsg.getSubjectCodes()) {
                String bank = SubjectCodeEnum.valueOfByType(subjectCode);
                if (!bankSupportCheckService.isAppSupportBank(bank) || StringUtils.isBlank(bank)) {
                    return;
                }
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                if (adjustAuditResultMsg.getStatus().equals(StatusEnum.INIT.name())) {
                    log.warn("调额消息状态为审核中，lawId = {},bank = {}", adjustAuditResultMsg.getBizSerialNo(), bank);
                    return;
                }
                List<CreditPortrait> creditPortraitList = creditPortraitService.queryCreditPortraitByBizSerialAndBank(adjustAuditResultMsg.getBizSerialNo(), bank);
                if (CollectionUtils.isEmpty(creditPortraitList)) {
                    log.warn("未查询到人行审核记录，lawId = {},bank = {}", adjustAuditResultMsg.getBizSerialNo(), bank);
                    return;
                }

                // 封装消息
                RiskAuditStatusMsg riskAuditStatusMsg = new RiskAuditStatusMsg();
                riskAuditStatusMsg.setHeavyStatus(adjustAuditResultMsg.getStatus().equals(StatusEnum.SUCCESS.name())
                        ? CreditStatusEnum.ACCEPTED.name() : CreditStatusEnum.DENIED.name());
                List<RiskAuditStatusMsg.Account> accountList = new ArrayList<>();
                for (AdjustAuditResultMsg.AdjustLimit adjustLimit : adjustAuditResultMsg.getAdjustLimitList()) {
                    RiskAuditStatusMsg.Account account = new RiskAuditStatusMsg.Account();
                    account.setBusinessType(adjustLimit.getBusinessType());
                    account.setLimit(adjustLimit.getLimit());
                    accountList.add(account);
                }
                riskAuditStatusMsg.setOpenAccountList(accountList);
                String auditKey = String.format(RedisKey.FOCUS_LOAN_XD_CREDIT_REDIS_KEY, bank, adjustAuditResultMsg.getUid(), adjustAuditResultMsg.getBizSerialNo());
                redisSerivce.set(auditKey, JSONObject.toJSONString(riskAuditStatusMsg), 10, TimeUnit.MINUTES);
                creditPortraitList.forEach(creditPortrait -> {
                    String bizSerial = StringUtils.isBlank(creditPortrait.getCreditType())
                            ? adjustAuditResultMsg.getBizSerialNo() : adjustAuditResultMsg.getBizSerialNo() + KEY_JOIN + creditPortrait.getCreditType();
                    restoreBizFlow(bizSerial, bank);
                });
            }
        } catch (Exception e) {
            log.warn("receiveAdjustAuditResultMsg error:" + messageStr, e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
