package cn.caijiajia.fundcore.service.pipeline.v2.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executor;

/**
 * 同步协议号，渠道号给payment
 **/
@Slf4j
@Service
public class BindCardSyncPaymentProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private ValidationFeignClient validationFeignClient;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private Executor taskExecutor;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        taskExecutor.execute(() -> {
            DbKeyThreadlocalStore.setBankThreadLocal(bindCardBo.getConfirmBindCardReq().getBank());
            syncPayment(bindCardBo);
        });
        return next();
    }


    private void syncPayment(BindCardBo bindCardBo) {
        try {
            log.info("同步协议号uid={}",bindCardBo.getConfirmBindCardReq().getUid());
            ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
            ValidationLog validationLog = validationLogService.querySuccessValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
            ShareSignContractReq.SignContractInfo signContractInfo = ShareSignContractReq.SignContractInfo.builder()
                    .contractNo(validationLog.getThirdPartyResult())
                    .thirdPartyChannel(ThirdPartyChannel.valueOf(validationLog.getThirdPartyChannel()))
                    .cardNo(validationLog.getCardNo())
                    .bankName(validationLog.getBankName())
                    .cardType(CardTypeEnum.valueOf(validationLog.getCardType()))
                    .build();
            ShareSignContractReq req = ShareSignContractReq.builder().certificateNo(validationLog.getCertificateNo())
                    .certificateType(validationLog.getCertificateType())
                    .mobile(validationLog.getMobile())
                    .name(validationLog.getName())
                    .shareFund(confirmBindCardReq.getBank())
                    .uid(validationLog.getUid())
                    .signContractInfos(Lists.newArrayList(signContractInfo))
                    .build();

            validationFeignClient.batchSaveShareSignContract(req);
        }catch (Exception e){
            log.warn("同步资方扣款协议号失败uid={}",bindCardBo.getConfirmBindCardReq().getUid(),e);
        }

    }
}
