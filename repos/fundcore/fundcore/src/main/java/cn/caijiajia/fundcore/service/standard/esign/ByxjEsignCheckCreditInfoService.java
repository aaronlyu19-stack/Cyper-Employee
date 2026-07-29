package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Created by huangshimin on 2022-06-16.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.BYXJ)
public class ByxjEsignCheckCreditInfoService implements IEsignDownLoadService {

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate,String type) {

    }

    @Override
    public boolean checkCreditInfo(CreditInfo creditInfo, StageOrder stageOrder) {
        return StringUtils.isBlank(stageOrder.getTransSerial());
    }
}
