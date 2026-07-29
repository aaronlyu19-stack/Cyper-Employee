package cn.caijiajia.fundcore.service.fundcore.reexChange.impl;

import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeReq;
import cn.caijiajia.fundcore.service.fundcore.reexChange.IOrderReexChangeService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2019-09-23.
 */
@Slf4j
@Service
public class OrderReexChangeService {

    @Autowired
    private DefaultOrderReexChangeService defaultService;
    @Autowired
    private List<IOrderReexChangeService> orderReexChangeServices;

    /**
     * 根据资方bank选择对应的实现类，没有就默认置失败
     * @param orderReexChangeReq
     * @return
     */
    public OrderReexChangeBo orderReexChangeApply(OrderReexChangeReq orderReexChangeReq) {
        IOrderReexChangeService analysisService = findSupportService(orderReexChangeReq);
        return analysisService.orderReexChangeApply(orderReexChangeReq);
    }

    /**
     * 查询退汇的结果
     * @param orderReexChangeReq
     * @return
     */
    public List<OrderReexChangeBo> orderReexChangeQuery(OrderReexChangeReq orderReexChangeReq) {
        IOrderReexChangeService analysisService = findSupportService(orderReexChangeReq);
        return analysisService.orderReexChangeQuery(orderReexChangeReq);
    }

    private IOrderReexChangeService findSupportService(OrderReexChangeReq orderReexChangeReq) {
        String bank = orderReexChangeReq.getBank();
        BankEnum bankEnum = BankEnum.valueOf(bank);
        return ServiceSupportUtils.getAnalysisService(orderReexChangeServices, bankEnum, defaultService);
    }


}
