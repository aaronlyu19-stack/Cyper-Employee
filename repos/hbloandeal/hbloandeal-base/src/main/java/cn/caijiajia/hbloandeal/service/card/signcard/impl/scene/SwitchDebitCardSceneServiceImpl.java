package cn.caijiajia.hbloandeal.service.card.signcard.impl.scene;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2018/11/13
 * @description
 */
@Service
public class SwitchDebitCardSceneServiceImpl implements ISceneService {

    @Override
    public void assembleOtherInfo(PreBindDebitCardReq req, VCodeSendInput input) {
        req.setMustSendVCode(false);
    }
}
