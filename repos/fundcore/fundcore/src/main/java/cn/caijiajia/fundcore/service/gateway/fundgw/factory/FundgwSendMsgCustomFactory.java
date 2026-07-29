package cn.caijiajia.fundcore.service.gateway.fundgw.factory;

import cn.caijiajia.fundcore.service.gateway.fundgw.service.DefaultFundgwSendMsgServiceImpl;
import cn.caijiajia.fundcore.service.gateway.fundgw.service.IFundgwSendMsgService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author machi
 */

@Slf4j
@Component
public class FundgwSendMsgCustomFactory {

    @Autowired
    private List<IFundgwSendMsgService> fundgwSendMsgServiceList;

    @Autowired
    private DefaultFundgwSendMsgServiceImpl defaultFundgwSendMsgService;


    public IFundgwSendMsgService getFundgwSendMsgService(String bank){

        return ServiceSupportUtils.getAnalysisService(fundgwSendMsgServiceList, BankEnum.valueOf(bank), defaultFundgwSendMsgService);
    }
}
