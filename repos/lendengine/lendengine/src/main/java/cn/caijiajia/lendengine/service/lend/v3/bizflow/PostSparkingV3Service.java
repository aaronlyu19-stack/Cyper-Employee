package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.SparkingFundEntity;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PostSparkingV3Service extends BizFlowLendService {

    public static final String OUT_PUT_KEY = "OUTPUT";


    @Override
    public String getBizNodeName() {
        return "资方模型分";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> facts = processContext.getFacts();
        Map<String, SparkingFundEntity> map = Optional.ofNullable(facts.get(OUT_PUT_KEY)).map(j -> JSON.parseArray(JSON.toJSONString(j), SparkingFundEntity.class))
                .orElse(new ArrayList<>()).stream().collect(Collectors.toMap(SparkingFundEntity::getAssetIdName, s -> s, (v1, v2) -> v1));
        if (MapUtils.isEmpty(map)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_SPARKING_1_V3, ErrorRspCode.ASSET_SPARKING_FUND_WEIGHT_EMPTY.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.ASSET_SPARKING_FUND_WEIGHT_EMPTY);
        }
        context.getFundInfoV3().setSparkEntityMap(map);
        return createSuccessProcessResult();
    }


}
