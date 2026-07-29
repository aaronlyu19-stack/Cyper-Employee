package cn.caijiajia.hbloandeal.service.card.signcard.impl.scene;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2018/11/13
 * @description
 */
@Service
public class BindDebitCardSceneServiceImpl implements ISceneService {

    @Override
    public void assembleOtherInfo(PreBindDebitCardReq req, VCodeSendInput input) {
        if (null != input.getCardNo()) {
            //更换手机号时卡号传入可能为空。是否更新手机号UpdateMobile重新判断
            req.setCardNo(input.getCardNo());
        }
        req.setUpdateMobile(!StringUtils.equals(input.getMobile(), req.getMobile()));
        req.setMobile(input.getMobile());
        req.setDefaultCard(false);
        req.setMustSendVCode(true);
    }
}
