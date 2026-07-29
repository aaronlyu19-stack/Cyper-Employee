package cn.caijiajia.lendengine.service.lend.light.v2.p010prefilter;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 前筛策略调用输出结果处理
 *
 * @author: 黄昊
 * @date: 2025/5/20 3:03 PM
 */
@Service
public class LightPreFilterOutputProcessService extends AbstractBizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "前筛策略调用输出结果处理";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {

        // 1.获取执行结果：lePreFilterList
        Object result = processContext.getFacts().get(BizFlowConstants.FACTS_PRE_FILTER_RESULT);

        // 2.前筛结果为空，走正常准入，只有list为空才走预借款
        if (Objects.isNull(result)) {
            processContext.getFacts().put(BizFlowConstants.PRE_FILTER_RESULT_EMPTY, false);
            return createSuccessProcessResult();
        }
        List<String> lePreFilterList = JSON.parseArray(JSON.toJSONString(result), String.class);
        if (CollectionUtils.isEmpty(lePreFilterList)) {
            processContext.getFacts().put(BizFlowConstants.PRE_FILTER_RESULT_EMPTY, true);
            return createSuccessProcessResult();
        }

        // 3.不为空，将获取到的结果填充到processAfterPreFilter，后续准入使用
        context.getLightFundInfo().setProcessAfterPreFilter(lePreFilterList);
        return createSuccessProcessResult();
    }
}
