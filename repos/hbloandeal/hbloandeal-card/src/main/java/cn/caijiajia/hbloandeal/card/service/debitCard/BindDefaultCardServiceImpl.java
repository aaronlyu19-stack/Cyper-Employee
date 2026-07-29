package cn.caijiajia.hbloandeal.card.service.debitCard;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.unbind.UnBindCardV2Service;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 功能描述：设置代扣账户
 * 获取待还和放款中资方
 * 如果资方数量超过1家，直接报错
 * 其他使用资方调用绑卡接口
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2022/3/8 11:24 AM
 */

@Slf4j
@Service
public class BindDefaultCardServiceImpl extends AbstractDebitSceneServiceImpl implements IDebitSceneService {

    @Autowired
    private UnBindCardV2Service unBindCardV2Service;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Override
    public VCodeSendOutput handleScene(DebitBindReq debitBindReq) {
        //获取订单信息
        Set<BankAssetBo> banks = Sets.newHashSet();
        Set<String> bankNames = Sets.newHashSet();
        if (ParameterThreadLocal.getRequestChannel().endsWith("API")) {
            banks = unBindCardV2Service.getPendingAPIOrderBanks(ParameterThreadLocal.getUid(), banks, bankNames);
        }

        if (CollectionUtils.isNotEmpty(banks)) {
            log.info("要绑定代扣账户,{}", JSON.toJSONString(banks));
            if (bankNames.size() > 1) {
                log.info("出现多笔订单需要绑定代扣账户,{}", JSON.toJSONString(bankNames));
                throw signCardService.buildUnifyCodeException("503010001");
            }
            for (BankAssetBo bank : banks) {
                debitBindReq.setBank(bank.getBank());
                debitBindReq.setAssetId(bank.getAssetId());
            }
        }

        TryBindCardReq tryBindCardReq = buildPaymentEngineReq(debitBindReq);
        tryBindCardReq.setSubSceneCode(CommonConstant.SUBMIT);
        tryBindCardReq.setCardChannel(Function.valueOf(ParameterThreadLocal.getRequestChannel()));
        tryBindCardReq.setBusiType(BusinessTypeEnum.API_ASSET);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setSceneCode(SceneCodeEnum.WALLET);
        // 子场景码优化REQ-23351 后续清理上面subscenecode逻辑
        if (switchConfigService.bindCardSubSceneCodeSwitch() && StringUtils.isNotBlank(debitBindReq.getSubScene())) {
            tryBindCardReq.setSubSceneCode(configs.getBindCardSubSceneCodes().get(debitBindReq.getSubScene()));
        }
        return executeService(tryBindCardReq);
    }
}
