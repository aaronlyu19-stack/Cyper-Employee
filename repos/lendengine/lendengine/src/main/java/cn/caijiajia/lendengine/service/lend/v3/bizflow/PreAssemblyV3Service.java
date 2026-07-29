package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PreAssemblyV3Service extends BizFlowLendService {

    Logger logger = LoggerFactory.getLogger(PreAssemblyV3Service.class);
    @Autowired
    Configs configs;
    @Autowired
    LendRouteV3FunctionService functionService;

    @Override
    public String getBizNodeName() {
        return "数据装配前置节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        preAssembleLogic(processContext, context);
        return createSuccessProcessResult();
    }

    private void preAssembleLogic(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, List<String>> excludeMap = configs.getSpecialExclude();
        String bank = context.getFundInfoV3().getBank();
        processContext.getFacts().put(LendRouteV3Constants.PROCESS_RETRY_KEY, null);
        try {
            if (StringUtils.isNotEmpty(bank)) {
                if (excludeMap.containsKey(bank)) {
                    String realAssetId = getRealAssetId(functionService.sendToBankGateWay(context, bank));
                    if (StringUtils.isEmpty(realAssetId)) {
                        retryProcess(processContext, context);
                        return;
                    }
                    context.getFundInfoV3().setAssetId(realAssetId);
                }
            }
        } catch (Exception e) {
            logger.warn("数据装配前置节点异常：" + bank, e);
            context.getFundInfoV3().getPreAssembleLogMap().put("bank invoke error", bank);
            retryProcess(processContext, context);
        }
    }

    private void retryProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        processContext.getFacts().put(LendRouteV3Constants.PROCESS_RETRY_KEY, LendRouteV3Constants.PROCESS_RETRY_FULL);
        buildSpecialExcludes(context);
    }

    private void buildSpecialExcludes(LendRouteContextV3 context) {
        List<String> excludeLists = new ArrayList<>();
        excludeLists.add(context.getFundInfoV3().getBank());
        context.getLendRouteBoV3().setExcludeBanks(excludeLists);
    }

    private String getRealAssetId(PreLendResp preLendResp) {
        if (!ObjectUtils.isEmpty(preLendResp) && TransResultStatus.SUCCESS.name().equals(preLendResp.getStatus())) {
            if (!ObjectUtils.isEmpty(preLendResp.getFund())) {
                return preLendResp.getFund().getBankCode();
            }
        }
        return null;
    }
}
