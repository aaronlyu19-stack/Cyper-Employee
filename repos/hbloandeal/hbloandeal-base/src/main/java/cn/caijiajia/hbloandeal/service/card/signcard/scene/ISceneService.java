package cn.caijiajia.hbloandeal.service.card.signcard.scene;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2018/11/13
 * @description
 */
@Service
public interface ISceneService {

    /**
     * 集合其他需要的输入参数
     *
     * @param req
     * @param input
     */
    void assembleOtherInfo(PreBindDebitCardReq req, VCodeSendInput input);
}
