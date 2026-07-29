package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.ProductBaseFeignClient;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.CardType;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import cn.caijiajia.productbase.common.resp.ValidVCodeResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:20 2018/4/19
 * @Description:
 */
@Slf4j
@Service
public class CardV2SignCardNode implements ICardV2BindNode {

    @Autowired
    private ProductBaseFeignClient productBaseFeignClient;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private Configs configs;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2SignCardNode");

        try {
            if(CardType.DEBIT.name().equals(cardV2BindReq.getCardType())){
                String bank = cardV2BindReq.getInstitute();
                if (!StringUtil.isNotEmpty(bank)) {
                    bank = cardV2BindReq.getBank();
                    if (!StringUtil.isNotEmpty(bank)) {
                        bank = mappingBank(cardV2BindReq.getAssetId());
                    }
                }
                cardV2BindReq.setInstitute(bank);
                ValidVCodeResp validVCodeResp = productBaseFeignClient.validVCodeAndBindCard(buildValidVCodeReq(cardV2BindReq));
                cardV2BindReq.setCardId(validVCodeResp.getCardId());
                if (!ValidVCodeResp.VCodeResultEnum.SUCCESS.equals(validVCodeResp.getStatus())) {
                    resultBo.setStatus(CardBindStatusEnum.FAILED);
                    resultBo.setMessage(validVCodeResp.getMessage());
                }
            }
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }

    /**
     * 构建验卡参数
     *
     * @param cardV2BindReq
     * @return
     */
    private ValidVCodeReq buildValidVCodeReq(CardV2BindReq cardV2BindReq) {
        ValidVCodeReq validVCodeReq = new ValidVCodeReq();
        validVCodeReq.setScene(SignCardSceneEnum.BIND_CARD);
        validVCodeReq.setToken(cardV2BindReq.getSeqNo());
        validVCodeReq.setVCode(cardV2BindReq.getVcode());
        validVCodeReq.setUid(cardV2BindReq.getUserInfo().getUid());
        validVCodeReq.setBank(cardV2BindReq.getInstitute());
        validVCodeReq.setAssetId(cardV2BindReq.getAssetId());
        validVCodeReq.setCardBank(cardV2BindReq.getCardBank());
        validVCodeReq.setCardId(cardV2BindReq.getCardId());
        validVCodeReq.setCardNo(cardV2BindReq.getCardNo());
        validVCodeReq.setCardType(cardV2BindReq.getCardType());
        validVCodeReq.setIdNo(cardV2BindReq.getIdNo());
        validVCodeReq.setUName(cardV2BindReq.getName());
        validVCodeReq.setVCodeMobile(cardV2BindReq.getMobile());
        validVCodeReq.setCardMobile(cardV2BindReq.getMobile());

        return validVCodeReq;
    }
    private String mappingBank(String result) {
        if (configs.getMappingBank() != null) {
            return configs.getMappingBank().get(result);
        }
        return null;
    }
}
