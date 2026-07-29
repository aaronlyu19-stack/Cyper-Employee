package cn.caijiajia.hbloandeal.service.card.signcard.impl.scene;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.hbloandeal.constants.AccountType.ACCOUNT_TYPE_LIGHT;

/**
 * 借款场景（LEND）轻资产非必须发送动码
 *
 * @author sjh
 * @date 2021/9/14 4:31 PM
 */
@Service
public class LendLightHeavyServiceImpl implements ISceneService {
    @Autowired
    private LendV2CacheService cacheService;

    @Override
    public void assembleOtherInfo(PreBindDebitCardReq req, VCodeSendInput input) {
        String loanLifeToken = input.getLoanLifeToken();
        String accountType = cacheService.getAccountType(loanLifeToken);
        if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            req.setDefaultCard(false);
            req.setMustSendVCode(false);
        } else {
            req.setDefaultCard(false);
            req.setMustSendVCode(true);
        }
    }
}
