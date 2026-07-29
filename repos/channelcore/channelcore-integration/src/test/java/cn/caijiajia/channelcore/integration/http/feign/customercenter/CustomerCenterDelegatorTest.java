package cn.caijiajia.channelcore.integration.http.feign.customercenter;

import cn.caijiajia.customercenter.sdk.CustomerHashFeignClientProxy;
import cn.caijiajia.personas.common.resp.UserHashResp;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2025/1/13 15:49
 */
public class CustomerCenterDelegatorTest {

    @InjectMocks
    private CustomerCenterDelegator customerCenterDelegator;

    @Mock
    private CustomerHashFeignClientProxy customerHashFeignClientProxy;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(customerHashFeignClientProxy.getUserHashByMd5(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<UserHashResp> list = Lists.newArrayList();
                    UserHashResp userHashResp = UserHashResp.builder().uid("222").updatedAt(new DateTime(new Date()).minusDays(10).toDate()).build();
                    UserHashResp userHashResp1 = UserHashResp.builder().uid("1111").updatedAt(new DateTime(new Date()).minusDays(11).toDate()).build();
                    list.add(userHashResp);
                    list.add(userHashResp1);
                    return list;
                })
                .thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });
    }

    @Test
    public void getUserHashByMd5() {
        UserHashResp userHashByMd5 = customerCenterDelegator.getUserHashByMd5("123", "", "");
        Assert.assertEquals("222",userHashByMd5.getUid());
        userHashByMd5 = customerCenterDelegator.getUserHashByMd5("123", "", "");
        Assert.assertNull(userHashByMd5);
        userHashByMd5 = customerCenterDelegator.getUserHashByMd5("", "", "");
        Assert.assertNull(userHashByMd5);
    }
}