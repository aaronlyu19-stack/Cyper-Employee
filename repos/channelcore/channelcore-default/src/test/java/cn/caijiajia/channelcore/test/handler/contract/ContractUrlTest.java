package cn.caijiajia.channelcore.test.handler.contract;

import cn.caijiajia.channelcore.difference.defaults.handle.contract.ContractUrlHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:38
 */
@Ignore
public class ContractUrlTest extends PowerMockBaseTest {
    @InjectMocks
    private ContractUrlHandlerService contractUrlHandlerService;

    @Mock
    private Configs configs;
    @Test
    public void handle() throws Exception {
        when(configs, "getEgressMapping" ).thenReturn(Maps.newHashMap());
        when(configs, "getMobileWhiteList" ).thenReturn(Maps.newHashMap());
        when(configs, "getChannelParams" ).thenReturn(Maps.newHashMap());
        HashMap channelParams=new HashMap();
        channelParams.put(null,new JSONObject());
        when(configs, "getChannelParams" ).thenReturn(channelParams);
        HttpReqContextLocal.creation();
        contractUrlHandlerService.handle(new ContractUrlRequest());
    }
}

