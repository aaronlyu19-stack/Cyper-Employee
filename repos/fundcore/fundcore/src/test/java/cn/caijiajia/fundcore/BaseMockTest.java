package cn.caijiajia.fundcore;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

/**
 * @author 胡彪
 * @date 2020-07-08
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public abstract class BaseMockTest {

    @Mock
    protected StagePlanMapper stagePlanMapper;
    @Mock
    protected StageOrderService stageOrderService;
    @Mock
    protected StagePlanService stagePlanService;
    @Mock
    protected StageOrderMapper stageOrderMapper;
    @Mock
    protected CreditInfoService creditInfoService;
    @Mock
    protected CreditInfoMapper creditInfoMapper;
    @Mock
    protected TransLogMapper transLogMapper;
    @Mock
    protected TransLogService transLogService;
    @Mock
    protected Configs configs;

    @Before
    public void init() throws IOException {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
    }

    /**
     * Mock 线程池bean的异步调用
     *     @Captor
     *     private ArgumentCaptor<T> argumentCaptor;
     *     通过argumentCaptor.capture()
     *     通过被@InjectMocks注解的bean进行测试方法调用
     *     再通argumentCaptor.getValue().execute()
     *
     *
     *  Mock 方法入参的自定义
     *      Mockito.argThat()
     *
     *  Mock 同一个方法的多次不同返回
     *      when(mockService.test(any()).thenReturn(null).thenReturn(new Object());
     *
     */

}
