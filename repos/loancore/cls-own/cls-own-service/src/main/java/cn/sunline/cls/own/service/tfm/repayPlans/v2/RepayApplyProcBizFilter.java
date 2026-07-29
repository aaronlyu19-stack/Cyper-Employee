package cn.sunline.cls.own.service.tfm.repayPlans.v2;

import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.context.RepayInfo;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfm.proto.v2.LockTermDetails;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款锁分期业务处理
 *
 * @author tanghaitao
 */
@Transactional
public class RepayApplyProcBizFilter extends AbstractProcessFilter<ClsRepayContext<RepayApplyReq, RepayApplyResp>> {

    @Autowired
    private RClsOrder rClsOrder;
    @Autowired
    private TermManager termManager;
    @Autowired
    private SystemStatusService globalManagementService;

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayApplyReq, RepayApplyResp> context) {

        RepayApplyReq req = context.getReqInfo();
        RepayApplyResp resp = context.getRespInfo();
        List<RepayInfo> repayInfos = context.getRepayInfos();
        List<ClsStmt> repayStmts = context.getRepayStmts();

        Date processDate = globalManagementService.getSystemStatus().getBizDateTime();

        // 保存锁单记录
        for (RepayInfo repayInfo : repayInfos) {

            ClsStmt clsStmt = repayInfo.getRepayClsStmt();
            List<RepayClsLoanInfo> repayClsLoanInfos = repayInfo.getRepayClsLoanInfos();

            for (RepayClsLoanInfo repayClsLoanInfo : repayClsLoanInfos) {
                ClsLoan repayLoan = repayClsLoanInfo.getRepayClsLoan();
                List<ClsTerm> repayTerms = repayClsLoanInfo.getRepayClsTerms();

                String stmtNo = Optional.ofNullable(clsStmt).map(ClsStmt::getStmtNo).orElse(null);
                ClsOrder order = buildClsOrder(req, processDate, repayLoan, repayTerms, stmtNo);
                order.setBillNo(repayLoan.getBillNo());
                rClsOrder.save(order);
            }
        }

        //保存父订单
        List<RepayClsLoanInfo> repayClsLoanInfos = repayInfos.stream().map(RepayInfo::getRepayClsLoanInfos).flatMap(Collection::parallelStream).collect(Collectors.toList());
        List<ClsTerm> repayTerms = repayClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsTerms)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        ClsOrder parentOrder = buildClsOrder(req, processDate, null, repayTerms, null);
        rClsOrder.save(parentOrder);

        // 更新分期pay_flag
        termManager.changeTermPayFlag(CollectionUtils.isNotEmpty(repayStmts) ? ProductGroupType.Z : ProductGroupType.D, Indicator.Y, repayTerms);

        resp.setLockStmts(req.getLockStmts());
        resp.setLockLoanList(convertRepayDetail(repayClsLoanInfos));
        resp.setSuccessInd(SuccessType.Y.name());
        resp.setOrigExtBizOrderId(req.getOrigExtBizOrderId());
        context.setRespInfo(resp);
        return ExecuteStatus.STOP;
    }

    private ClsOrder buildClsOrder(RepayApplyReq req, Date processDate, ClsLoan repayLoan, List<ClsTerm> repayTerms, String stmtNo) {
        ClsOrder order = new ClsOrder();
        order.setOrg(KC.threadLocal.getCurrentOrg());
        order.setOrderId(SimpleUUIDUtils.generator());
        order.setCustId(req.getUid());
        order.setProductCd(Optional.ofNullable(repayLoan).map(ClsLoan::getProductCd).orElse(""));
        order.setOrderType(OrderType.valueOf(req.getDeductType().toString()));
        order.setWorkOrderType(req.getWorkOrder());
        order.setOrderAmt(BigDecimal.valueOf(req.getLockAmount()));
        order.setDealAmt(BigDecimal.ZERO);
        order.setOrderStatus(OrderStatus.J);
        order.setClearStatus(ClearStatus.U);
        order.setPostingFlag(PostingFlag.FFF);
        order.setSetupDate(processDate);
        order.setSendTime(processDate);
        order.setRespTime(processDate);
        order.setPostDate(null);
        order.setIsOnline(Indicator.Y);
        order.setOrigOrderId(req.getOrigExtBizOrderId());
        order.setUid(req.getUid());
        order.setExtOrderType(req.getWorkOrder());
        order.setStmtNo(stmtNo);
        order.setLockTermDetails(convertLockTermDetails(repayTerms));
        if (StringUtils.isNotBlank(stmtNo)) {
            order.setLoanAcctNo(Optional.ofNullable(repayLoan).map(ClsLoan::getLoanAcctNo).orElse(null));
        }
        return order;
    }

    private String convertLockTermDetails(List<ClsTerm> repayTerms) {
        LockTermDetails lockTermDetails = new LockTermDetails();
        lockTermDetails.setLoanTermDetails(new Gson().toJson(repayTerms.stream().map(ClsTerm::getTermId).collect(Collectors.toList())));
        return new Gson().toJson(lockTermDetails);
    }

    private List<RepayDetail> convertRepayDetail(List<RepayClsLoanInfo> repayInfos) {
        List<RepayDetail> repayDetails = Lists.newArrayList();
        List<ClsLoan> clsLoanList = repayInfos.stream().map(RepayClsLoanInfo::getRepayClsLoan).distinct().collect(Collectors.toList());
        List<ClsTerm> clsTermList = repayInfos.stream().map(RepayClsLoanInfo::getRepayClsTerms).flatMap(Collection::stream).collect(Collectors.toList());
        Map<String, List<ClsTerm>> lockLoanInfoGroup = clsTermList.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        for (ClsLoan lockLoan : clsLoanList) {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setBillNo(lockLoan.getBillNo());
            List<ClsTerm> clsTerms = lockLoanInfoGroup.get(lockLoan.getBillNo());
            repayDetail.setLockTermDetails(clsTerms.stream().map(ClsTerm::getTermId).collect(Collectors.toList()));
            repayDetails.add(repayDetail);
        }
        return repayDetails;
    }

}
