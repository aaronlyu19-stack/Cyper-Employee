package cn.caijiajia.repayengine.service.repay.process.heavyasset;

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
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @description: 拆扣款单前置
 * @author: wuqingwu
 * @create: 2023/09/08 14:12
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170010)
public class RepayApplyBizFlowPH170010ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170010;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayApplyContext) {
            //添加还款视图埋点
            repayFlowTraceProxy.dealRepayDeduct(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
            repayFlowTraceProxy.deductSelect(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
            //当前子流程使用的流水号是还款单编号,此处的风险在于如果后续流程处理不当，导致扣款后扣款单状态没有变成 非 PRE_DEDUCT 状态，将会造成子流程无限循环死锁，最终打爆数据库
            RepayApplyBo repayApplyBo = ((RepayApplyContext) repayContext).getBo();
            refreshProcessContext(repayApplyBo.getCurrentRepaymentBillNo());

            PayType payType = repayApplyBo.getPayToolItemList().get(0).getPayType();
            processContext.getFacts().put(Constant.PAY_TYPE,payType.name());
            processContext.getFacts().put(Constant.REPAYENGINE_GRAY_VERSION_KEY,Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V4_0_0);

        }
    }

    private void refreshProcessContext(String currentRepaymentBillNo) {
        ConcurrentHashMap<String, String> userDefinedParams = bizFlowTaskUserDefinedParams.get();
        if (ObjectUtils.isEmpty(userDefinedParams)) {
            userDefinedParams = new ConcurrentHashMap<>();
        }
        userDefinedParams.put(CommonConst.BIZ_FACTS_KEY_CURRENT_REPAYMENT_BILL_NO, currentRepaymentBillNo);
        bizFlowTaskUserDefinedParams.set(userDefinedParams);
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //重要：针对当前流程（子线程）通过 JSON 返序列化重新生成一个 RepayApplyBo，避免变量共享的问题
        RepayApplyBo repayApplyBo = JSONObject.parseObject(JSON.toJSONString(repayContext.getBo(), SerializerFeature.DisableCircularReferenceDetect), RepayApplyBo.class);
        repayApplyBo.setCurrentRepaymentBillNo(bizFlowTaskUserDefinedParams.get().get(CommonConst.BIZ_FACTS_KEY_CURRENT_REPAYMENT_BILL_NO));
        repayContext.setParentBizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V4_0_0_HANDLE));
        repayContext.setBo(repayApplyBo);
        return createSuccessProcessResult();
    }
}
