package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmUserInfoChangeRequest;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/3/13 10:25
 */
@Ignore
public class DxmUserInfoChangeHandlerTest {

    @InjectMocks
    private DxmUserInfoChangeHandler dxmUserInfoChangeHandler;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    return  new UserApply();
                });
    }

    @Test
    public void handle() {
        DxmUserInfoChangeRequest dxmUserInfoChangeRequest = new DxmUserInfoChangeRequest();
        dxmUserInfoChangeRequest.setCertValidStartDate("20100101");
        dxmUserInfoChangeRequest.setCertValidEndDate("20500101");
        dxmUserInfoChangeHandler.handle(dxmUserInfoChangeRequest);
    }
}