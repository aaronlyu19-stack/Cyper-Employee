package cn.caijiajia.hbloandeal.service.card.setcard;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardV2SetResultBo;
import cn.caijiajia.hbloandeal.bo.card.SignCardConf;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.VCodeService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.constant.VCodeChannelEnum;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * Created by luzhenyu on 2018/04/17
 */
@Slf4j
@Service
public class CardV2SetThirdPartyVCodeNode implements ICardV2SetNode {

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private VCodeService vCodeService;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardV2SetResultBo setCard(CardV2SetCardReq setCardReq) throws Exception {
        CardV2SetResultBo resultBo = new CardV2SetResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2SetThirdPartyVCodeNode");
        String uid = ParameterThreadLocal.getUid();
        String bank = StringUtil.isNullOrEmpty(setCardReq.getBank()) ? BankEnum.SELF.name() : setCardReq.getBank();

        //只有走 DOCKING 渠道需要第三方验卡
        if (!VCodeChannelEnum.DOCKING.equals(setCardReq.getChannel())) {
            if (StringUtils.isBlank(setCardReq.getVcode())) {
                return resultBo;
            }
            // 兼容协议支付新逻辑，协议支付会跳转该旧方法
            List<SignCardConf.VCodeChannel> channelList = configs.getSignCardConf().getSetDefaultCard();
            for (SignCardConf.VCodeChannel vCodeChannel : channelList) {
                if (vCodeChannel.getChannel() == VCodeChannelEnum.DOCKING) {
                    List<String> bankList = vCodeChannel.getSupportBanks();
                    if (!CollectionUtils.isEmpty(bankList)) {
                        if (!bankList.contains(bank) && !bankList.contains(setCardReq.getAssetId())) {
                            return resultBo;
                        }
                    }
                }
            }
        }
        // 客户中心sdk迁移
        CardVo card = customerSdk.getCard(uid, setCardReq.getCardId()).getCard();
        if (card != null && card.getCardType() == CardType.CREDIT) {
            return resultBo;
        }
        try {
            //todo:调用第三方验卡接口
            ValidVCodeReq validVCodeReq = ValidVCodeReq.builder().bank(bank)
                    .assetId(setCardReq.getAssetId())
                    .token(setCardReq.getSeqNo())
                    .vCode(setCardReq.getVcode())
                    .vCodeMobile(card.getMobile())
                    .scene(SignCardSceneEnum.SET_DEFAULT_CARD)
                    .uid(uid)
                    .idNo(card.getCertificateNo())
                    .uName(card.getUname())
                    .cardNo(card.getCardNo())
                    .cardBank(card.getBankName())
                    .cardMobile(card.getMobile())
                    .cardType(card.getCardType().name())
                    .build();
            vCodeService.verifyVCode(validVCodeReq);
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }
}
