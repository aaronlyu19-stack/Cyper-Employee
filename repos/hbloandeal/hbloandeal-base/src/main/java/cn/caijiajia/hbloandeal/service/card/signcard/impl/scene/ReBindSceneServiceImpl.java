package cn.caijiajia.hbloandeal.service.card.signcard.impl.scene;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import org.springframework.stereotype.Service;

/**
 * @author chenyeting
 * @date 2023/06/06
 * @description 重新与资方签约场景
 */
@Service
public class ReBindSceneServiceImpl implements ISceneService {

    @Override
    public void assembleOtherInfo(PreBindDebitCardReq req, VCodeSendInput input) {
        req.setMobile(input.getMobile());
        req.setDefaultCard(false);
        req.setMustSendVCode(true);
    }
}
