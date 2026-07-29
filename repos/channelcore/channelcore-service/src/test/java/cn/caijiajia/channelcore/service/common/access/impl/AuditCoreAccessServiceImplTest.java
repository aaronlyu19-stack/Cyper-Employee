package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2025/1/13 16:21
 */
public class AuditCoreAccessServiceImplTest {

    @InjectMocks
    private AuditCoreAccessServiceImpl auditCoreAccessService;

    @Mock
    private CustomerCenterGrayService customerCenterGrayService;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;


    @Mock
    private ConfigsUtil configsUtil;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(customerCenterGrayService.queryCustomerInfoList(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<CustomerInfoRes> customerInfoRes = Lists.newArrayList();
                    customerInfoRes.add(CustomerInfoRes.builder().status("CLOSED").uid("111").build());
                    customerInfoRes.add(CustomerInfoRes.builder().status("ACTIVE").uid("111").build());
                    return customerInfoRes;
                });
    }

    @Test
    public void argumentAssignment() {
        auditCoreAccessService.argumentAssignment(new AccessInBo(),"123");
    }
}