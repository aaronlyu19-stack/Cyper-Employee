package cn.caijiajia.hbloandeal.service.card.signcard.impl.scene;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author liMingLiang
 * @date 2018/11/13
 * @description 补协议支付场景
 */
@Service
public class SignDebitCardSceneServiceImpl implements ISceneService {

    @Resource
    private SwitchConfigService switchConfigService;

    @Override
    public void assembleOtherInfo(PreBindDebitCardReq req, VCodeSendInput input) {
        req.setMobile(input.getMobile());
        req.setDefaultCard(false);
        req.setMustSendVCode(switchConfigService.offlineCardengineV2Switch());
        req.setAssetBank(null);
        req.setAssetProductId(null);
    }
}
