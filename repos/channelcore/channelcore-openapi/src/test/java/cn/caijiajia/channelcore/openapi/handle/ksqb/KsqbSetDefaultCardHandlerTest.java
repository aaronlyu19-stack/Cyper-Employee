package cn.caijiajia.channelcore.openapi.handle.ksqb;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbSetDefaultCardRequest;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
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
 * @date 2024/5/16 14:25
 */
@Ignore
public class KsqbSetDefaultCardHandlerTest {

    @InjectMocks
    private KsqbSetDefaultCardHandler ksqbSetDefaultCardHandler;
    @Mock
    private IBindCardService bindCardService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ICardBasicService cardBasicService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    return  new UserApply();
                });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setSignStatus("Y");
                    return bindCard;
                });
    }

    @Test
    public void handle() {
        KsqbSetDefaultCardRequest ksqbSetDefaultCardRequest = new KsqbSetDefaultCardRequest();
        ksqbSetDefaultCardHandler.handle(ksqbSetDefaultCardRequest);
    }
}