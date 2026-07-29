package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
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
 * @Author: Panyuanan
 * @Date: Created in 上午10:43 2018/3/20
 * @Description:
 */
@Slf4j
@Service
public class CardV2BindService implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = null;
        List<String> serviceList = CardOperateConstants.queryCardV2BindService(cardV2BindReq.getKey());
        if (CollectionUtils.isEmpty(serviceList)) {
            throw new CjjClientException(CardOperateConstants.NOT_CONFIGURED_SERVICE_ERROR,CardOperateConstants.NOT_CONFIGURED_SERVICE_MSG);
        }

        for (String serviceName : serviceList) {
            ICardV2BindNode cardV2BindNode = applicationContext.getBean(serviceName, ICardV2BindNode.class);
            resultBo = cardV2BindNode.bindCard(cardV2BindReq);
            if (CardBindStatusEnum.FAILED.equals(resultBo.getStatus())) {
                break;
            }
        }

        return resultBo;
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
