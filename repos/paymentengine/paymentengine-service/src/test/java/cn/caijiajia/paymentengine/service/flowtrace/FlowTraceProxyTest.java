package cn.caijiajia.paymentengine.service.flowtrace;

import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/14 14:31
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class FlowTraceProxyTest {

    @InjectMocks
    private FlowTraceProxy flowTraceProxy;

    @Test
    public void test(){
        flowTraceProxy.tryBindCardNode(BindCardApplyContext.builder().bindCardApplyBo(BindCardApplyBo.builder().sceneCode(SceneCodeEnum.LEND).build()).build());
        flowTraceProxy.confirmBindCardNode(BindCardApplyContext.builder().bindCardApplyBo(BindCardApplyBo.builder().sceneCode(SceneCodeEnum.LEND).build()).build());
        flowTraceProxy.channelStrategyNode(BindCardApplyContext.builder().bindCardApplyBo(BindCardApplyBo.builder().sceneCode(SceneCodeEnum.LEND).build()).build());
    }
}
