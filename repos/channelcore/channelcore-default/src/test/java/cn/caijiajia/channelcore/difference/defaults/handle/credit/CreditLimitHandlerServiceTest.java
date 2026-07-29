package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoClosedWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/9/29 16:43
 */
public class CreditLimitHandlerServiceTest {

    @InjectMocks
    private CreditLimitHandlerService creditLimitHandlerService;
    @Mock
    private UserApplyLocalService userApplyLocalService;
    @Mock
    private UserInfoClosedWrapMapper userInfoClosedWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
        HttpReqContextLocal.creation();

        Mockito.when(userApplyLocalService.getUserApply(Mockito.any(), Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetAccountExpireDate\":1729699200000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"DXM\",\"createdAt\":1727091182000,\"creditLimit\":10000000,\"cuid\":\"2575716552648153764\",\"firstBusType\":\"API_ASSET\",\"id\":41461,\"lawid\":\"10a592ab-ed52-406b-a1ff-ec6a79fa4869\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"7193709238374651664\",\"status\":\"ACCEPTED\",\"uid\":\"acaa455c-bfe5-46f4-b3d2-05fcaf37a38a\",\"updatedAt\":1727142733000}";
                    return JSON.parseObject(result, UserApply.class);
                });

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        Mockito.when(userInfoClosedWrapMapper.queryByUidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"DXM\",\"closedAt\":1727596404000,\"createdAt\":1727091168000,\"cuid\":\"2575716552648153764\",\"defaultLendCard\":\"6226090994998980\",\"defaultRepayCard\":\"6226090994998980\",\"id\":1,\"md5\":\"f00b9fc7c265ddbc14a215420fdaff3d\",\"mobile\":\"15869038862\",\"name\":\"还呗二\",\"uid\":\"acaa455c-bfe5-46f4-b3d2-05fcaf37a38a\",\"updatedAt\":1727143627000}";
                    return JSON.parseObject(result, UserInfoClosed.class);
                });

        String request = "{\"applyNo\":\"7193709238374651664\",\"userId\":\"2575716552648153764\"}";

        Assertions.assertThrows(ServiceException.class, () -> creditLimitHandlerService.verifyParameter(JSON.parseObject(request, CreditLimitRequest.class)));

    }
}