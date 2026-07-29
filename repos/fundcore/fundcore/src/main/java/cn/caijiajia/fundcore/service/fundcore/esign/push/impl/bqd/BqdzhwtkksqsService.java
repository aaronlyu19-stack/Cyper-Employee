package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bqd;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 青岛银行账户委托扣款授权书
 * bqdbank.zhwtkksqs
 */

@Slf4j
@Service
public class BqdzhwtkksqsService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private ObtainCardService obtainCardService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        List<String> stageOrders = eSignConfigs.getEsignStageOrder().getOrDefault(lendForm.getBank(), null);
        String repair = "false";
        if (CollectionUtils.isNotEmpty(stageOrders) && stageOrders.contains(stageOrderNo)) {
            repair = "true";
        }
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair).build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());

        CardVo cardInfo = obtainCardService.getCardInfo(lendForm.getCreditCardNo());
        params.put("bankName", cardInfo.getBankName());
        params.put("cardNo", cardInfo.getCardNo());
        params.put("signDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
