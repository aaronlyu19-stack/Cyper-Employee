package cn.caijiajia.repayengine.service.test.creator;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:25
 **/
public class TNQOrderFeignCreator {

    public static TNQOrderRespFeign creator(TNQOrderReqFeign tnqOrderReq) {
        TNQOrderRespFeign tnqOrderRespFeign = new TNQOrderRespFeign();
        List<LoanOrderItemFeign> loanOrderItemFeignList = Lists.newArrayList();
        tnqOrderReq.getBillNoList().forEach(stageOrderNo -> {
            LoanOrderItemFeign loanOrderItemFeign = new LoanOrderItemFeign();
            OrdersInfo ordersInfo = DataStoreUtil.getOrdersInfoByStageOrderNo(stageOrderNo);
            loanOrderItemFeign.setOrigOrderId(stageOrderNo);
            loanOrderItemFeign.setOrderAmt(ordersInfo.getOrderAmount());
            loanOrderItemFeignList.add(loanOrderItemFeign);
        });
        tnqOrderRespFeign.setOrderList(loanOrderItemFeignList);
        tnqOrderRespFeign.setPage(1);
        tnqOrderRespFeign.setTotalPage(1);
        tnqOrderRespFeign.setSize(tnqOrderRespFeign.getOrderList().size());
        tnqOrderRespFeign.setTotalData(tnqOrderRespFeign.getOrderList().size());
        tnqOrderRespFeign.setRespCode("S_000");
        tnqOrderRespFeign.setRespDesc("Mock 成功");
        return tnqOrderRespFeign;
    }
}
