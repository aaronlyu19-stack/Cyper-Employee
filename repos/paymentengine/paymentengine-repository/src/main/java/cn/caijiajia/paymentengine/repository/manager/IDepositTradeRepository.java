package cn.caijiajia.paymentengine.repository.manager;


import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;

import java.util.Date;

public interface IDepositTradeRepository {

    String insert(DepositTradeBo depositTradeBo);

    DepositTradeBo selectByApplyNoOrBizSerial(String applyNo, String BizSerial);

    void updateHandleStatus(String applyNo, String handleStatus, String handleDesc, Date handleTime, String extField);
}
