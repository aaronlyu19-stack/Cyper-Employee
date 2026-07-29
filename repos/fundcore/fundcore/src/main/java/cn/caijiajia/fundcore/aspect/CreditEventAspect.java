package cn.caijiajia.fundcore.aspect;

import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class CreditEventAspect {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Pointcut("execution(* cn.caijiajia.fundcore.service.fundcore.common.inter.IOperatorDataBase.doAfterCreditFail(..)) && args(context)")
    public void pointcutCreditFail(cn.caijiajia.bizflow.common.api.ProcessContext context) {

    }

    @Pointcut("execution(* cn.caijiajia.fundcore.service.fundcore.common.inter.IOperatorDataBase.doAfterCreditSuccess(..)) && args(context) ")
    public void pointcutCreditSuccess(cn.caijiajia.bizflow.common.api.ProcessContext context) {

    }

    @After("pointcutCreditFail(context) || pointcutCreditSuccess(context)")
    public void doAfter(cn.caijiajia.bizflow.common.api.ProcessContext context) {

        try {
            LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
            log.info("授信事件监听,{}", JSONObject.toJSONString(lendTransBo));
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (creditInfo == null) {
                return;
            }
            CreditInfoMsg creditInfoMsg = CreditInfoMsg.builder()
                    .creditAvailableLimit(creditInfo.getCreditAvailableLimit())
                    .creditLimit(creditInfo.getCreditLimit())
                    .creditStatus(creditInfo.getCreditStatus())
                    .bankAccountNo(creditInfo.getBankAccountNo())
                    .accountStatus(creditInfo.getAccountStatus())
                    .creditAt(creditInfo.getCreditAt())
                    .creditEndAt(DateUtils.stringToDate(creditInfo.getRsv2()))
                    .uid(creditInfo.getUid())
                    .channel(creditInfo.getChannel())
                    .fundInterestRate(creditInfo.getFundInterestRate())
                    .userType(creditInfo.getUserType())
//                    .temporaryTotalLimit(creditInfo.getTemporaryTotalLimit())
//                    .temporaryAvailableLimit(creditInfo.getTemporaryAvailableLimit())
//                    .temporaryDueDate(creditInfo.getTemporaryDueDate())

                    .build();
            bankDockingProducer.sendCreditFinishMsg(creditInfoMsg);

        } catch (Exception e) {
            log.warn("事件监听异常:{}", JSON.toJSONString(context), e);
        }
    }

}
