package cn.sunline.cls.own.service.tfm.repayPlans.v2;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.v2.LockTermDetails;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.common.StringUtils;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 还款锁分期数据校验
 *
 * @author tanghaitao
 */
public class RepayApplyIdeFilter extends AbstractProcessFilter<ClsRepayContext<RepayApplyReq, RepayApplyResp>> {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LoadService loadService;


    @Override
    public ExecuteStatus process(ClsRepayContext<RepayApplyReq, RepayApplyResp> context) {
        RepayApplyReq req = context.getReqInfo();
        String origExtBizOrderId = req.getOrigExtBizOrderId();
        try {
            // 参数校验
            this.paramCheck(req);
            // 幂等校验ß
            RepayApplyResp repayApplyResp = this.idempotentCheck(origExtBizOrderId);
            if (repayApplyResp != null) {
                log.info("流水号:{},还款锁单幂等,锁单流水号已存在库中,不做重复入账", origExtBizOrderId);
                repayApplyResp.setRespCode(RespCode.S_000.name());
                repayApplyResp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
                repayApplyResp.setSuccessInd(SuccessType.Y.name());
                repayApplyResp.setOrigExtBizOrderId(origExtBizOrderId);
                context.setRespInfo(repayApplyResp);
                return ExecuteStatus.STOP;
            }
            return ExecuteStatus.CONTINUE;
        } catch (ProcessException e) {
            log.warn("RepayApplyIdeFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            context.getRespInfo().setOrigExtBizOrderId(origExtBizOrderId);
            return ExecuteStatus.STOP;
        }
    }

    /**
     * 参数校验
     *
     * @param req
     */
    private void paramCheck(RepayApplyReq req) {
        if (CollectionUtils.isEmpty(req.getLockStmts()) && CollectionUtils.isEmpty(req.getLockLoanList())) {
            RespCode.E_001.exception(String.format("流水号:%s,锁账期和订单不能都为空", req.getOrigExtBizOrderId()));
        }
        if (CollectionUtils.isNotEmpty(req.getLockStmts())) {
            req.setLockStmts(req.getLockStmts().stream().distinct().collect(Collectors.toList()));
        }
    }

    /**
     * 幂等校验
     *
     * @param origExtBizOrderId
     */
    private RepayApplyResp idempotentCheck(String origExtBizOrderId) {
        List<ClsOrder> clsOrderList = loadService.loadOrderByOrigOrderIdList(origExtBizOrderId);
        if (CollectionUtils.isNotEmpty(clsOrderList)) {
            clsOrderList = clsOrderList.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getBillNo())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(clsOrderList)) {
                List<String> lockStmts = clsOrderList.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getStmtNo())).map(ClsOrder::getStmtNo).collect(Collectors.toList());
                List<String> lockBillNos = clsOrderList.stream().map(ClsOrder::getBillNo).collect(Collectors.toList());
                List<String> lockTermIds = clsOrderList.stream().map(ClsOrder::getLockTermDetails).map(this::parseLockTermDetails).flatMap(Collection::parallelStream).collect(Collectors.toList());
                RepayApplyResp resp = new RepayApplyResp();
                resp.setLockStmts(lockStmts);
                List<ClsTerm> lockTerms = loanInquirer.findTermByBillNoAndTermId(lockBillNos, lockTermIds);
                if (CollectionUtils.isNotEmpty(lockTerms)) {
                    Map<String, List<ClsTerm>> lockLoanGroup = lockTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
                    if (lockLoanGroup != null) {
                        List<RepayDetail> repayDetails = Lists.newArrayList();
                        Set<Map.Entry<String, List<ClsTerm>>> entries = lockLoanGroup.entrySet();
                        for (Map.Entry<String, List<ClsTerm>> entry : entries) {
                            RepayDetail repayDetail = new RepayDetail();
                            repayDetail.setBillNo(entry.getKey());
                            repayDetail.setLockTermDetails(entry.getValue().stream().map(ClsTerm::getTermId).collect(Collectors.toList()));
                            repayDetails.add(repayDetail);
                        }
                        resp.setLockLoanList(repayDetails);
                    }
                }
                return resp;
            }
        }
        return null;
    }


    private List<String> parseLockTermDetails(String lockTermDetails) {
        List<String> lockTerms = Lists.newArrayList();
        if (StringUtils.isNotBlank(lockTermDetails)) {
            LockTermDetails details = new Gson().fromJson(lockTermDetails, LockTermDetails.class);
            String loanTermDetails = details.getLoanTermDetails();
            if (StringUtils.isNotBlank(loanTermDetails)) {
                List<String> lockDetails = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>(){}.getType());
                lockTerms.addAll(lockDetails);
            }
        }
        return lockTerms;
    }

}