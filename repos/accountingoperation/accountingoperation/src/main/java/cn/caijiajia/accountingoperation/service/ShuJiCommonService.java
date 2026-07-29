package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author xiayu
 */
@Service
public class ShuJiCommonService {

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    /**
     * 获取合作方
     * @param orderNo 订单号
     * @return 主体方
     */
    public String getCollaborativeEntity(String orderNo) {
        LoanInfoNewItemFeignV2 byBillNo = tnqBillClientProxy.findByBillNo(orderNo, RangeType.T);
        return byBillNo.getCollaborativeEntity();
    }
}
