package cn.caijiajia.fundcore.service.fundcore.setdefaultcard.haiercfc;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.setdefaultcard.ISetDefaultCardService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-08-12.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.HAIERCFC)
public class HaiercfcSetDefaultCardService implements ISetDefaultCardService {


    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainCardService obtainCardService;

    @Override
    public CardResp setDefaultCard(CardReq cardReq) {
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(cardReq.getUid(), cardReq.getCardNo());

        CardTreatStatus cardTreatStatus = CardTreatStatus.FAILED;
        String failMsg = "该卡还未签约";
        if (validationLog != null) {
            TryBindCardResult tryBindCardResult = sendUpdateCardInfo(cardReq);
            if (tryBindCardResult != null && StatusEnum.SUCCESS.equals(tryBindCardResult.getStatus())) {
                // 清除默认卡
                validationLogService.clearDefaultCardOriginal(cardReq.getUid());
                // 更新默认卡
                validationLogService.updateDefaultCardOriginal(cardReq.getUid(), cardReq.getCardNo());
                cardTreatStatus = CardTreatStatus.SUCCESS;
                failMsg = StringUtils.isNotBlank(tryBindCardResult.getRetMsg()) ? tryBindCardResult.getRetMsg() : "";
            }
        }

        CardResp cardResp = new CardResp();
        cardResp.setCardTreatStatus(cardTreatStatus);
        cardResp.setFailMsg(failMsg);
        return cardResp;
    }

    private TryBindCardResult sendUpdateCardInfo(CardReq cardReq) {
        List<String> loanNos = queryLendingLoanNos(cardReq.getUid());

        CardVo cardInfo = obtainCardService.getCardInfo(cardReq.getCardNo());

        JSONObject reqJson = new JSONObject();
        reqJson.put("loanNoList", loanNos);
        reqJson.put("repayCard", cardInfo);

        return fundGatewayAdaptor.sendMsg(DbKeyThreadlocalStore.getBankThreadLocal(), TransCodeEnum.UPDATE_REPAY_CARD,
                JSONObject.toJSONString(reqJson), TryBindCardResult.class);
    }

    private List<String> queryLendingLoanNos(String uid) {
        List<StageOrder> stageOrderList = stageOrderService.queryStageOrderByUidAndStatus(uid);
        return stageOrderList.stream().map(StageOrder::getLoanReceiptNo).collect(Collectors.toList());
    }
}
