package cn.caijiajia.channelcore.openapi.handle.ksqb;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCardRequest;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 14:19
 */
@Ignore
public class KsqbQueryCardHandlerTest {

    @InjectMocks
    private KsqbQueryCardHandler ksqbQueryCardHandler;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    private ICardBasicService cardBasicService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    return  new UserApply();
                });

        Mockito.when(userInfoWrapMapper.queryByCuidAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    return  new UserInfo();
                });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    return  new BindCard();
                });
    }

    @Test
    public void handle() {
        KsqbQueryCardRequest ksqbQueryCardRequest = new KsqbQueryCardRequest();
        ksqbQueryCardHandler.handle(ksqbQueryCardRequest);
    }
}