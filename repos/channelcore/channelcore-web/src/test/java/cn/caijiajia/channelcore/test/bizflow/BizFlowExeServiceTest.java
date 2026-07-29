package cn.caijiajia.channelcore.test.bizflow;

import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyInBo;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyOutBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.test.BaseSpringTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <pre>
 * 业务流相关单测
 * </pre>
 * Created by wangtaotao on 2022/9/20.
 */
@Ignore
public class BizFlowExeServiceTest extends BaseSpringTest {

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Test
    public void runAccessStrategyTest() {
        String channel = "VIVO";
        AccessStrategyInBo accessStrategyInBo = new AccessStrategyInBo();
        accessStrategyInBo.setChannel(channel);
        accessStrategyInBo.setAccessStage(AccessStepEnum.CREDIT_APPLY.name());
        accessStrategyInBo.setName("高路恒");
        accessStrategyInBo.setIdNoMD5("781c38ec7a26ab7c320079447e2d703b");
        Map<String, List<String>> channelLightAccessList = configs.getChannelcoreChannelLightAccess();
        List<String> lightAccessList = channelLightAccessList.get(channel);
        accessStrategyInBo.setFundList(lightAccessList);
        AccessStrategyOutBo accessStrategyOutBo = bizFlowExeService.runAccessStrategy("781c38ec7a26ab7c320079447e2d703b", UUID.randomUUID().toString(), accessStrategyInBo);
        System.out.println(accessStrategyOutBo);
    }

    @Test
    public void runCreditStrategyTest() {
        String channel = "VIVO";
        CreditStrategyInBo creditStrategyInBo = new CreditStrategyInBo();
        creditStrategyInBo.setChannel(channel);
        creditStrategyInBo.setHeightFlag(StrategyConstants.ACCESS_ACCEPTED);
        creditStrategyInBo.setLightFlag(StrategyConstants.ACCESS_ACCEPTED);
        Map<String, List<String>> channelLightAccessList = configs.getChannelcoreChannelLightAccess();
        List<String> lightAccessList = channelLightAccessList.get(channel);
        creditStrategyInBo.setLightList(lightAccessList);
        CreditStrategyOutBo creditStrategyOutBo = bizFlowExeService.runCreditStrategy("781c38ec7a26ab7c320079447e2d703b", UUID.randomUUID().toString(), creditStrategyInBo);
        System.out.println(creditStrategyOutBo);
    }
}
