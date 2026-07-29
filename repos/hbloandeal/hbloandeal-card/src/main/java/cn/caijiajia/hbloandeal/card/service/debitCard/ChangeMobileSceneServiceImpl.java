package cn.caijiajia.hbloandeal.card.service.debitCard;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：变更手机号场景处理
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2022/1/12 2:09 下午
 */

@Slf4j
@Service
public class ChangeMobileSceneServiceImpl extends AbstractDebitSceneServiceImpl implements IDebitSceneService {
    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private SwitchConfigService switchConfigService;

    /**
     * 处理场景的服务
     *
     * @param debitBindReq 请求参数
     * @return
     */
    @Override
    public VCodeSendOutput handleScene(DebitBindReq debitBindReq) {
        TryBindCardReq tryBindCardReq = buildPaymentEngineReq(debitBindReq);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setSceneCode(SceneCodeEnum.WALLET);
        // 子场景码优化REQ-23351 后续清理上面subscenecode逻辑
        if (switchConfigService.bindCardSubSceneCodeSwitch() && StringUtils.isNotBlank(debitBindReq.getSubScene())) {
            tryBindCardReq.setSubSceneCode(configs.getBindCardSubSceneCodes().get(debitBindReq.getSubScene()));
        }

        if (ParameterThreadLocal.getRequestChannel().endsWith("API")) {
            tryBindCardReq.setCardChannel(Function.valueOf(ParameterThreadLocal.getRequestChannel()));
        }

        return executeDebitService(tryBindCardReq, debitBindReq);
    }

    /**
     * 轻资产预借款子场景码
     *
     * @param tryBindCardReq
     */
//    public void lightPreLend(DebitBindReq debitBindReq, TryBindCardReq tryBindCardReq) {
//        String lendType = lendV2CacheService.getLendType(debitBindReq.getLoanLifeToken());
//        if (StringUtil.isNotEmpty(lendType) && lendType.equals(LendTypeEnum.LIGHT_PRELOAN.name())) {
//            tryBindCardReq.setSubSceneCode("preloan_L");
//        }
//    }
}
