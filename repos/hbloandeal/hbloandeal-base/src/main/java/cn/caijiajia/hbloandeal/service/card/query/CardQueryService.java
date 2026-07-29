package cn.caijiajia.hbloandeal.service.card.query;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午11:59 2018/2/2
 * @Description:
 */
@Slf4j
@Service
public class CardQueryService implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    public CardQueryResultBo queryCard(CardQueryBo cardQueryBo, String key) throws Exception {
        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setBank(cardQueryBo.getBank());
        resultBo.setAssetId(cardQueryBo.getAssetId());

        List<String> serviceList = CardOperateConstants.queryCardQueryService(key);
        if (CollectionUtils.isEmpty(serviceList)) {
            throw new CjjClientException(CardOperateConstants.NOT_CONFIGURED_SERVICE_ERROR, CardOperateConstants.NOT_CONFIGURED_SERVICE_MSG);
        }

        for (String serviceImpl : serviceList) {
            ICardQueryNode cardQueryNode = applicationContext.getBean(serviceImpl,ICardQueryNode.class);
            CardQueryResultBo response = cardQueryNode.queryCardList(cardQueryBo);
            if (CardBindStatusEnum.FAILED.equals(response.getStatus())) {
                break;
            }
        }

        return cardQueryBo.getResultBo();
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
