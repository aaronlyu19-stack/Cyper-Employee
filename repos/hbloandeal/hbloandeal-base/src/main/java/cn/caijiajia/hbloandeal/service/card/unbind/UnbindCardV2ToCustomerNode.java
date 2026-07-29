package cn.caijiajia.hbloandeal.service.card.unbind;

import cn.caijiajia.hbloandeal.bo.card.CardUnBindBo;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindResultBo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.defaultDebitCard.DefaultDebitCardService;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by chencheng on 2018/3/23.
 * 将用户的默认卡移除
 */
@Service
public class UnbindCardV2ToCustomerNode implements ICardUnBindV2Node{

    @Autowired
    private LoanCustomerFeignClientProxy loanFeignClient;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private DefaultDebitCardService defaultDebitCardService;

    @Override
    public CardUnBindResultBo unBindCard(CardUnBindBo unBindCardReq) throws Exception {

        CardUnBindResultBo resultBo = new CardUnBindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        try {
            CustomerResp customerResp = loanFeignClient.getCustomerByUid(unBindCardReq.getUid());
            if(customerResp != null){
                //查询该卡是否是还呗的默认卡
                DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo = DefaultDebitCardInfoQueryBo.builder()
                        .uid(unBindCardReq.getUid())
                        .build();
                DefaultDebitCardInfo defaultDebitCardInfo = defaultDebitCardService.queryDefaultDebitCard(defaultDebitCardInfoQueryBo);
                if(defaultDebitCardInfo != null && unBindCardReq.getCardNo().equals(defaultDebitCardInfo.getCardNo())){
                    loanFeignClient.removeDefaultDebitCard(unBindCardReq.getUid());
                }
            }
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }
}
