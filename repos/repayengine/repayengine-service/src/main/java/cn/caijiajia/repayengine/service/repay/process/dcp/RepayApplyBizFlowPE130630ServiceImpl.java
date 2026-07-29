package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 聚合还款单元数据
 * @author: wuqingwu
 * @create: 2024/04/02 14:46
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130630)
public class RepayApplyBizFlowPE130630ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130630;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyBaseRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        if(CollectionUtils.isEmpty(repaymentBillHandleForDcp.getStrategyRespBoList())){
            repaymentBillHandleForDcp.setRepayStrategyFinished(Boolean.TRUE);
            return createSuccessProcessResult();
        }

        RepaymentBillHandleForDcp baseBillHandleForDcp = JSON.parseObject(JSON.toJSONString(repaymentBillHandleForDcp, SerializerFeature.DisableCircularReferenceDetect), RepaymentBillHandleForDcp.class);
        List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList = Lists.newArrayList();
        repaymentBillHandleForDcp.getStrategyRespBoList().forEach(item ->{
            repaymentBillHandleForDcpList.add(RepaymentBillHandleForDcp.builder()
                            .repaymentBillSeqNo(item.getRepaySeqNo())
                            .repaymentBillBaseNo(baseBillHandleForDcp.getRepaymentBillBaseNo())
                            .repayStrategyFinished(Boolean.TRUE)
                            .repayTrialPlanListComponent(buildRepayPlanList(baseBillHandleForDcp.getRepayTrialPlanListComponent(),item.getPlanNoList()))
                            .build());
        });
        //校验新生成的还款单元数据总金额和原还款单元数据总金额是否一致
        checkAmount(repaymentBillHandleForDcpList,baseBillHandleForDcp);

        repayApplyBo.getRepaymentBillHandleForDcpList().removeIf(item -> item.getRepaymentBillBaseNo().equals(repayApplyBo.getCurrentRepaymentBaseBillNo()));
        repayApplyBo.getRepaymentBillHandleForDcpList().addAll(repaymentBillHandleForDcpList);
        return createSuccessProcessResult();
    }

    private void checkAmount(List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList,RepaymentBillHandleForDcp baseBillHandleForDcp) {
        int newAllRepayAmount = repaymentBillHandleForDcpList.stream().map(RepaymentBillHandleForDcp::getRepayTrialPlanListComponent)
                .mapToInt(RepayTrialPlanListComponent::getRepayAmount).sum();
        int oldAllRepayAmount = baseBillHandleForDcp.getRepayTrialPlanListComponent().getRepayAmount();
        if(newAllRepayAmount != oldAllRepayAmount){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);
        }

    }

    private RepayTrialPlanListComponent buildRepayPlanList(RepayTrialPlanListComponent repayTrialPlanListComponent, List<String> planNoList) {
        List<StagePlanRepayComponent> planRepayComponentList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().
                                                                    filter(item -> planNoList.contains(item.getStagePlanNo())).collect(Collectors.toList());
        int repayAmount = planRepayComponentList.stream().map(StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream).mapToInt(RepayComponentInfo::getRepayAmount).sum();
        return RepayTrialPlanListComponent.builder()
                .assetBank(repayTrialPlanListComponent.getAssetBank())
                .assetId(repayTrialPlanListComponent.getAssetId())
                .fundTag(repayTrialPlanListComponent.getFundTag())
                .loanSubject(repayTrialPlanListComponent.getLoanSubject())
                .stagePlanRepayComponentList(planRepayComponentList)
                .repayAmount(repayAmount)
                .paymentTypeList(refreshPayTypeList(repayTrialPlanListComponent.getPaymentTypeList(),repayAmount))
                .build();

    }

    private List<PayToolItem> refreshPayTypeList(List<PayToolItem> payToolItemList, int repayAmount) {
        PayToolItem payToolItem = modelMapper.map(payToolItemList.get(0), PayToolItem.class);
        payToolItem.setPayableAmount(repayAmount);
        return Lists.newArrayList(payToolItem);
    }

}
