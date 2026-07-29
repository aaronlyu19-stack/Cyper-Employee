package cn.caijiajia.channelcore.test.handler.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.credit.QueryCreditHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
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
 * @since 2020-11-06 11:45:38
 */
@Ignore
public class QueryCreditTest extends PowerMockBaseTest {
    @InjectMocks
    private QueryCreditHandlerService queryCreditHandlerService;

    @Mock
    private ICreditQueryService iCreditQueryService;
    @Mock
    private UserApplyLocalService userApplyLocalService;
    @Test
    public void handle() throws Exception {
        when(iCreditQueryService, "getUserApply" ,any(),any()).thenReturn(new UserApply());
        when(iCreditQueryService, "creditQuery" ,any(),any()).thenReturn(new QueryCreditResponse());
        when(iCreditQueryService, "getUserApplyPass" ,any(),any()).thenReturn(new UserApply());
        when(userApplyLocalService, "getUserApply" ,any(),any(),any()).thenReturn(new UserApply());
        when(userApplyLocalService, "getUserApply" ,any(),any()).thenReturn(new UserApply());
        when(userApplyLocalService, "insert" ,any()).thenReturn(1);
        when(userApplyLocalService, "insertSelective" ,any()).thenReturn(1);
        when(userApplyLocalService, "selectByPrimaryKey" ,any()).thenReturn(new Object());
        when(userApplyLocalService, "updateByPrimaryKeySelective" ,any()).thenReturn(1);
        when(userApplyLocalService, "updateByPrimaryKey" ,any()).thenReturn(1);
        queryCreditHandlerService.handle(new QueryCreditRequest());
    }
}

