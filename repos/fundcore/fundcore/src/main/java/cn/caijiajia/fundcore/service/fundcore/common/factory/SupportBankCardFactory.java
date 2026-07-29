package cn.caijiajia.fundcore.service.fundcore.common.factory;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.common.FundCoreCardService;
import cn.caijiajia.fundcore.service.fundcore.common.inter.ISupportBankCard;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by zhanghao on 2019/9/19.
 */
@Slf4j
@Component
public class SupportBankCardFactory {

    @Autowired
    private FundCoreCardService fundCoreCardService;

    @Autowired
    private List<ISupportBankCard> supportBankCards;

    public ISupportBankCard findConcreteService(String bank) {
        List<ISupportBankCard> collect = supportBankCards.stream().filter(iSupportBankCard -> iSupportBankCard.supportBank(bank)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            if (collect.size() > 1) {
                log.warn("存在多个相关资方类,{}", JSONObject.toJSONString(collect));
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "存在多个相关资方类，请确认是否有效");
            }
            return collect.get(0);
        }

        return ServiceSupportUtils.getAnalysisService(supportBankCards, BankEnum.valueOf(bank), fundCoreCardService);
    }
}
