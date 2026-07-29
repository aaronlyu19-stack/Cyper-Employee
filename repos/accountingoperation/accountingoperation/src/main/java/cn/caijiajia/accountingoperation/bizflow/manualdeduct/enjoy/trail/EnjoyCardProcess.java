package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: 试算流程-卡信息查询-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:04 下午
 */
@Slf4j
@Service("enjoyCardProcess")
public class EnjoyCardProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private CardCommonService cardCommonService;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("试算流程-卡信息查询-节点, enjoyCardProcess = {}, enjoyManualDeductContext = {}", processContext.getBizSerial(), JSON.toJSONString(enjoyManualDeductContext));
        List<String> orderNoList = enjoyManualDeductContext.getOrderNoList();
        String uid = enjoyManualDeductContext.getUid();
        // 获取（用户、系统、业务）还呗默认还款卡
//        Map<String, DefaultDebitCardResp> orderDefaultCardMap = new HashMap<>();
        // 订单支持的卡列表（还享花）
        Map<String, List<CardBo>> orderSupportCardMap = new HashMap<>();
        // 获取订单信息
        List<LoanInfoNewItemFeignV2> loanList = tnqBillClientProxy.findByBillsV2(orderNoList, RangeType.L).getLoanList();
        for (LoanInfoNewItemFeignV2 v2 : loanList) {
            String billNo = v2.getBillNo();
//            DefaultDebitCardResp defaultDebitCardResp = cardCommonService.getDefaultDebitCard(uid, v2.getBusinessType(), v2.getBank(), v2.getChannel());
//            orderDefaultCardMap.put(billNo, defaultDebitCardResp);
            List<CardBo> cardBos = cardCommonService.canDeductCardList(uid, v2.getBank(), v2.getChannel(), v2.getBusinessType());
            orderSupportCardMap.put(billNo, cardBos);
        }
//        enjoyManualDeductContext.setOrderDefaultCardMap(orderDefaultCardMap);
        enjoyManualDeductContext.setOrderSupportCardMap(orderSupportCardMap);
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoyCardProcess;
    }
}
