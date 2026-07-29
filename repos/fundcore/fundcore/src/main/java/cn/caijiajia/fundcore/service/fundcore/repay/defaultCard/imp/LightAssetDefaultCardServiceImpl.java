package cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.imp;

import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;
import cn.caijiajia.bankgateway.common.constant.CardInfo;
import cn.caijiajia.bankgateway.common.constant.UseType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.CardBindStatus;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.DefaultCardService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@SupportBank(value = BankEnum.MIBANK,supportBanks = BankEnum.BILIBAO)
public class LightAssetDefaultCardServiceImpl implements DefaultCardService {
    @Autowired
    private DefaultCardServiceImpl defaultCardService;

    @Autowired
    private ValidationLogService validationLogService;


    @Override
    public DefaultCardInfo getDefaultCardInfo(GetDefaultCard getDefaultCard) {
        ValidationLog validationLog = validationLogService.getValidationLog(getDefaultCard.getUid(), CardBindStatus.SUCCESS);
        if (validationLog != null) {
            List<CardInfo> objects = new ArrayList<>();
            objects.add(defaultCardService.getCardInfo(validationLog.getCardNo(), UseType.LEND));
            objects.add(defaultCardService.getCardInfo(validationLog.getCardNo(), UseType.REPAY));

            return DefaultCardInfo.builder().uid(getDefaultCard.getUid()).cardInfoList(objects).build();
        }

        return defaultCardService.getDefaultCardInfo(getDefaultCard);
    }


}
