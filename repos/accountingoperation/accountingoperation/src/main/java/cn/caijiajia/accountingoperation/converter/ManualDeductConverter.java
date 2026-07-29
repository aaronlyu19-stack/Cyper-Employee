package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DeductDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskRequestBo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.BillTrailDetail;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.OrderTrailDetail;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.PlanInfo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiayu
 */
@Service
public class ManualDeductConverter {

    /**
     * 构建Ares试算请求
     * @param manualDeductTaskContext 上下文
     * @return req
     */
    public ManualDeductionAresTrailReq convertReq(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = manualDeductTaskContext.getManualDeductTaskRequestBo();
        ManualDeductionAresTrailReq manualDeductionAresTrailReq = new ManualDeductionAresTrailReq();
        manualDeductionAresTrailReq.setUid(manualDeductTaskContext.getUid());
        manualDeductionAresTrailReq.setOperator(manualDeductTaskRequestBo.getOperator());
        manualDeductionAresTrailReq.setDeductTagEnum(manualDeductTaskRequestBo.getDeductType());
        return manualDeductionAresTrailReq;
    }

    /**
     * 构建订单信息
     * @param orderTrailDetail order Trail Detail
     * @return order info
     */
    public DeductDetailBo.OrderInfo convertOrderInfo(OrderTrailDetail orderTrailDetail) {
        DeductDetailBo.OrderInfo orderInfo = new DeductDetailBo.OrderInfo();
        List<String> terms = orderTrailDetail.getPlanInfos().stream().map(PlanInfo::getStagePlanNo).collect(Collectors.toList());
        orderInfo.setOrderNo(orderTrailDetail.getOrderNo());
        orderInfo.setTerms(terms);
        return orderInfo;
    }

    /**
     * 构建对账单信息
     * @param billTrailDetail bill Trail Detail
     * @return stmt
     */
    public DeductDetailBo.StmtInfo convertStmtInfo(BillTrailDetail billTrailDetail) {
        DeductDetailBo.StmtInfo stmtInfo = new DeductDetailBo.StmtInfo();
        stmtInfo.setStmtNo(billTrailDetail.getStmtNo());
        return stmtInfo;
    }
}
