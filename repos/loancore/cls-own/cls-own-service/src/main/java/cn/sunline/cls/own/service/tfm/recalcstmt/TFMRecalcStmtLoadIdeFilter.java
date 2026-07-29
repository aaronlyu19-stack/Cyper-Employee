package cn.sunline.cls.own.service.tfm.recalcstmt;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRecalcStmtReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRecalcStmtResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.rpc.common.txn.process.IProcessFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

/**
 * @Author: Qin Ling
 * @Description: 账单分期(重分期)交易幂等校验
 * @Date:Create：in 2020/4/20 14:39
 */
public class TFMRecalcStmtLoadIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFMRecalcStmtReq, TFMRecalcStmtResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OrderInquirer orderInquirer;
    @Override
    public IProcessFilter.ExecuteStatus process(ClsTxnContext<TFMRecalcStmtReq, TFMRecalcStmtResp> context) {
        TFMRecalcStmtReq req = context.getReqInfo();
        TFMRecalcStmtResp resp = context.getRespInfo();
        ClsOrder order = orderInquirer.findOrder(null,req.getExTxnSeq());

        resp.setContrNo(req.getContrNo());
        resp.setStmtNo(req.getStmtNo());
        resp.setProductCd(req.getProductCd());
        resp.setRepayMethod(req.getRepayMethod());
        resp.setProductSubCd(req.getProductSubCd());
        resp.setTag(req.getTag());

        if(order != null){
            logger.warn("还款幂等，外部交易流水[{}]的还款已受理，订单编号为[{}]", req.getExTxnSeq(), order.getOrderId());
            resp.setBillNo(order.getBillNo());
            //幂等，先返回0；后面改
            resp.setRecalcAmt(BigDecimal.ZERO);
            return IProcessFilter.ExecuteStatus.STOP;
        }

        return IProcessFilter.ExecuteStatus.CONTINUE;
    }
}
