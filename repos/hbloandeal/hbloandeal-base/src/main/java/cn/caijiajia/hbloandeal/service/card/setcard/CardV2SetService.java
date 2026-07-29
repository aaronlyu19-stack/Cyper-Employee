package cn.caijiajia.hbloandeal.service.card.setcard;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2SetResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:10 2018/3/22
 * @Description:
 */
@Slf4j
@Service
public class CardV2SetService implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Autowired
    private CardManageService cardManageService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 设置卡流程
     *
     * @param cardSetReq
     * @param key
     * @return
     * @throws Exception
     */
    public CardV2SetResultBo setCard(CardV2SetCardReq cardSetReq, String key) throws Exception {
        CardV2SetResultBo resultBo = null;
        List<String> serviceList = CardOperateConstants.queryCardV2SetService(key);
        if (CollectionUtils.isEmpty(serviceList)) {
            throw new CjjClientException(CardOperateConstants.NOT_CONFIGURED_SERVICE_ERROR,CardOperateConstants.NOT_CONFIGURED_SERVICE_MSG);
        }

        for (String nodeName : serviceList) {
            ICardV2SetNode cardSetNode = applicationContext.getBean(nodeName, ICardV2SetNode.class);
            resultBo = cardSetNode.setCard(cardSetReq);
            if (CardBindStatusEnum.FAILED.equals(resultBo.getStatus())) {
                break;
            }
        }

        return resultBo;
    }

    /**
     * 设置卡通用逻辑
     *
     * @param setCardReq
     * @param nodeName
     * @return
     * @throws Exception
     */
    public CardV2SetResultBo setCardCommon(CardV2SetCardReq setCardReq, String nodeName) throws Exception {
        CardV2SetResultBo resultBo = new CardV2SetResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName(nodeName);

        try {
            String uid = StringUtils.isNotBlank(setCardReq.getUid()) ? setCardReq.getUid() : ParameterThreadLocal.getUid();
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, setCardReq.getCardId());
            if (cardWrapper == null || cardWrapper.getCard() == null) {
                throw new CjjClientException(CardOperateConstants.CARD_NOT_FIND_ERROR_CODE, CardOperateConstants.CARD_NOT_FIND_ERROR_MSG);
            }

        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
