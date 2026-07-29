package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.BillTrailDetail;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import cn.caijiajia.accountingoperation.constant.ReqTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 试算流程-试算结果处理-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:05 下午
 */
@Slf4j
@Service("enjoyTrailResultProcess")
public class EnjoyTrailResultProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private EnjoyCommonService enjoyCommonService;

    @Autowired
    private EnjoyService enjoyService;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("试算流程-试算结果处理-节点, enjoyTrailResultProcess = {}, enjoyManualDeductContext = {}", processContext.getBizSerial(), JSON.toJSONString(enjoyManualDeductContext));
        // 试算结果
        List<EnjoyTrailBO> enjoyTrailRespList = enjoyManualDeductContext.getEnjoyTrailRespList();
        List<String> stmtNoList = enjoyTrailRespList.stream().map(EnjoyTrailBO::getStmtNo).distinct().collect(Collectors.toList());
        List<String> orderNoList = enjoyTrailRespList.stream().map(EnjoyTrailBO::getOrderNo).distinct().collect(Collectors.toList());
        // 卡信息
        Map<String, List<CardBo>> orderSupportCardMap = enjoyManualDeductContext.getOrderSupportCardMap();
        List<CardBo> cardBos = manualDeductCommonService.retainListAll(orderSupportCardMap);

        // 试算后的实还金额
        int repayAmount = enjoyTrailRespList.stream().mapToInt(v -> IntegerUtil.nullToZeroInt(v.getRepayAmount())).sum();
        // 账期校验
        enjoyCommonService.checkPackgeRepapy(stmtNoList, enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getTradeType(), enjoyTrailRespList, repayAmount);
        List<BillTrailDetail> billDetails = getBillDetails(enjoyManualDeductContext.getUid(), enjoyTrailRespList);
        EnjoyTrailResp trailResp = new EnjoyTrailResp();
        trailResp.setStmtNo(stmtNoList);
        trailResp.setBillDetails(billDetails);
        trailResp.setOrderNo(orderNoList);
        trailResp.setDeductAmount(repayAmount);
        trailResp.setCardVoList(convertCardVo(cardBos));
        trailResp.setOperatorGroup(manualDeductCommonService.getUserOrg(ReqTypeEnum.MANUAL_DEDUCT));
        // 设置最小扣款金额
        trailResp.setMinDeductAmount(manualDeductCommonService.getManualDeductAmount(enjoyManualDeductContext.getOperator()));
        enjoyManualDeductContext.setTrailResp(trailResp);
        return createSuccessProcessResult();
    }

    private List<BillTrailDetail> getBillDetails(String uid, List<EnjoyTrailBO> enjoyTrailRespList) {
        Map<String, List<EnjoyTrailBO>> enjoyTrailRespMap = enjoyTrailRespList.stream().collect(Collectors.groupingBy(EnjoyTrailBO::getStmtNo));
        List<String> stmtNoList = new ArrayList<>(enjoyTrailRespMap.keySet());
        // 获取账期信息
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = enjoyCommonService.getTntStmtQueryGroup(uid, stmtNoList);
        List<EnjoyQueryResp> enjoyQueryResp = enjoyService.convertToStmtEnjoyQueryResp(tntStmtQueryRespFeign);
        Map<String, EnjoyQueryResp> stmtMap = enjoyQueryResp.stream().collect(Collectors.toMap(s -> s.getStmtNo().replace("-", ""), Function.identity()));
        return enjoyTrailRespMap.entrySet().stream().map(entry -> mapToBillTrailDetail(entry.getKey(), entry.getValue(), stmtMap)).collect(Collectors.toList());

    }

    private BillTrailDetail mapToBillTrailDetail(String stmtNo, List<EnjoyTrailBO> enjoyTrailBOS, Map<String, EnjoyQueryResp> stmtMap) {
        EnjoyQueryResp enjoyQueryResp = stmtMap.getOrDefault(stmtNo, new EnjoyQueryResp());
        BillTrailDetail billTrailDetail = new BillTrailDetail();
        billTrailDetail.setStmtNo(stmtNo);
        billTrailDetail.setIsOverDue(enjoyQueryResp.getIsOverDue());
        billTrailDetail.setPmtDueDate(enjoyQueryResp.getPmtDueDate());
        List<TrailOrderInfo> orderInfos = enjoyTrailBOS.stream().map(this::convertToOrderInfos).collect(Collectors.toList());
        billTrailDetail.setOrderInfos(orderInfos);
        return billTrailDetail;
    }

    private TrailOrderInfo convertToOrderInfos(EnjoyTrailBO enjoyTrailBO) {
        TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
        trailOrderInfo.setOrderNo(enjoyTrailBO.getOrderNo());
        trailOrderInfo.setStagePlanNo(enjoyTrailBO.getTermId());
        trailOrderInfo.setStageNo(enjoyTrailBO.getTermNo());
        return trailOrderInfo;
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoyTrailResultProcess;
    }

    /**
     * 转换卡信息对象
     *
     * @param cardBos
     * @return
     */
    private List<EnjoyTrailResp.Card> convertCardVo(List<CardBo> cardBos) {
        if (CollectionUtils.isEmpty(cardBos)) {
            return new ArrayList();
        }
        return cardBos.stream().map(item -> {
            EnjoyTrailResp.Card cardVo = new EnjoyTrailResp.Card();
            cardVo.setCardId(item.getCardId());
            cardVo.setCardNo(item.getCardNo());
            cardVo.setDefaultDebitCard(item.isDefault());
            return cardVo;
        }).collect(Collectors.toList());

    }
}
