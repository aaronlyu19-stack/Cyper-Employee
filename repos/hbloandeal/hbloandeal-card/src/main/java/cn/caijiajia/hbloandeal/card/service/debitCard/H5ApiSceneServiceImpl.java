package cn.caijiajia.hbloandeal.card.service.debitCard;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.hbloandeal.card.constant.VCodeSceneEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * H5API借还款
 *
 * @author sjh
 * @date 2022/2/22 6:31 PM
 */
@Slf4j
@Service
public class H5ApiSceneServiceImpl extends AbstractDebitSceneServiceImpl implements IDebitSceneService {
    @Override
    public VCodeSendOutput handleScene(DebitBindReq debitBindReq) {
        TryBindCardReq tryBindCardReq = buildPaymentEngineReq(debitBindReq);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setCardChannel(Function.valueOf(ParameterThreadLocal.getRequestChannel()));
        tryBindCardReq.setBusiType(BusinessTypeEnum.API_ASSET);

        VCodeSceneEnum vCodeSceneEnum = VCodeSceneEnum.valueOf(debitBindReq.getScene());
        if (vCodeSceneEnum.equals(VCodeSceneEnum.H5_API_LEND)) {
            tryBindCardReq.setSceneCode(SceneCodeEnum.LEND);
            tryBindCardReq.setSubSceneCode(CommonConstant.SUBMIT);
        } else if (vCodeSceneEnum.equals(VCodeSceneEnum.H5_API_REPAY)) {
            tryBindCardReq.setSceneCode(SceneCodeEnum.REPAY);
            tryBindCardReq.setSubSceneCode(CommonConstant.SUBMIT);
        }
        return executeService(tryBindCardReq);
    }
}
