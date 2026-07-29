package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.domain.AdjustRuleWorkOrder;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustConfigProxy;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AccountAdjustConfigServiceTest {

    @Mock
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Mock
    private AccountAdjustConfigProxy configProxy;
    @Mock
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;
    @Mock
    private AdjustRuleService adjustRuleService;
    @Mock
    private WorkOrderCommonService workOrderCommonService;
    @Mock
    private DistributedLock distributedLock;

    @InjectMocks
    private AccountAdjustConfigService accountAdjustConfigService;


    @Test
    public void testGetRuleDes() {
        String ruleDes = accountAdjustConfigService.getRuleDes("{}");
        Assert.assertNotNull(ruleDes);
    }

    @Test
    public void testBuildAdjustRuleWorkOrder() {
        // Setup
        when(workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.OFFLINE_REPAY_RESERVE)).thenReturn("result");

        // Run the test
        final AdjustRuleWorkOrder result = accountAdjustConfigService.buildAdjustRuleWorkOrder("code", "remark", Arrays.asList("value"));

        // Verify the results
        Assert.assertNotNull(result);
    }
}