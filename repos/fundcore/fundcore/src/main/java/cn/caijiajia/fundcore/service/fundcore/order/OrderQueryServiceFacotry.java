package cn.caijiajia.fundcore.service.fundcore.order;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.fundcore.service.fundcore.order.impl.OrderQueryService;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderQueryServiceFacotry {
    @Autowired
    private List<IOrderQueryService> orderQueryServiceList;

    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private Configs configs;

    public IOrderQueryService getOrderQueryService(String bank) {
        if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.GET_STAGE_ORDER_READ_FROM_LOCAL, bank, configs.getFunGrayConfig())) {
            return orderQueryService;
        }

        return ServiceSupportUtils.getAnalysisService(orderQueryServiceList, BankEnum.valueOf(bank), orderQueryService);
    }
}
