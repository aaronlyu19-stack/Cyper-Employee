package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.constant.SparklingParamsConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.util.RepayFrontRouteConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/28 14:07
 */
@Slf4j
@Service("repayCheckStrategyP090020")
public class RepayCheckStrategyP090020Process extends BaseBizFlowProcess<RepayOrderBo> {


    @Autowired
    private RepayCommonService repayCommonService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {

        Map<String, Object> facts = processContext.getFacts();
        try {
            String refusedFlag = RepayFrontRouteConvertUtils.parseFact(facts.get(SparklingParamsConstants.REFUSED_FLAG));
            if(StringUtils.isNotBlank(refusedFlag)){
                if(Constants.STRING_Y.equals(refusedFlag)){
                    //存在策略拦截的订单信息
                    repayCommonService.addStagePlanToRefuse(repayOrderBo, repayOrderBo.getRefuseRepayInfo());
                    return createSuccessProcessResult();
                }
                if(Constants.STRING_N.equals(refusedFlag)){
                    //策略检查通过，不进行拦截，原信息置空
                    repayOrderBo.setRefuseRepayInfo(null);
                    return createSuccessProcessResult();
                }
            }
//
//            if(facts.get(SparklingParamsConstants.REFUSED_FLAG) != null){
//                List<RepayCheckStrategyRespBo> strategyRespBoList = JSON.parseArray(JSON.toJSONString(facts.get(SparklingParamsConstants.ORDER_INFO_LIST)) , RepayCheckStrategyRespBo.class);
//                if(CollectionUtils.isNotEmpty(strategyRespBoList)){
//                    List<RepayCheckStrategyRespBo> refuseOrderInfoList = strategyRespBoList.stream().filter(item -> Constants.STRING_Y.equals(item.getRefusedFlag())).collect(Collectors.toList());
//                    if(CollectionUtils.isNotEmpty(refuseOrderInfoList)){
//                        //存在策略拦截的订单信息
//                        repayCommonService.addStagePlanToRefuse(repayOrderBo, repayOrderBo.getRefuseRepayInfo());
//                        return createSuccessProcessResult();
//                    }
//                    //策略检查通过，不进行拦截，原信息置空
//                    repayOrderBo.setRefuseRepayInfo(null);
//                    return createSuccessProcessResult();
//                }
//            }
            //存在策略拦截的订单信息
            repayCommonService.addStagePlanToRefuse(repayOrderBo, repayOrderBo.getRefuseRepayInfo());
            return createSuccessProcessResult();
        } catch (Exception e){
            //存在策略拦截的订单信息
            repayCommonService.addStagePlanToRefuse(repayOrderBo, repayOrderBo.getRefuseRepayInfo());
            return createSuccessProcessResult();
        }

    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
