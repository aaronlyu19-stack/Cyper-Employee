package cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.imp;


import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;
import cn.caijiajia.bankgateway.common.constant.CardInfo;
import cn.caijiajia.bankgateway.common.constant.UseType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.DefaultCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@SupportBank(value = BankEnum.PSBCXJ, supportBanks = {BankEnum.ZYXFBANK, BankEnum.PPDAIFUND, BankEnum.SRCBANK, BankEnum.HAIERCFC,
        BankEnum.WLSKFUND, BankEnum.SMYFUND, BankEnum.QHJT, BankEnum.HBXJBANK, BankEnum.FENQILEFUND, BankEnum.DUXIAOMAN
        , BankEnum.JDGOLDBAR, BankEnum.XISHANG, BankEnum.ZAFR, BankEnum.ZYXJBANK, BankEnum.ZYXFBANKV4, BankEnum.FMBANK
        , BankEnum.JRFUND, BankEnum.XWBANK, BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.XHQB, BankEnum.YXHFUND,BankEnum.QMQB,BankEnum.HXHFUND,
        BankEnum.ORANGEFUND,BankEnum.YQGFUND,BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.YINGXIAOHUA,BankEnum.HAIERGXJ,BankEnum.XHYFUND,
        BankEnum.GOMEFUND,BankEnum.ZHONGANDAI,BankEnum.XIAOHUIFU,BankEnum.LXJFUND,BankEnum.SMYFUNDV2})
@Service
public class CommonDefaultCardService implements DefaultCardService {

    @Autowired
    private ObtainCardService obtainDataService;

    @Autowired
    private ValidationLogService validationLogService;


    @Override
    public DefaultCardInfo getDefaultCardInfo(GetDefaultCard defaultCard) {
        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(defaultCard.getUid());
        if (CollectionUtils.isNotEmpty(validationLogs)) {
            if (validationLogs.size() == 1) {
                CardVo cardInfo = obtainDataService.getCardInfo(validationLogs.get(0).getCardNo());
                return buildDefaultCardInfo(cardInfo, defaultCard.getUid());
            } else {
                return validationLogs.stream().filter(validationLog -> "DEFAULT".equals(validationLog.getStatusOriginal())).findFirst().map(vLog -> {
                    CardVo cardInfo = obtainDataService.getCardInfo(vLog.getCardNo());
                    return buildDefaultCardInfo(cardInfo, defaultCard.getUid());
                }).orElseGet(() -> null);
            }
        }
        return null;
    }

    public DefaultCardInfo buildDefaultCardInfo(CardVo cardVo, String uid) {
        List<CardInfo> cardInfos = Lists.newArrayList();
        if (cardVo != null) {
            CardInfo lendCardInfo = CardInfo.builder()
                    .cardNo(cardVo.getCardNo())
                    .cardBank(cardVo.getBankName())
                    .cardType(cardVo.getCardType())
                    .useType(UseType.LEND)
                    .build();
            CardInfo repayCardInfo = CardInfo.builder()
                    .cardNo(cardVo.getCardNo())
                    .cardBank(cardVo.getBankName())
                    .cardType(cardVo.getCardType())
                    .useType(UseType.REPAY)
                    .build();
            cardInfos.add(lendCardInfo);
            cardInfos.add(repayCardInfo);
            return DefaultCardInfo.builder()
                    .uid(uid)
                    .cardInfoList(cardInfos)
                    .build();
        }
        return null;
    }
}
