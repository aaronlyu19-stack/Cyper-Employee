package cn.caijiajia.hbloandeal.card.service.debitCard;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * H5API绑卡
 *
 * @author sjh
 * @date 2022/4/1 4:43 PM
 */
@Slf4j
@Service
public class H5ApiBindCardSceneServiceImpl extends AbstractDebitSceneServiceImpl implements IDebitSceneService{
    @Override
    public VCodeSendOutput handleScene(DebitBindReq debitBindReq) {
        //构建请求paymentEngine基本参数
        TryBindCardReq tryBindCardReq = buildPaymentEngineReq(debitBindReq);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setCardChannel(Function.valueOf(ParameterThreadLocal.getRequestChannel()));
        tryBindCardReq.setBusiType(BusinessTypeEnum.API_ASSET);
        tryBindCardReq.setSceneCode(SceneCodeEnum.LEND);
        tryBindCardReq.setSubSceneCode(CommonConstant.NEW_BIND);
        return executeService(tryBindCardReq);
    }
}
