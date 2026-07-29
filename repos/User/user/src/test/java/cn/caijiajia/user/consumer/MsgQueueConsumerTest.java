package cn.caijiajia.user.consumer;

import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.common.msg.UserClosedMsg;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.job.UserClosedListHistoryJob;
import cn.caijiajia.user.mapper.UserClosedListHistoryMapper;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.user.service.ChangeMobileService;
import cn.caijiajia.user.service.WeixinUserService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.cglib.beans.BeanMap;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class MsgQueueConsumerTest extends BaseTest {

    @InjectMocks
    private MsgQueueConsumer msgQueueConsumer;
    @Mock
    private UserDao userDao;

    @Mock
    private WeixinUserService weixinUserService;

    @Mock
    private UserEventsProducer userEventsProducer;

    @Mock
    private ChangeMobileService changeMobileService;

    @Mock
    private RedisClient redisClient;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private ListhubApiFeignClient listhubApiFeignClient;

    @Mock
    private UserClosedListHistoryMapper userClosedListHistoryMapper;

    @Mock
    private Configs configs;

    /**
     * 接收修改手机号消息
     */
    @Test
    public void receiveChangeMobileMsgTest() {
        ChangeMobileMsg userMsg = new ChangeMobileMsg();
        PowerMockito.when(distributedLock.lock(any())).thenReturn(null);
        PowerMockito.doNothing().when(distributedLock).unlock(any());
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
        msgQueueConsumer.receiveChangeMobileMsg(BeanMap.create(userMsg));

        try {
            User user = new User();
            PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
            PowerMockito.doNothing().when(changeMobileService).handleChangeMobileUserData(any(), any(), any());
            msgQueueConsumer.receiveChangeMobileMsg(BeanMap.create(userMsg));
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void customerCloseAccount() {
        try {
            msgQueueConsumer.customerCloseAccount(Collections.singletonMap("status", "STATUS_APPROVED"));
            msgQueueConsumer.customerCloseAccount(Collections.singletonMap("status", "XXXX"));
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
    @Test
    public void receiveCustomersystemCloseAccount() {
        msgQueueConsumer.receiveCustomersystemCloseAccount(Collections.singletonMap("status", "XXXX"));
    }
    @Test
    public void handleCloseAccountMsg() {

        Map<String, Object> map = new HashMap<>();
        List<CustomerInfo> customerInfoList = new ArrayList<>();
        CustomerInfo customer = new CustomerInfo();
        customer.setPhoneNumber(mobile());
        customer.setUid(uid());
        customerInfoList.add(customer);
        map.put("customerInfoList", customerInfoList);

        PowerMockito.when(userDao.closeAccountByMobileBatch(any())).thenReturn(1);
        PowerMockito.doNothing().when(userEventsProducer).closeAccount(any());

        msgQueueConsumer.handleCloseAccountMsg(map);
    }

    @Test
    public void receiveWeixinFollowMsg() {
        Map<String, Object> map = new HashMap<>();
        msgQueueConsumer.receiveWeixinFollowMsg(map);

        map.put("openId","1");
        map.put("appId","1");
        PowerMockito.doNothing().when(weixinUserService).follow(any(),any(),any(),any(),any());
        msgQueueConsumer.receiveWeixinFollowMsg(map);
    }
    @Test
    public void receiveWeixinUnfollowMsg() {

        Map<String, Object> map = new HashMap<>();
        msgQueueConsumer.receiveWeixinUnfollowMsg(map);

        map.put("openId","1");
        map.put("appId","1");
        PowerMockito.doNothing().when(weixinUserService).unfollow(any(),any());
        msgQueueConsumer.receiveWeixinUnfollowMsg(map);
    }

    @Test
    public void uploadUserClosedList() {

        msgQueueConsumer.uploadUserClosedList(new JSONArray());

        List<UserClosedMsg> userClosedMsgs = new ArrayList<>();
        UserClosedMsg userClosedMsg = new UserClosedMsg();
        userClosedMsg.setMobile("18079630001");
        userClosedMsg.setUid(UUID.randomUUID().toString());
        userClosedMsg.setSource(UserClosedListHistoryJob.class.getSimpleName());
        userClosedMsgs.add(userClosedMsg);
        JSONArray payload = (JSONArray) JSON.toJSON(userClosedMsgs);

        msgQueueConsumer.uploadUserClosedList(payload);

        PowerMockito.when(listhubApiFeignClient.queryListContent(any(),any(),any()))
                .thenReturn(new ListContentBo());
        msgQueueConsumer.uploadUserClosedList(payload);

        PowerMockito.when(listhubApiFeignClient.queryListContent(any(),any(),any()))
                .thenThrow(new RuntimeException());
        msgQueueConsumer.uploadUserClosedList(payload);

        PowerMockito.when(listhubApiFeignClient.batchAddContent(any()))
                .thenReturn(Lists.newArrayList(new JSONObject()));
        msgQueueConsumer.uploadUserClosedList(payload);
        Assert.assertTrue(true);

    }
}
