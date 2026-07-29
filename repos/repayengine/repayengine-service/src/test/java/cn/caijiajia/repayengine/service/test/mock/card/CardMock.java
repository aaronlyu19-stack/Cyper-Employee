package cn.caijiajia.repayengine.service.test.mock.card;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;
import cn.caijiajia.repayengine.service.test.utils.UserUtil;
import org.apache.commons.lang3.StringUtils;
import org.mockito.Mockito;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class CardMock {


    public static void stab(CardFeignClient cardFeignClient) {
        Mockito.when(cardFeignClient.getCard(Mockito.any())).thenAnswer(mock -> {
            String cardId = mock.getArgument(0).toString();
            CardVo cardVo = new CardVo();
            try {
                TestUserInfo userInfo = UserUtil.getUserByCard(cardId);
                cardVo.setCardId(userInfo.getCardId());
                cardVo.setCardNo(userInfo.getCardNo());
                cardVo.setBankName(userInfo.getBankName());
            } catch (CjjServerException | CjjClientException ce) {
                cardVo.setCardId(cardId);
                cardVo.setCardNo("622222_xxxx_xxxx_xx");
                cardVo.setBankName("银行名称");
            }
            return CardWrapper.builder()
                    .card(cardVo)
                    .build();
        });
    }

    public static void stab(CardUserFeignClient cardUserFeignClient) {
        Mockito.when(cardUserFeignClient.getUserInfoByUid(Mockito.any())).thenAnswer(mock -> {
            String uid = mock.getArgument(0).toString();
            TestUserInfo userInfo = UserUtil.getUserByUid(uid);
            if (!StringUtils.equals(userInfo.getUid(), uid)) {
                throw new CjjServerException();
            }
            UserRealInfo info = new UserRealInfo();
            info.setUid(userInfo.getUid());
            info.setCertificateNo(userInfo.getIdNo());
            return info;
        });

    }
}
