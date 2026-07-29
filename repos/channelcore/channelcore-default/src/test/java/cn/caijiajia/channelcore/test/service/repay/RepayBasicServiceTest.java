package cn.caijiajia.channelcore.test.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class RepayBasicServiceTest extends PowerMockBaseTest {
@InjectMocks
private RepayBasicServiceImpl repayBasicServiceImpl;

    @Mock
    private RepayOrderWrapMapper repayOrderWrapMapper;
    @Test
    public void updateStatusAndMessageBySerialAndChannelAndOrderNo() throws Exception {
    repayBasicServiceImpl.updateStatusAndMessageBySerialAndChannelAndOrderNo("","","","","");
    }
    @Test
    public void queryBySerialAndChannel() throws Exception {
    repayBasicServiceImpl.queryBySerialAndChannel("","");
    }
    @Test
    public void updateStatusAndMessageByInnerSerial() throws Exception {
    repayBasicServiceImpl.updateStatusAndMessageByInnerSerial("","","");
    }
    @Test
    public void queryByInnerSerial() throws Exception {
    repayBasicServiceImpl.queryByInnerSerial("");
    }
    @Test
    public void saveRepayOrder() throws Exception {
    repayBasicServiceImpl.saveRepayOrder(new RepayOrder());
    }
    @Test
    public void updateInnerSerialBySerialAndChannelAndOrderNo() throws Exception {
    repayBasicServiceImpl.updateInnerSerialBySerialAndChannelAndOrderNo("","","","");
    }
}

