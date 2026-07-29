package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PostLightRouteBottomServiceTest {

    private String lightRouteResult = "{\"decisionResult\":\"T\",\"assetid\":\"CCICBANK\"}";

    @InjectMocks
    private PostLightRouteBottomService postLightRouteBottomService;

    @Mock
    private FundConfigUtilService fundConfigUtilService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        when(fundConfigUtilService.isLightAssetBank(any())).thenReturn(true);
    }

    @Test
    public void testDoProcessAction() {
        System.out.println(postLightRouteBottomService.getBizNodeName());
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        doProcess(postLightRouteBottomService, processContext);
        assert (!processContext.getRequestParam().getLendRouteV3Resp().isHeavyToLight());
        processContext.getFacts().put("OUTPUT", JSON.parseObject(lightRouteResult));
        doProcess(postLightRouteBottomService, processContext);
        assert (processContext.getRequestParam().getLendRouteV3Resp().isHeavyToLight());
    }

    private boolean doProcess(PostLightRouteBottomService postLightRouteBottomService, ProcessContext<LendRouteContextV3> processContext) {
        try {
            postLightRouteBottomService.doProcessAction(processContext, processContext.getRequestParam());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}