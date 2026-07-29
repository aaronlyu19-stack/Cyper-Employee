package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.card.CardFeignClient;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

/**
 * 获取用户绑定的信用卡信息
 */
@Slf4j
@Component
public class UserCreditCardNoObtainProcess extends AutoNameProcess<LendTransBo> {


    @Autowired
    private CardFeignClient cardFeignClient;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo requestParam) {

        CardType[] cardTypes = new CardType[]{CardType.CREDIT};
        CardsWrapper cards = cardFeignClient.getCards(requestParam.getUid(), cardTypes);
        if (!CollectionUtils.isEmpty(cards.getCards())) {
            requestParam.getDataJson().fluentPut("creditCard", cards.getCards().get(0));
        }

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
