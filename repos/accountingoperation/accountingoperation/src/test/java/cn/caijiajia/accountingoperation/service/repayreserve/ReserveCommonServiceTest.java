package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.ares.SaveReserveInfoReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
/**
 * ReserveCommonService单测
 *
 * @author: wuqingwu
 * @create: 2025/10/20 11:00
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ReserveCommonServiceTest {

    @InjectMocks
    private ReserveCommonService reserveCommonService;

    @Mock
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Mock
    private TNQBillRespFeign tnqBillRespFeign;

    @Spy
    private ReserveCommonService spyReserveCommonService = new ReserveCommonService();

    /**
     * 测试saveAresReserveInfo方法正常场景
     */
    @Test
    public void testSaveAresReserveInfoNormal() throws Exception {
        // 准备测试数据
        SaveReserveInfoReq req = new SaveReserveInfoReq();
        req.setUid("123456");
        req.setOperator("test_operator");
        req.setExtraOperator("test_extra_operator");
        req.setAmount(10000);
        req.setRepayAmount(10000);
        req.setPartRepayFlag("N");

        // 添加计划信息
        ReservePlanInfoDto planInfo = new ReservePlanInfoDto();
        planInfo.setPlanNo("plan001");
        planInfo.setOrderNo("order001");
        planInfo.setRepayAmount(10000);
        req.setPlanInfos(Arrays.asList(planInfo));

        // 模拟loanList
        LoanInfoNewItemFeign loanInfo = new LoanInfoNewItemFeign();
        when(tnqBillRespFeign.getLoanList()).thenReturn(Arrays.asList(loanInfo));

        // 模拟buildBase方法返回值
        OfflineReserveRepayReq repayReq = new OfflineReserveRepayReq();
        Method buildBaseMethod = ReserveCommonService.class.getDeclaredMethod("buildBase", String.class);
        buildBaseMethod.setAccessible(true);
        when(buildBaseMethod.invoke(spyReserveCommonService, "123456")).thenReturn(repayReq);

        // 模拟saveOfflineRepayReserveInfo方法返回值
        List<String> expectedReserveNos = Arrays.asList("RESERVE001");
        Method saveOfflineRepayReserveInfoMethod = ReserveCommonService.class.getDeclaredMethod(
                "saveOfflineRepayReserveInfo",
                OfflineReserveRepayReq.class,
                List.class,
                List.class,
                String.class
        );
        saveOfflineRepayReserveInfoMethod.setAccessible(true);
        when(saveOfflineRepayReserveInfoMethod.invoke(spyReserveCommonService,
                any(OfflineReserveRepayReq.class),
                any(List.class),
                any(List.class),
                anyString())).thenReturn(expectedReserveNos);
        when(innerssoVoFeignClientProxy.getUserIdByUsername(anyString())).thenReturn("userId");
        // 执行测试方法
        List<String> actualReserveNos = reserveCommonService.saveAresReserveInfo(req, tnqBillRespFeign, "INVOKE");

        // 验证结果
        assertEquals(expectedReserveNos, actualReserveNos);
        // 验证参数设置
        assertEquals("ARES", repayReq.getReserveChannel());
        assertEquals("test_operator", repayReq.getOperator());
        assertEquals("test_extra_operator", repayReq.getExtraOperator());
        assertEquals(Integer.valueOf(10000), repayReq.getAmount());
        assertEquals(Integer.valueOf(10000), repayReq.getRepayAmount());
        assertEquals("N", repayReq.getParRepaymentFlag());
    }
}
