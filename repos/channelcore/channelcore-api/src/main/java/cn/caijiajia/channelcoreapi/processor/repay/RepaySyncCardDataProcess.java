package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.ContractBO;
import cn.caijiajia.channelcoreapi.domain.card.SyncCardDataBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.service.card.SyncCardAgreementNoService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 卡信息同步
 *
 * @author wuqingwu
 * @create 2025/02/18 19:43
 */
@Service
public class RepaySyncCardDataProcess extends BaseRepaySubmitProcess {

    @Autowired
    private SyncCardAgreementNoService syncCardAgreementNoService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        BindCardBO repayCardBo = bizData.getRepayCardBo();
        if (repayCardBo != null && Indicator.isTrue(repayCardBo.getCardDataSync())) {
            RepaySyncCardDataProcess proxy = (RepaySyncCardDataProcess) AopContext.currentProxy();
            proxy.cardDataSync(repaySubmitBO, repayCardBo);
        }
        return createSuccessProcessResult();
    }

    /**
     * 卡信息同步
     *
     * @param repaySubmitBO 还款请求
     * @param repayCardBo   还款卡
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_CARD_BIND_SYNC)
    public void cardDataSync(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, BindCardBO repayCardBo) {
        SyncCardDataBO syncCardDataBO = new SyncCardDataBO()
                .setCardNo(repaySubmitBO.getBankCardNo())
                .setMobile(repayCardBo.getMobile())
                .setIdentificationNo(repayCardBo.getIdentificationNo())
                .setBizSerial(repaySubmitBO.getRepaySerial())
                .setChannel(repaySubmitBO.getChannel())
                .setUid(repaySubmitBO.getUid())
                .setUserName(repayCardBo.getUserName())
                .setCardType(repayCardBo.getCardType());
        if (StringUtils.isNotBlank(repayCardBo.getContractNo())) {
            syncCardDataBO.setContractBoList(Lists.newArrayList(new ContractBO()
                            .setContractNo(repayCardBo.getContractNo())
                            .setMerchId(repayCardBo.getMerchId())
                            .setThirdPartyChannel(repayCardBo.getPayChannel())
                            .setShareFund(repaySubmitBO.getChannel())))
                    .setCardType(repayCardBo.getCardType());
        }
        String cardId = syncCardAgreementNoService.syncCardData(syncCardDataBO);
        ValidateUtil.checkArgument(StringUtils.isNotBlank(cardId), ResponseEnum.SYNC_BIND_CARD_ERROR);
    }

    @Override
    public String getName() {
        return "还款卡信息同步";
    }
}
