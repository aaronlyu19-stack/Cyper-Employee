package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.feecalculator.common.util.preconditions.CjjClientPreconditions;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.OrderExtInfoByScene;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc:账期制基本订单数据处理准备
 *
 * @author 1+7
 * @date 2024/4/2 11:01 PM
 */
@Component("stmt20000BaseInfo")
@Slf4j
public class StmtRepayProcess20000BaseInfo extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {

    @Autowired
    private OrderInfoService orderService;
    @Autowired
    @Setter
    private LoanCoreProxy loanCoreProxy;
    @Autowired
    private RepayTrialService repayTrialService;

    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> contextV4ProcessContext, StmtRepayBizFlowContextV4 repayBizFlowContext) {
        BillRepaymentTrialReq req = repayBizFlowContext.getRepaymentTrialReqV3();

        TNTStmtQueryRespFeign resp = loanCoreProxy.getStmtQueryRespFeign(req.getUid(), req.getStmtNos());
        CjjClientPreconditions.checkArgument(resp != null && CollectionUtils.isNotEmpty(resp.getStmtList()), ErrorCode.ERR_REPAY_STMT_NOT_EXIST);

        List<OrderInfoBo> origOrderBos = getOrigRepayOrderInfo(req, resp.getStmtList());
        // context信息封装
        repayTrialService.buildContext(repayBizFlowContext, origOrderBos, req.getRepayAmount(),req.getTrialDeducts(),req.getTrialType(),req.getOverPay());
        return createSuccessProcessResult();
    }

    /**
     * 本次还款提交总订单明细数据
     *
     * @param billRepaymentTrialReq
     * @param resp
     * @return
     */
    private List<OrderInfoBo> getOrigRepayOrderInfo(BillRepaymentTrialReq billRepaymentTrialReq, List<StmtListFeign> stmtList) {
        List<OrderInfoBo> orderBos = transferOrderInfoBosByStmt(billRepaymentTrialReq, stmtList);
        return getOrigRepayOrderInfo(orderBos);
    }

    private List<OrderInfoBo> getOrigRepayOrderInfo(List<OrderInfoBo> orderBos) {
        List<String> orderNos = orderBos.stream().map(OrderInfoBo::getOrderNo).collect(Collectors.toList());
        //查询订单信息
        Map<String, LoanInfoNewItemFeignV2> orderInfoMap = loanCoreProxy.queryClsLoanMapByBillNos(orderNos);
        orderBos.forEach(orderInfoBo -> {
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderInfoMap.get(orderInfoBo.getOrderNo());
            // 订单基本信息补充
            orderService.buildOrderInfo(orderInfoBo, loanInfoNewItemFeignV2);
        });
        // 过滤空分期订单
        orderBos = orderBos.stream().filter(orderInfoBo -> CollectionUtils.isNotEmpty(orderInfoBo.getRepayStagePlanList())).collect(Collectors.toList());
        CjjClientPreconditions.notEmpty(orderBos, ErrorCode.ERR_REPAY_NOT_TERM);
        return orderBos;
    }

    private static List<OrderInfoBo> transferOrderInfoBosByStmt(String uid, JSONObject repayTrialConfigsMap, List<TermListFeign> termListFeigns) {
        Map<String, OrderInfoBo> orderBoMap = new HashMap<>();
        termListFeigns.forEach(term -> {
                    OrderInfoBo orderBo;
                    if (orderBoMap.containsKey(term.getBillNo())) {
                        orderBo = orderBoMap.get(term.getBillNo());
                        List<String> stageNos = new ArrayList<>();
                        stageNos.add(term.getTermId());
                        stageNos.addAll(orderBo.getRepayStagePlanNos());
                        orderBo.setRepayStagePlanNos(stageNos);
                    } else {
                        orderBo = new OrderInfoBo();
                        orderBo.setBank(term.getBank());
                        orderBo.setAssetId(term.getAssetId());
                        orderBo.setOrderNo(term.getBillNo());
                        orderBo.setRepayStagePlanNos(Collections.singletonList(term.getTermId()));
                        orderBo.setUid(uid);
                        if (repayTrialConfigsMap != null) {
                            orderBo.setRepayTrialOrderConfigs(repayTrialConfigsMap.getObject(orderBo.getOrderNo(), OrderConfigsBo.class));
                        }
                        orderBo.setBill(true);
                    }
                    orderBoMap.put(term.getBillNo(), orderBo);
                });
        return new ArrayList<>(orderBoMap.values());
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_20000_BASE_INFO.getDesc();
    }

    /**
     * 转换出总还款订单、分期数据
     *
     * @param billRepaymentTrialReq
     * @param stmtList
     * @return 只返回基本字段，无金额信息等
     */
    private static List<OrderInfoBo> transferOrderInfoBosByStmt(BillRepaymentTrialReq billRepaymentTrialReq, List<StmtListFeign> stmtList) {
        // 账期内所有代还分期
        List<TermListFeign> repayTermList = stmtList.stream().map(StmtListFeign::getTermList).flatMap(Collection::stream)
                // 过滤出让、预出让分期
                .filter(e -> !StringUtils.equals(e.getTagType(), Constants.SOLD_TAG) && !StringUtils.equals(e.getTagType(), Constants.PRE_SOLD_TAG))
                // 过滤已还清分期
                .filter(e -> !TermStatus.S.name().equals(e.getTermStatus())).collect(Collectors.toList());
        CjjClientPreconditions.notEmpty(repayTermList, ErrorCode.ERR_REPAY_NOT_TERM);
        List<OrderInfoBo> orderInfoBos = transferOrderInfoBosByStmt(billRepaymentTrialReq.getUid(), billRepaymentTrialReq.getRepayTrialConfigsMap(), repayTermList);
        if (CollectionUtils.isNotEmpty(billRepaymentTrialReq.getOrderList())) {
            // 根据入参指定的订单、分期过滤实际还款分期
            orderInfoBos = dealRepayTermByInput(billRepaymentTrialReq.getOrderList(), orderInfoBos);
            CjjClientPreconditions.notEmpty(orderInfoBos, ErrorCode.ERR_REPAY_STMT_NOT_INPUT_TERM);
        }
        return orderInfoBos;
    }

    /**
     * 根据入参传入订单号，过滤及封装真实实还订单数据
     * @param inputRepayOrderList
     * @param orderBos
     * @return
     */
    private static List<OrderInfoBo> dealRepayTermByInput(List<RepaymentOrderV3> inputRepayOrderList, List<OrderInfoBo> orderBos) {
        //过滤传入的分期
        Map<String, RepaymentOrderV3> inputRepayOrderMap = inputRepayOrderList.stream()
                .collect(Collectors.toMap(RepaymentOrderV3::getOrderNo, Function.identity()));
        orderBos = orderBos.stream()
                .filter(orderInfoBo -> inputRepayOrderMap.containsKey(orderInfoBo.getOrderNo()))
                .peek(orderInfoBo -> {
                    // 订单属性赋值
                    RepaymentOrderV3 inputRepaymentOrder = inputRepayOrderMap.get(orderInfoBo.getOrderNo());
                    Map<RepaySceneEnum, OrderExtInfoByScene> repaySceneExtInfoMap = getExtInfoBySceneMap(inputRepaymentOrder);
                    orderInfoBo.setRepaySceneExtInfoMap(repaySceneExtInfoMap);
                })
                .peek(orderInfoBo -> {
                    // 分期赋值
                    List<String> realRepayPlans = orderInfoBo.getRepayStagePlanNos().stream().filter(stagePlanNo ->
                                    inputRepayOrderMap.get(orderInfoBo.getOrderNo()).getRepayStagePlanList().stream()
                                            .anyMatch(e -> StringUtils.equals(e.getStagePlanNo(), stagePlanNo)))
                            .collect(Collectors.toList());
                    orderInfoBo.setRepayStagePlanNos(realRepayPlans);
                }).collect(Collectors.toList());
        return orderBos;
    }

    private static Map<RepaySceneEnum, OrderExtInfoByScene> getExtInfoBySceneMap(RepaymentOrderV3 inputRepaymentOrder) {
        Map<RepaySceneEnum, OrderExtInfoByScene> repaySceneExtInfoMap;
        if (MapUtils.isEmpty(inputRepaymentOrder.getRepaySceneExtInfoMap())) {
            repaySceneExtInfoMap = null;
        } else {
            repaySceneExtInfoMap = inputRepaymentOrder.getRepaySceneExtInfoMap().entrySet().stream()
                    .collect(Collectors.toMap(e-> RepaySceneEnum.valueOf(e.getKey()), Map.Entry::getValue));
        }
        return repaySceneExtInfoMap;
    }

}
