package cn.caijiajia.lendengine.service.consumer;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.consumer.LendengineConsumer;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月11日4:21 下午
 * @Description:
 */
public class LendengineConsumerMockTest extends BaseMockTest {

    @InjectMocks
    private LendengineConsumer consumer;

    @Mock
    private ILendApplyService iLendApplyService;

    @Mock
    private TLendApplyMapper tLendApplyMapper;

    @Mock
    private IOrderPayOffService orderPayOffService;

    @Mock
    private Configs configs;


    @Test
    public void testReceiveLightAssetPayoffMsg() {
        JSONObject json = new JSONObject();
        json.put("orderNo", "orderNo123");
        json.put("orderStatus", "PAY_OFF");
        LendApply lendApply = new LendApply();
        lendApply.setApplyStatus(LendApplyStatus.lent);
        lendApply.setUid("uid");
        lendApply.setOrderNo("orderNo");
        Mockito.when(iLendApplyService.getByOrderNo(Mockito.anyString(), Mockito.anyBoolean())).thenReturn(lendApply);
        Mockito.when(tLendApplyMapper.updateByExampleSelective(Mockito.any(), Mockito.any())).thenReturn(1);
        Mockito.when(orderPayOffService.saveNoError(Mockito.any())).thenReturn(1);
        consumer.receiveLightAssetPayoffMsg(json);

    }
}
