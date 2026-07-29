package cn.caijiajia.fundcore.service.standard.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用于同步资方的协议号到payment，一般用于确认绑卡的后续流程
 * <p>
 * Created by huangshimin on 2022-05-24.
 */
@Slf4j
@Service
public class FundStandardSyncFundContractNoToPaymentProcess extends AbstractStandardBizFlowProcess<BindCardBo> {

    @Autowired
    private ValidationFeignClient validationFeignClient;
    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {

        try {
            log.info("同步协议号uid={}", bindCardBo.getConfirmBindCardReq().getUid());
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
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("同步资方扣款协议号失败uid={}", bindCardBo.getConfirmBindCardReq().getUid(), e);
        }
        return createPausedProcessResult("同步资方扣款协议号失败");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}



