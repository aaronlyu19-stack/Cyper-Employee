package cn.caijiajia.fundcore.service.fundcore.bindcard.check.impl;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.fundcore.bo.common.NeedConfirmBindCardResult;
import cn.caijiajia.fundcore.service.fundcore.bindcard.check.ICheckNeedConfirmBindCardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CheckNeedConfirmBindCardService implements ICheckNeedConfirmBindCardService {
    @Override
    public NeedConfirmBindCardResult checkNeedConfirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        return NeedConfirmBindCardResult.builder().needConfirmBindCard(true).build();
    }
}
