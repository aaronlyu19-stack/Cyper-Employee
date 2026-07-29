package cn.sunline.cls.own.service.tfm.negotiate.apply;

import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 协商还款锁单
 *
 * @author wuxiaoxing
 * @date 2023/11/24 10:13
 */
public class NegotiateRepayApplyProcessFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentApplyReq, NegotiateRepaymentResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private SystemStatusService globalManagementService;

    @Autowired
    private NegotiateManager negotiateManager;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentApplyReq, NegotiateRepaymentResp> context) {
        NegotiateRepaymentApplyReq applyReq = (NegotiateRepaymentApplyReq) context.getReqInfo();
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();

        Date processDate = globalManagementService.getSystemStatus().getBizDateTime();

        // 锁单记录
        ClsOrder order = buildClsOrder(applyReq,processDate,context.getClsLoan());

        // 协商还款业务数据
        ClsNegotiateFlow clsNegotiateFlow = buildClsNegotiateFlow(applyReq,context.getClsLoan());

        // 协商还款申请
        negotiateManager.negotiateRepayApply(order,clsNegotiateFlow);

        resp.setCode(RespCode.S_000.name());
        resp.setMsg(RespCode.S_000.getDesc());
        context.setRespInfo(resp);

        return ExecuteStatus.STOP;
    }

    private ClsNegotiateFlow buildClsNegotiateFlow(NegotiateRepaymentApplyReq req, ClsLoan clsLoan) {
        ClsNegotiateFlow clsNegotiateFlow = new ClsNegotiateFlow();
        clsNegotiateFlow.setBizSerial(req.getBizSerial());
        clsNegotiateFlow.setUid(clsLoan.getUid());
        clsNegotiateFlow.setBillNo(clsLoan.getBillNo());
        clsNegotiateFlow.setNegotiateAmount(req.getNegotiateAmount());
        clsNegotiateFlow.setNegotiateStage(req.getNegotiateStage());
        clsNegotiateFlow.setNegotiateStatus(NegotiateStatus.I);
        clsNegotiateFlow.setNegotiateDate(req.getFirstRepaymentDate());
        clsNegotiateFlow.setSchdTotalAmt(MathUtil.intValue(clsLoan.getSchdTotalAmt()));
        clsNegotiateFlow.setPaidAmt(MathUtil.intValue(clsLoan.getPaidAmt()));
        clsNegotiateFlow.setUnpaidAmt(MathUtil.intValue(clsLoan.getUnpaidAmt()));
        return  clsNegotiateFlow;
    }


    private ClsOrder buildClsOrder(NegotiateRepaymentApplyReq req, Date processDate, ClsLoan clsLoan) {
        ClsOrder order = new ClsOrder();
        order.setOrg(KC.threadLocal.getCurrentOrg());
        order.setOrderId(SimpleUUIDUtils.generator());
        order.setCustId(clsLoan.getUid());
        order.setProductCd(clsLoan.getProductCd());
        order.setOrderType(OrderType.EXTEND);
        order.setOrderAmt(BigDecimal.valueOf(req.getNegotiateAmount()));
        order.setDealAmt(BigDecimal.ZERO);
        order.setOrderStatus(OrderStatus.J);
        order.setClearStatus(ClearStatus.U);
        order.setPostingFlag(PostingFlag.FFF);
        order.setSetupDate(processDate);
        order.setSendTime(processDate);
        order.setRespTime(processDate);
        order.setPostDate(null);
        order.setIsOnline(Indicator.Y);
        order.setOrigOrderId(req.getBizSerial());
        order.setUid(clsLoan.getUid());
        order.setBillNo(clsLoan.getBillNo());
        return order;
    }




}
