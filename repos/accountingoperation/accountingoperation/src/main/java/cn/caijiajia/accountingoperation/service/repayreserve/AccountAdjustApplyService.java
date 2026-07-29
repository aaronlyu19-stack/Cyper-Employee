package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReverseApproveRuleInputBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseApproveRuleBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseApproveRuleItemBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.vo.Org;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AccountAdjustApplyService {
    @Autowired
    private AccountAdjustReserveService accountAdjustReserveService;
    @Autowired
    private AccountAdjustService accountAdjustService;
    @Autowired
    private AdjustRuleService adjustRuleService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;
    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    private static final String ADJUST_REMARK = "线下预约还款-需要调账";

    public String applyAdjust(OfflineRepayReserveContext reserveProcess) {
        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail = reserveProcess.getRepayDetail();
        List<OfflineRepayReserveDetailItem> detailItems = repayDetail.getOfflineRepayReserveDetailItems();
        List<String> stagePlanNoCollect = detailItems.stream().map(OfflineRepayReserveDetailItem::getStagePlanNo).distinct().collect(Collectors.toList());
        // 依赖预约单号
        String superiorReserveNo = repayDetail.getOfflineRepayReserveInfoItem().getSuperiorReserveNo();
        // 逾期天数
        Integer overdueDays = null;
        // 如果是调账拆单，需要保持和逾期调账工单的最大逾期天数一致
        if (StringUtils.isNotBlank(superiorReserveNo)) {
            OfflineRepayReserveProcess offlineRepayReserveProcess = offlineReserveQueryService.selectByReserveNo(superiorReserveNo).get(0);
            if(StringUtils.isNotEmpty(offlineRepayReserveProcess.getAccountAdjustWorkNo())) {
                AccountAdjustWorkOrder accountAdjustWorkOrder = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(offlineRepayReserveProcess.getAccountAdjustWorkNo());
                overdueDays = accountAdjustWorkOrder.getOverdueDays();
            } else {
                log.warn("依赖预约单号superiorReserveNo:{},没有发生调账", superiorReserveNo);
            }
        }
        log.info("overdueDays = {}", overdueDays);

        //有调账的发单人
        OfflineRepayReserveInfoItem infoItem = repayDetail.getOfflineRepayReserveInfoItem();
        ParameterThreadLocal.setUid(infoItem.getCreatorId());
        ParameterThreadLocal.setName(infoItem.getOperator());

        //查询订单信息
        List<String> orderNos = detailItems.stream().map(OfflineRepayReserveDetailItem::getOrderNo).distinct().collect(Collectors.toList());
        List<LoanInfoNewItemFeign> ordersInfos = accountAdjustService.getLoanCoreOrderInfoOfPayOff(orderNos, RangeType.T.name());
        // 过滤分期号
        ordersInfos.forEach(order->order.getTermList().removeIf(o -> !stagePlanNoCollect.contains(o.getTermId())));

        //check
        AccountAdjustWorkOrderReq workOrderReq = check(reserveProcess, ordersInfos, overdueDays);
        JSONObject jsonObject = JSONObject.parseObject(infoItem.getExtend());
        if (jsonObject != null) {
            workOrderReq.setAnnexPaths((List<String>) jsonObject.get(Constants.ANNEX_PATH));
            workOrderReq.setAdjustDimension(jsonObject.getString("adjustDimension"));
        }
        //adjust
        RepayReverseApproveRuleItemBo itemBo = department(repayDetail, orderNos, workOrderReq.getTotalAdjustAmount());

        return accountAdjustService.startWorkOrderV1(workOrderReq, ordersInfos, itemBo == null ? null : itemBo.getApproveCode(), overdueDays);
    }

    private RepayReverseApproveRuleItemBo department(OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail,
                                                     List<String> orderNos,
                                                     int orderAdjust) {
        //发单人
        String operator = repayDetail.getOfflineRepayReserveInfoItem().getCreatorId();
        Org department = innerssoVoFeignClientProxy.getUserDepartment(operator);
        log.info("AccountAdjustApplyProcess department {} {} {}", repayDetail.getReserveNo(), department.getOrgId(), department.getOrgName());

        RepayReverseApproveRuleInputBo inputBo = new RepayReverseApproveRuleInputBo();
        inputBo.setDepartmentCode(department.getOrgId());
        RepayReverseApproveRuleBo approveRule = adjustRuleService.findApproveRule(inputBo);
        if (approveRule == null) {
            log.info("AccountAdjustApplyProcess department {} {} {} approve rule not found",
                    repayDetail.getReserveNo(), department.getOrgId(), department.getOrgName());
            return null;
        }

        int todayAdjust = accountAdjustTransLogRepository.sumTodayAdjustDown(repayDetail.getOfflineRepayReserveInfoItem().getUid(), orderNos)
                + orderAdjust;
        log.info("AccountAdjustApplyProcess today {} {} {}", repayDetail.getReserveNo(), todayAdjust, orderAdjust);
        RepayReverseApproveRuleItemBo ruleItemBo = approveRule.findApproveRule(todayAdjust);
        log.info("AccountAdjustApplyProcess approve rule {} {}", repayDetail.getReserveNo(), ruleItemBo.getApproveCode());
        return ruleItemBo;
    }

    private AccountAdjustWorkOrderReq check(OfflineRepayReserveContext reserveProcess,
                                            List<LoanInfoNewItemFeign> ordersInfos,
                                            Integer overdueDays) {

        AccountAdjustWorkOrderReq workOrderReq = convert(reserveProcess.getRepayDetail().getOfflineRepayReserveInfoItem());
        accountAdjustReserveService.recheckAdjust(workOrderReq,
                ordersInfos,
                reserveProcess.getRepayReserveProcess(),
                reserveProcess.getRepayDetail(),
                overdueDays);
        return workOrderReq;
    }

    private AccountAdjustWorkOrderReq convert(OfflineRepayReserveInfoItem info) {
        AccountAdjustWorkOrderReq workOrderReq = new AccountAdjustWorkOrderReq();
        //workOrderReq.setStageOrderNo(orderNo);
        workOrderReq.setAdjustDirection(info.getAccountAdjustType());
        workOrderReq.setAdjustType(info.getAdjustGroup());
        workOrderReq.setAdjustReason(info.getAccountAdjustReason());
        workOrderReq.setTotalAdjustAmount(info.getAccountAdjustAmount());
        workOrderReq.setDescription(ADJUST_REMARK);
        return workOrderReq;
    }
}
