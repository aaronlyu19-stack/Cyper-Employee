package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @description: 轻资产扣款前置事件
 * @author: wuqingwu
 * @create: 2021/08/02 11:36
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL070012ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070012;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayApplyContext) {
            //当前子流程使用的流水号是还款单编号,此处的风险在于如果后续流程处理不当，导致扣款后扣款单状态没有变成 非 PRE_DEDUCT 状态，将会造成子流程无限循环死锁，最终打爆数据库
            List<BaseDeductBill> unDeductBillList = fetchPreDeductBillList(((RepayApplyContext) repayContext).getBo().getRepayApplyNo(), repayContext.getSubBizSerial());
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, unDeductBillList.isEmpty());
            String currentDeductBillNo = unDeductBillList.isEmpty() ? StringUtils.EMPTY : unDeductBillList.get(0).getDeductBillNo();
            refreshProcessContext(currentDeductBillNo);
        }
    }

    private void refreshProcessContext( String currentDeductBillNo) {
        ConcurrentHashMap<String, String> userDefinedParams = lightAssetBizFlowTaskUserDefinedParams.get();
        if (ObjectUtils.isEmpty(userDefinedParams)) {
            userDefinedParams = new ConcurrentHashMap<>();
        }
        userDefinedParams.put(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_NO, currentDeductBillNo);
        lightAssetBizFlowTaskUserDefinedParams.set(userDefinedParams);
    }

    private List<BaseDeductBill> fetchPreDeductBillList(String repayApplyNo, String currentRepaymentBillNo) {
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayApplyNo, currentRepaymentBillNo);
        return deductBillList.stream()
                .filter(deductBill -> DeductStatus.PRE_DEDUCT.equals(deductBill.getDeductStatus()))
                .filter(deductBill -> !PayType.COUPON_PAY.equals(deductBill.getPayType()))
                .filter(deductBill -> !PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                .sorted(Comparator.comparingInt(BaseDeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //重要：针对当前流程（子线程）通过 JSON 返序列化重新生成一个 RepayApplyBo，避免变量共享的问题
        RepayApplyBo repayApplyBo = JSONObject.parseObject(JSON.toJSONString(repayContext.getBo(), SerializerFeature.DisableCircularReferenceDetect), RepayApplyBo.class);
        repayApplyBo.setCurrentDeductBillNo(lightAssetBizFlowTaskUserDefinedParams.get().get(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_NO));
        repayApplyBo.setParentBizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_1_0_HANDLE));
        repayContext.setBo(repayApplyBo);
        return createSuccessProcessResult();
    }

}
