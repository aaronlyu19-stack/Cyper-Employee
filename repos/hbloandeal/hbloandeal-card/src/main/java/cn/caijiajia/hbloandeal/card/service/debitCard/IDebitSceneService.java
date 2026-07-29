package cn.caijiajia.hbloandeal.card.service.debitCard;

import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;

/**
 * 接口描述：储蓄卡场景相关处理
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2022/1/12 10:39 上午
 */

public interface IDebitSceneService {

    VCodeSendOutput handleScene(DebitBindReq debitBindReq);

}
