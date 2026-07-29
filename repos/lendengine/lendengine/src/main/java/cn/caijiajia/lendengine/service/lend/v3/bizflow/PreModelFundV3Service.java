package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;

import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class PreModelFundV3Service extends BizFlowLendService {

    Logger log = LoggerFactory.getLogger(PreModelFundV3Service.class);
    @Autowired
    TcInputMySqlSalveService tcInputMySqlSalveService;

    @Override
    public String getBizNodeName() {
        return "AI资方前置";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Map<String, String>> tcFundInfoMap = tcInputMySqlSalveService.getTcAssetInfoValue(true);
        context.getFundInfoV3().getSparkEntityMap().forEach((k, v) -> {
            try {
                v.setSuccessRate(Optional.ofNullable(tcFundInfoMap.get(TcInputMySqlSalveService.SUCCESS_RATE_SUFFIX)).map(m -> m.get(k)).orElse("0"));
                v.setTcRealValue(Optional.ofNullable(tcFundInfoMap.get(TcInputMySqlSalveService.TOTAL_SUFFIX)).map(m -> m.get(k)).orElse("0"));
                v.setTcSetValue(Optional.ofNullable(context.getFundInfoV3().getTcWeNaAssetMap())
                        .map(m -> MapUtils.getString(m, String.valueOf(context.getFundInfoV3().getAssetIdWithBankAssetIdDict().get(k)))).orElse("0"));
            } catch (Exception e) {
                log.warn("build SparkingFundEntity error", e);
            }
        });
        return createSuccessProcessResult();
    }
}
