package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoClosedWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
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
 * @date 2024/9/29 17:02
 */
public class QueryCreditHandlerServiceTest {

    @InjectMocks
    private QueryCreditHandlerService queryCreditHandlerService;
    @Mock
    private ICreditQueryService creditQueryService;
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
    public void handle() {

        HttpReqContextLocal.creation();

        Mockito.when(userApplyLocalService.getUserApply(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetAccountExpireDate\":1713628800000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"DXM\",\"createdAt\":1711074903000,\"creditLimit\":10000000,\"cuid\":\"2440910875153348368\",\"firstBusType\":\"API_ASSET\",\"id\":40875,\"lawid\":\"d8903052-ec53-4c94-a1c6-35fd67735e9d\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"7154260960080588849\",\"status\":\"ACCEPTED\",\"uid\":\"21882634-48ea-414b-aefd-987dd13db113\",\"updatedAt\":1711074914000}";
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

        String request = "{\"applyNo\":\"7154260960080588849\",\"userId\":\"2440910875153348368\"}";


        Assertions.assertThrows(ServiceException.class, () -> queryCreditHandlerService.handle(JSON.parseObject(request, QueryCreditRequest.class)));
    }
}