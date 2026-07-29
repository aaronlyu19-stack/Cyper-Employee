package cn.caijiajia.hbloandeal.service.lendv3;

import cn.caijiajia.hbloandeal.common.constants.SwitchConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.lend.TryLendService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author: gyk
 * @describle:借款1.0
 **/
@Slf4j
@Service
public class LendV1Resolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private Configs configs;

    @Autowired
    private TryLendService tryLendService;

    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req tryLendV2Req) {
        log.info("开始走借款1.0 /tryLend 逻辑，tryLendV2Req：{}", tryLendV2Req);
        TryLendReq tryLendReq = tryLendV2Req.obtainTryLendReq();

        String loanLifeToken = tryLendV2Req.getLoanLifeToken();
        if (StringUtils.isEmpty(loanLifeToken)) {
            loanLifeToken = UUID.randomUUID().toString();
            tryLendV2Req.setLoanLifeToken(loanLifeToken);
        }

        TryLendResp tryLendResp;
        tryLendReq.setSupplementInLoaning(SwitchConstants.SUPPLEMENT_IN_LOANING_SWITCH_ON == configs.getSupplementInLoaningSwitch());
        tryLendReq.setCjjId(tryLendV2Req.getCjjId());
        tryLendReq.setDeviceInfo(tryLendV2Req.getDeviceInfo());
        tryLendReq.setLoanLifeToken(loanLifeToken);
        tryLendReq.setIsOptionalSupplement(tryLendV2Req.getIsOptionalSupplement());
        tryLendResp = tryLendService.tryLend(tryLendReq);
        if (TryLendV2NextStep.NEXT_STEP_SUPPLEMENT_LIST.name().equals(tryLendResp.getTryLendNextStep().name())
                || TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT.name().equals(tryLendResp.getTryLendNextStep().name())) {
            return TryLendV2Resp.builder().nextStep(TryLendV2NextStep.valueOf(tryLendResp.getTryLendNextStep().name()))
                    .loanSupplementList(tryLendResp.getLoanSupplementList())
                    .contactInfo(tryLendResp.getContactInfo())
                    .exitInterceptInfo(tryLendResp.getExitInterceptInfo())
                    .loanSupplementUniqueId(tryLendResp.getLoanSupplementUniqueId())
                    .loanLifeToken(tryLendV2Req.getLoanLifeToken())
                    .build();
        }
        return TryLendV2Resp.builder().nextStep(TryLendV2NextStep.NEXT_STEP_SWITCH_OLD_LOGIC).loanLifeToken(tryLendV2Req.getLoanLifeToken()).oldProcessResp(tryLendResp).build();
    }
}
