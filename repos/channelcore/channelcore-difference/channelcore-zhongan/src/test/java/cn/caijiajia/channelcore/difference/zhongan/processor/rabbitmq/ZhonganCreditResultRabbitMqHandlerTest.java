package cn.caijiajia.channelcore.difference.zhongan.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import junit.framework.TestCase;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @author wuxiaoxing
 * @date 2022/10/10 13:55
 */
public class ZhonganCreditResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private  ZhonganCreditResultRabbitMqHandler zhonganCreditResultRabbitMqHandler;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);


            when(configsUtil, "ignoreHandle", any()).thenReturn(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        zhonganCreditResultRabbitMqHandler.handle(request);
    }
}