package cn.caijiajia.channelcore.difference.tcfq.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.tcfq.service.repay.TcfqRepayPlanService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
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
public class TcfqRemittanceBackRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqRemittanceBackRabbitMqHandler handler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private IUserService userService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private TcfqRepayPlanService tcfqRepayPlanService;

    @Test
    public void test() throws Exception {
        RemittanceBackRabbitMqRequest request = JSONObject.parseObject("{\"uid\":\"dadwad\",\"orderNo\":\"AF_AFAD\",\"channel\":\"2\"}",
                RemittanceBackRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("TCFQ");
        when(configsUtil,"fetchChannelConfig",any()).thenReturn(channelConfig);
        when(userService,"queryByUid",any()).thenReturn(new UserInfo());
        when(lendBasicService,"dealLendResult",any()).thenReturn(new LendOrder());
        when(creditQueryService,"getUserApplyPass",any(),any()).thenReturn(new UserApply());
        final LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.SUCCESS.name());
        when(lendOrderExtWrapMapper,"queryExtByOrderNo",any()).thenReturn(lendOrderExt);
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}