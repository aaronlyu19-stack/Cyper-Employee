package cn.caijiajia.hbloandeal.service.card.query;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CardV2QueryFromDebitSignCard implements ICardQueryNode {

    @Autowired
    private SignCardProcessor signCardProcessor;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception {

        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        resultBo.setNodeName("cardV2QueryFromDebitSignCard");
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        UserCardListVo userCardListVo = resultBo.getUserCardListVo();
        if (userCardListVo == null || CollectionUtils.isEmpty(userCardListVo.getDebitCardList())) {
            return resultBo;
        }
        if (notCertification(cardQueryBo.getUid())) {
            return resultBo;
        }
        List<String> cardNoList = userCardListVo.getDebitCardList().stream().map(HbDebitCard::getCardNo).collect(Collectors.toList());
        // 查询卡协议支付状态，判断是否需要引导重新签约
        Map<String, Boolean> signCardMap = signCardProcessor.process(cardQueryBo.getUid(), cardNoList);
        for (HbDebitCard hbDebitCard : userCardListVo.getDebitCardList()) {
            if (MapUtils.isNotEmpty(signCardMap)
                    && signCardMap.containsKey(hbDebitCard.getCardNo())) {
                if (signCardMap.get(hbDebitCard.getCardNo())) {
                    hbDebitCard.setSignCardJumpUrl(configs.getResignFlowExecuteParamBo().getResignUrl());
                }
                boolean needSignCard = signCardMap.get(hbDebitCard.getCardNo());
                hbDebitCard.setNeedSignCard(needSignCard);
                if (needSignCard) {
                    hbDebitCard.setCornerMarkDesc(configs.getCardListShowInfoConf().getNeedSignCard().getDesc());
                    hbDebitCard.setCornerMarkStyle(configs.getCardListShowInfoConf().getNeedSignCard().getStyle());
                }
            } else {
                hbDebitCard.setNeedSignCard(false);
            }
        }
        // 卡排序，待签约的排前面
        try {
            List<HbDebitCard> debitCardList = userCardListVo.getDebitCardList().stream().sorted(Comparator.comparing(HbDebitCard::getNeedSignCard).reversed()).collect(Collectors.toList());
            resultBo.getUserCardListVo().setDebitCardList(debitCardList);
            return resultBo;
        } catch (Exception e) {
            log.warn("卡列表排序-待签约卡排序异常,{}", JSON.toJSONString(cardQueryBo), e);
            return resultBo;
        }
    }

    /**
     * 未实名用户走旧的动码发送接口
     *
     * @param uid
     * @return
     */
    private boolean notCertification(String uid) {
        if (StringUtils.isBlank(uid)) {
            return true;
        }
        // 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(uid);
        if (userRealInfo == null || !uid.equals(userRealInfo.getUid())) {
            return true;
        }
        return false;
    }
}
