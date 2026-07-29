package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.repository.master.TCardFeatureMapper;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/14 15:26
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CardFeatureServiceImplTest {

    @InjectMocks
    private CardFeatureServiceImpl cardFeatureService;
    @Mock
    private TCardFeatureMapper cardFeatureMapper;
    @Mock
    private ModelMapper modelMapper;

    @Test
    public void jTest(){
//        Mockito.when(cardFeatureMapper.insertSelective(Mockito.any())).thenReturn(1);
//        cardFeatureService.insert(CardFeature.builder().cardId("22222").build());

        Mockito.when(cardFeatureMapper.selectByExample(Mockito.any())).thenReturn(Lists.newArrayList());
        List<String> cardIdList = Arrays.asList("A", "B", "C");
        cardFeatureService.getByCardIdListAndFeatureKey(cardIdList,"featureKey",true);
        cardFeatureService.getByCardIdAndFeatureKey(cardIdList.get(0),"featureKey",null);
        cardFeatureService.getByCardIdAndFeatureKeyList(cardIdList.get(0), Lists.newArrayList("featureKey"),null);

        cardFeatureService.deleteById(1L);

        Mockito.when(cardFeatureMapper.updateByExampleSelective(Mockito.any(),Mockito.any())).thenReturn(1);
//        cardFeatureService.bindDefaultCard(Lists.newArrayList(CardFeature.builder().build()),Lists.newArrayList(CardFeature.builder().build()));

        cardFeatureService.getByUidAndFeatureKey("uid","featureKey",false);
        cardFeatureService.getByUidAndFeatureKeyList("uid",Lists.newArrayList("featureKey"),false);
        cardFeatureService.updById(CardFeature.builder().id(1L).build());
    }
}
