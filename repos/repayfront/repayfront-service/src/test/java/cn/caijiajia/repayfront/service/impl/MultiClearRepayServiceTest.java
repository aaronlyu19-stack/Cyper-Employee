package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.StackTraceBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.predicates.MultiClearRepayValidate;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/25 14:12
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class MultiClearRepayServiceTest {

    @InjectMocks
    private MultiClearRepayService multiClearRepayService;
    @Mock
    private MultiClearRepayValidate multiClearRepayValidate;
    @Mock
    private RepayCommonService repayCommonService;

    @Test
    public void jTest() {
        multiClearRepayService.handler(RepayOrderBo.builder().repayPlanBoList(Lists.newArrayList(StagePlanBo.builder().build())).build());

        Mockito.doThrow(RepayFrontBizException.class).when(multiClearRepayValidate).validate(Mockito.any());
        Mockito.when(repayCommonService.buildStackTraceBo(Mockito.any())).thenReturn(StackTraceBo.builder().build());

        multiClearRepayService.handler(RepayOrderBo.builder().repayPlanBoList(Lists.newArrayList(StagePlanBo.builder().repaymentDate(new Date()).build())).build());
    }
}
