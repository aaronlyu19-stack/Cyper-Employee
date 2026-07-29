package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.VCodeService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:17 2018/3/20
 * @Description:
 */
@Slf4j
@Service
public class CardV2BindVerifyVCodeNode implements ICardV2BindNode {

    @Autowired
    private VCodeService vCodeService;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2BindResultBo");

        if (CardType.DEBIT.name().equals(cardV2BindReq.getCardType())) {
            try {
                // 客户中心sdk迁移
                CardBinVo cardBinVo = customerSdk.getCardBin(cardV2BindReq.getCardNo(), CardType.DEBIT, null);
                String bank = cardV2BindReq.getInstitute();
                if (!StringUtil.isNotEmpty(bank)) {
                    bank = cardV2BindReq.getBank();
                    if (!StringUtil.isNotEmpty(bank)) {
                        bank = mappingBank(cardV2BindReq.getAssetId());
                    }
                }
                ValidVCodeReq validVCodeReq = ValidVCodeReq.builder()
                        .vCode(cardV2BindReq.getVcode())
                        .vCodeMobile(cardV2BindReq.getMobile())
                        .assetId(cardV2BindReq.getAssetId())
                        .bank(bank)
                        .cardBank(cardBinVo.getBankName())
                        .cardMobile(cardV2BindReq.getMobile())
                        .cardNo(cardV2BindReq.getCardNo())
                        .cardType(CardType.DEBIT.name())
                        .idNo(cardV2BindReq.getIdNo())
                        .uName(cardV2BindReq.getName())
                        .token(cardV2BindReq.getSeqNo())
                        .uid(ParameterThreadLocal.getUid())
                        .scene(SignCardSceneEnum.BIND_CARD)
                        .build();
                vCodeService.verifyVCode(validVCodeReq);
            } catch (Exception e) {
                log.info("绑卡校验动码失败：" + cardV2BindReq.toString());
                cardManageService.doException(e, resultBo);
            }
        }

        return resultBo;
    }
    private String mappingBank(String result) {
        String bank = null;
        if (configs.getMappingBank() != null) {
            bank = configs.getMappingBank().get(result);
        }
        return bank;
    }
}
