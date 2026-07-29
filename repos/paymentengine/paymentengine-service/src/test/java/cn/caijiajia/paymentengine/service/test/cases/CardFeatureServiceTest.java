package cn.caijiajia.paymentengine.service.test.cases;

import cn.caijiajia.paymentengine.repository.master.TCardFeatureMapper;
import cn.caijiajia.paymentengine.service.card.impl.CardFeatureServiceImpl;
import org.apache.commons.compress.utils.Lists;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/14 11:16
 */
public class CardFeatureServiceTest {
    private CardFeatureServiceImpl cardFeatureService = new CardFeatureServiceImpl();

//    @Test
//    public void getByCardIdAndFeatureKey(){
//        TCardFeatureMapper cardFeatureMapper = Mockito.mock(TCardFeatureMapper.class);
//        Mockito.when(cardFeatureMapper.selectByExample(Mockito.any())).thenReturn(Lists.newArrayList());
//        cardFeatureService.setCardFeatureMapper(cardFeatureMapper);
//        List<String> cardIdList = Arrays.asList("A", "B", "C");
//        cardFeatureService.getByCardIdListAndFeatureKey(cardIdList,"featureKey",true);
//        cardFeatureService.getByCardIdAndFeatureKey(cardIdList.get(0),"featureKey",null);
//    }

}
