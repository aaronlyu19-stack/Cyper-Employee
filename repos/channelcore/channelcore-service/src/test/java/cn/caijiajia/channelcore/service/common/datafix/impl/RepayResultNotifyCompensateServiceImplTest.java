package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultNotifyService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2025/1/23 17:56
 */
public class RepayResultNotifyCompensateServiceImplTest {

    @InjectMocks
    private RepayResultNotifyCompensateServiceImpl repayResultNotifyCompensateService;

    @Mock
    private DataRepairRecordMapper dataRepairRecordMapper;

    @Mock
    private List<IRepayResultNotifyService> repayResultNotifyServices;

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

    }

    @Test
    public void fixByJob() {
        repayResultNotifyCompensateService.fixByJob("{\"fixType\":\"REPAY_RESULT_NOTIFY_COMPENSATE\",\"fixBy\":\"JOB\",\"channel\":\"DXM\",\"fixData\":[{\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"repaySerial\":\"a212dd7d-73d9-4f1c-8ef2-179f5cda9d87\"}]}");

        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new RepayOrder();
                });

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new LendOrder();
                });

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new OrderInfoResp();
                });

        repayResultNotifyCompensateService.fixByJob("{\"fixType\":\"REPAY_RESULT_NOTIFY_COMPENSATE\",\"fixBy\":\"JOB\",\"channel\":\"DXM\",\"fixData\":[{\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\",\"repaySerial\":\"a212dd7d-73d9-4f1c-8ef2-179f5cda9d87\"}]}");

    }
}