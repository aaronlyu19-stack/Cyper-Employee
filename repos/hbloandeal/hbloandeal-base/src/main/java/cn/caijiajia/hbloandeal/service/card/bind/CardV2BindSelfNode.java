package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.resp.feign.UserInfoResp;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午6:33 2018/3/20
 * @Description: 申请后必须绑定自己的卡
 */
@Slf4j
@Service
public class CardV2BindSelfNode implements ICardV2BindNode {

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2BindResultBo");

        UserInfoResp userInfo = applyCollectorFeignClient.getUserInfo(ParameterThreadLocal.getUid());
        if(userInfo != null && StringUtils.isNotBlank(userInfo.getIdentificationNo()) && !userInfo.getIdentificationNo().equals(cardV2BindReq.getIdNo())){
            resultBo.setStatus(CardBindStatusEnum.FAILED);
            resultBo.setMessage(CardOperateConstants.NOT_SELF_MSG);
        }

        return resultBo;
    }
}
