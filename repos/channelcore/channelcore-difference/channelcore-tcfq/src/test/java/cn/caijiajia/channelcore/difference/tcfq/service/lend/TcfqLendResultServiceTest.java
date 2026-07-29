package cn.caijiajia.channelcore.difference.tcfq.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqLendResultServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqLendResultService service;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private LendFeignClient lendFeignClient;
    @Mock
    private ILendQueryService lendQueryService;

    @Test
    public void test() throws Exception {
        final LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.SUCCESS.name());
        when(lendBasicService,"dealLendResult",any()).thenReturn(new LendOrder());
        when(lendBasicService,"queryLendOrderExtsByOrderNos",any()).thenReturn(Lists.newArrayList(lendOrderExt));
        when(lendBasicService,"queryLendOrderExts",any(),any(),any(),any(),any(),any()).thenReturn(Lists.newArrayList());
        when(lendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(new LendOrder());
        when(lendFeignClient,"getLendResultV2",any()).thenReturn(new GetLendResultV2Resp());
        when(lendQueryService,"lendQuery",any()).thenReturn(new OrdersInfo());


        service.getCreditChannel();
        service.convertAuditStatus(new LendOrder());
        service.dealLendResult(new LendResultRabbitMqRequest());
        final ResultHandleJobParams resultHandleJobParams = new ResultHandleJobParams();
        resultHandleJobParams.setStatus(LendOrderExtStatusEnum.INIT.name());
        service.getAndDealLendResult(resultHandleJobParams);
    }

}