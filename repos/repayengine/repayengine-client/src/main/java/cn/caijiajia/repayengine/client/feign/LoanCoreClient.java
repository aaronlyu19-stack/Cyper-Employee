package cn.caijiajia.repayengine.client.feign;

import cn.sunline.feignclient.model.arch.LoanArchRollbackReqFeign;
import cn.sunline.feignclient.model.arch.LoanArchRollbackRespFeign;
import cn.sunline.feignclient.model.tfc.repay.PackageRepayIncomeReqFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2ReqFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2RespFeign;
import cn.sunline.feignclient.model.tfm.repay.RepayApplyReqFeign;
import cn.sunline.feignclient.model.tfm.repay.RepayApplyRespFeign;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.feignclient.*;
import cn.sunline.feignclient.model.tfb.TFBRefundNoticeReqFeign;
import cn.sunline.feignclient.model.tfb.TFBRefundNoticeRespFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeRespFeign;
import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansRespFeign;
import cn.sunline.feignclient.model.tfm.TFMRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMRepayPlansRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/6/12 18:53
 **/
@Slf4j
@Service
public class LoanCoreClient {

    @Autowired
    private RepayClient repayClient;
    @Autowired
    private TfmRepayPlansClient tfmRepayPlansClient;
    @Autowired
    private RefundClient refundClient;
    @Autowired
    private StmtQueryClient stmtQueryClient;
    @Autowired
    private OrderClient orderClient;
    @Autowired
    private ContractClient contractClient;
    @Autowired
    private TfmCancleRepayPlansClient tfmCancleRepayPlansClient;
    @Autowired
    private TnqBillClient tnqBillClient;
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;
    @Autowired
    private TnqSnapshotClient tnqSnapshotClient;
    @Autowired
    private LoanArchClient loanArchClient;

    /**
     * 订单信息查询
     *
     * @param tnqOrderReq
     * @return
     */
    public TNQOrderRespFeign getOrders(TNQOrderReqFeign tnqOrderReq) {
        return orderClient.tnqOrder(tnqOrderReq);
    }

    /**
     * 账单信息查询
     *
     * @param tntStmtQueryReq
     * @return
     */
    public TNTStmtQueryRespFeign getBills(TNTStmtQueryReqFeign tntStmtQueryReq) {
        return stmtQueryClient.tntStmtQueryGroup(tntStmtQueryReq);
    }

    /**
     * 合同、订单、分期、成分查询，代替loanClient.getOrderDetailByConditions()接口
     *
     * @param tnqContractReq
     * @return
     */
    public TNQContractRespFeign getOrderDetail(TNQContractReqFeign tnqContractReq) {
        return contractClient.tnqContract(tnqContractReq);
    }

    /**
     * 还款锁定分期接口
     *
     * @param tfmRepayPlansReqReq
     * @return
     */

    public TFMRepayPlansRespFeign tryRepayPlans(TFMRepayPlansReqFeign tfmRepayPlansReqReq) {
        return tfmRepayPlansClient.tfmRepayPlans(tfmRepayPlansReqReq);
    }

    /**
     * 还款锁定分期新接口，支持多账期
     *
     * @param repayApplyReqFeign
     * @return
     */
    public RepayApplyRespFeign tryRepayPlans(RepayApplyReqFeign repayApplyReqFeign) {
        return tfmRepayPlansClient.repayApply(repayApplyReqFeign);
    }

    /**
     * 还款入账分期接口
     *
     * @param repayIncomeReq
     * @return
     */
    public RepayIncomeRespFeign confirmRepayPlans(RepayIncomeReqFeign repayIncomeReq) {
        return repayClient.tfcRepay(repayIncomeReq);
    }

    /**
     * 还款入账新接口，合并入账试算和入账
     */
    public RepayIncomeV2RespFeign repayIncome(RepayIncomeV2ReqFeign repayIncomeV2ReqFeign) {
        return repayClient.repayIncome(repayIncomeV2ReqFeign);
    }

    /**
     * 还款入账新接口，合并入账试算和入账
     * 支持多资方多账期同时入账
     */
    public RepayIncomeV2RespFeign packageRepayIncome(PackageRepayIncomeReqFeign packageRepayIncomeReqFeign) {
        return repayClient.packageRepayIncome(packageRepayIncomeReqFeign);
    }

    /**
     * 还款解锁分期接口
     *
     * @param tfmCancelRepayPlansReq
     * @return
     */
    public TFMCancelRepayPlansRespFeign cancelRepayPlans(TFMCancelRepayPlansReqFeign tfmCancelRepayPlansReq) {
        return tfmCancleRepayPlansClient.tfmCancelRepayPlans(tfmCancelRepayPlansReq);
    }

    /**
     * 还款返现结果通知
     *
     * @param tfbRefundNoticeReq
     * @return
     */
    public TFBRefundNoticeRespFeign orderRefundIncome(TFBRefundNoticeReqFeign tfbRefundNoticeReq) {
        return refundClient.tfbRefundNotice(tfbRefundNoticeReq);
    }

    /**
     * 获取新合同详情
     *
     * @param req
     * @return
     */
    public TNQBillRespFeign tnqBill(TNQBillReqFeign req) {
        return tnqBillClient.tnqBill(req);
    }

    /**
     * 获取订单、分期等详情
     *
     * @param req
     * @return
     */
    public TnqBillRespFeignV2 tnqBillV2(TNQBillReqFeign req) {
        return tnqBillClientV2.tnqBillV2(req);
    }

    /**
     * 获取借款时订单信息快照
     *
     * @param req
     * @return
     */
    public TnqLoanSnapshotRespFeign queryLoanSnapshot(TnqLoanSnapshotReqFeign req){
        return tnqSnapshotClient.tnqLoanSnapshot(req);
    }

    /**
     * 归档数据回滚，将已归档至HBase的订单数据回滚至MySQL
     *
     * @param uid 用户uid
     * @param orderNos 订单号列表
     * @return 归档回滚响应
     */
    public LoanArchRollbackRespFeign loanArchRollback(String uid, List<String> orderNos) {
        LoanArchRollbackReqFeign req = new LoanArchRollbackReqFeign();
        req.setUid(uid);
        req.setBillNos(orderNos);
        return loanArchClient.rollback(req);
    }
}
