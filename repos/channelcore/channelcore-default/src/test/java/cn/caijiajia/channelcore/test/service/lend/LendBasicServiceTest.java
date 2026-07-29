package cn.caijiajia.channelcore.test.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteV3BO;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:27
*/
@Ignore
public class LendBasicServiceTest extends PowerMockBaseTest {
@InjectMocks
private LendBasicServiceImpl lendBasicServiceImpl;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendFeignClient lendFeignClient;
    @Test
    public void saveLendOrder() throws Exception {
    lendBasicServiceImpl.saveLendOrder(new LendOrder());
    }
    @Test
    public void updateOrderNoAndStatusBySerialAndChannel() throws Exception {
    lendBasicServiceImpl.updateOrderNoAndStatusBySerialAndChannel("","","","");
    }
    @Test
    public void updateStatusAndMessageBySerialAndChannel() throws Exception {
    lendBasicServiceImpl.updateStatusAndMessageBySerialAndChannel("","","","");
    }
    @Test
    public void updateStatusAndMessageByOrderNo() throws Exception {
    lendBasicServiceImpl.updateStatusAndMessageByOrderNo("","","");
    }
    @Test
    public void getUserLendData() throws Exception {
        LendGetUserLendDataResp dataResp=new LendGetUserLendDataResp();
        dataResp.setRespCode(200);
        when(lendFeignClient,"getUserLendData",any()).thenReturn(dataResp);
        lendBasicServiceImpl.getLendRoute(LendRouteV3BO.assembleLendRouteV3BO("","",100000,12, null, null));
    }
    @Test
    public void dealLendResult() throws Exception {
        String orderno="123";

        LendOrderExt lendOrderExt =new LendOrderExt();
        lendOrderExt.setStatus("rejected");
        when(lendOrderExtWrapMapper,"queryExtByOrderNo",any()).thenReturn(lendOrderExt);
        LendResultRabbitMqRequest mqRequest=new LendResultRabbitMqRequest();
        mqRequest.setFirstOrderNo(orderno);
        mqRequest.setOrderNo(orderno);
        mqRequest.setLendStatus(LendStatusCode.lent);
        lendBasicServiceImpl.dealLendResult(mqRequest);
    }
    @Test
    public void queryBySerialAndChannel() throws Exception {
    lendBasicServiceImpl.queryBySerialAndChannel("","");
    }
    @Test
    public void queryByOrderNoAndChannel() throws Exception {
    lendBasicServiceImpl.queryByOrderNoAndChannel("","");
    }
    @Test
    public void queryByOrderNo() throws Exception {
    lendBasicServiceImpl.queryByOrderNo("");
    }
    @Test
    public void queryLendingOrdersByUid() throws Exception {
    lendBasicServiceImpl.queryLendingOrdersByUid("");
    }
    @Test
    public void queryExtBySerialAndChannel() throws Exception {
    lendBasicServiceImpl.queryExtBySerialAndChannel("","");
    }
}

