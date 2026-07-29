package cn.caijiajia.hbloandeal.controller.enjoypay;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.repay.RepayAuditDetailBo;
import cn.caijiajia.hbloandeal.common.req.enjoypay.RepayCheckReq;
import cn.caijiajia.hbloandeal.common.req.enjoypay.RepaySubmitReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.EnjoyPayPreSubmitResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.PreRepaySubmitResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.RepayCheckResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.RepaySubmitResp;
import cn.caijiajia.hbloandeal.service.CcpBaseService;
import cn.caijiajia.hbloandeal.service.enjoypay.bill.EnjoyPayBillRepayService;
import cn.caijiajia.hbloandeal.service.repay.RepayAuditService;
import cn.caijiajia.user.audit.log.annotation.SendAuditLog;
import cn.caijiajia.user.audit.log.constants.EventType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 还享花，我的账单
 * @author wangtingting
 * */
@RestController
@RequestMapping("/enjoyPayBillRepay")
public class EnjoyPayBillRepayController {

    @Autowired
    private EnjoyPayBillRepayService enjoyPayBillRepayService;

    @Autowired
    private CcpBaseService ccpBaseService;

    @Autowired
    private RepayAuditService repayAuditService;

    /**
     * 还款提交查询
     * */
    @Deprecated
    @RequestMapping(value = "/enjoyPayPreRepay", method = RequestMethod.GET)
    public PreRepaySubmitResp enjoyPayPreRepay() {
        ccpBaseService.verifySession();
        return enjoyPayBillRepayService.enjoyPayPreRepay();
    }

    /**
     * 还款提交
     * */
    @Deprecated
    @SendAuditLog(eventType = EventType.REPAY)
    @RequestMapping(value = "/enjoyPaySubmit", method = RequestMethod.POST)
    public RepaySubmitResp enjoyPaySubmit(@Valid @RequestBody RepaySubmitReq repaySubmitReq) {
        ccpBaseService.verifySession();
        enjoyPayBillRepayService.repaymentIntercept(ParameterThreadLocal.getUid());
        return enjoyPayBillRepayService.enjoyPaySubmit(repaySubmitReq);
    }

    /**
     * 还款提交检查
     * 调用量: 700+ 80+
     * 调用方： hb,hb_pay
     * */
    @Deprecated
    @RequestMapping(value = "/checkEnjoyPaySubmit", method = RequestMethod.POST)
    public RepayCheckResp checkEnjoyPaySubmit(@Valid @RequestBody RepayCheckReq repayCheckReq) {
        ccpBaseService.verifySession();
        enjoyPayBillRepayService.repaymentIntercept(ParameterThreadLocal.getUid());
        enjoyPayBillRepayService.missingFieldIntercept();
        return enjoyPayBillRepayService.checkEnjoyPaySubmit(repayCheckReq);
    }


    /**
     * 还款提交前客服是否需要预审核/自动提交审核
     * */
    @RequestMapping(value = "/preSubmitEnjoyPay", method = RequestMethod.GET)
    public EnjoyPayPreSubmitResp preSubmitEnjoyPay() {
        ccpBaseService.verifySession();
        EnjoyPayPreSubmitResp preSubmitResp = new EnjoyPayPreSubmitResp();
        String uid = ParameterThreadLocal.getUid();
        List<String> billCycleList = enjoyPayBillRepayService.getBillCycleList(uid);
        //还享花提前结清客服预审核
        RepayAuditDetailBo repayAuditDetail = repayAuditService.getEnjoyPayRepayAuditDetail(uid, billCycleList);

        if (repayAuditDetail != null && repayAuditDetail.getPopInfo() != null) {
            preSubmitResp.setShowDialog(true);
            preSubmitResp.setPopInfo(repayAuditDetail.getPopInfo());
            preSubmitResp.setEarlySettleOrderNoList(repayAuditDetail.getManualAuditElementNos());
        }
        return preSubmitResp;
    }
}

