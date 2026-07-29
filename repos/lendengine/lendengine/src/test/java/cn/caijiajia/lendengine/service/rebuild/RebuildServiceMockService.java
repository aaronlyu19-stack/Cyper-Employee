package cn.caijiajia.lendengine.service.rebuild;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.req.RebuildOrderReq;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRebuildRepository;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.impl.event.handler.EsignProduceEventHandler;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;

public class RebuildServiceMockService extends BaseMockTest {

    @InjectMocks
    private RebuildService rebuildService;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private LoanCoreService loanCoreService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private LendApplyRebuildRepository lendApplyRebuildRepository;

    @Mock
    private EsignProduceEventHandler esignProduceEventHandler;

    @Mock
    private IEventService eventService;


    @Test
    public void test() {

        RebuildOrderReq req = new RebuildOrderReq();
        req.setOldOrderNo("old");
        req.setNewOrderNo("new");
        req.setUid("abc");
        req.setCusOrderNo("cus");
        LendApply lendApply = new LendApply();
        lendApply.setBizSerial(IDUtils.genId());
        Mockito.when(lendApplyService.getByOrderNo(Mockito.anyString(), Mockito.any(Boolean.class))).thenReturn(lendApply);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = new TnqBillRespFeignV2();
        tnqBillRespFeignV2.setLoanList(Lists.newArrayList(new LoanInfoNewItemFeignV2()));
        Mockito.when(loanCoreService.queryTnqBillV2(Mockito.any(CommonOrderQueryInput.class))).thenReturn(tnqBillRespFeignV2);
        Mockito.doNothing().when(lendApplyRebuildRepository).save(Mockito.any(), Mockito.any());
//        Mockito.doNothing().when(eventService).saveEvent(Mockito.any(),Mockito.anyString());
        Mockito.when(modelMapper.map(Mockito.any(), Mockito.eq(LendApply.class))).thenReturn(lendApply);
        rebuildService.rebuildOrder(req);


    }


}
