package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.processor.bindcard.BindCardContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 重新发送验证码
 *
 * @author liuchenglong
 * @date 2025-04-15 15:22
 */
@Service
public class ReSendVerifyCodeInTradeService {

    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepaySubmitService repaySubmitService;

    /**
     * 借款中绑卡重发验证码
     *
     * @param bindSerial 绑卡流水号
     * @param lendRecord 借款记录
     * @return 绑卡对象
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_CARD_BIND, respFunction = "fillTrackingByBindCardBO")
    public BindCardBO reSendVerifyCodeInLend(String bindSerial, @TrackingParam(method = "fillTrackingByLendRecord") LendRecord lendRecord) {
        String channel = lendRecord.getChannel();
        LendSubmitBO lendSubmitBO = JSON.parseObject(lendRecord.getLendInfo(), LendSubmitBO.class);
        lendSubmitBO.setChannelBindCardSerial(bindSerial);
        BindCardBO bindCardBO = LendMapping.INSTANCE.convertToBindCardBO(lendSubmitBO);
        BindCardContext bindCardContext = new BindCardContext();
        bindCardContext.setBindCardBO(bindCardBO);
        bindCardContext.setChannel(channel);
        bindCardContext.setChannelBindCardSerial(bindSerial);
        String bindCardFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.BIND_CARD.getMethod());
        // 创建业务流
        bizFlowService.runBizFlowV5(bindCardFlowKey, bindSerial, bindCardContext, null);
        if (BindCardStatus.S.equals(bindCardBO.getBindStatus())) {
            // 发码成功，等待验证
            lendSubmitBO.setTransSerial(bindCardBO.getTransSerial());
            lendRecordService.updateLendRecord(channel, lendRecord.getLendSerial(), lendSubmitBO);
        }
        return bindCardBO;
    }

    /**
     * 还款中绑卡重发验证码
     *
     * @param bindSerial    绑卡流水号
     * @param lendRecord    借款记录
     * @param repayRecordBO 还款记录
     * @return 绑卡对象
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_CARD_BIND, respFunction = "fillTrackingByBindCardBO")
    public BindCardBO reSendVerifyCodeInRepay(String bindSerial, @TrackingParam(method = "fillTrackingByRepayRecordBO") LendRecord lendRecord, RepayRecordBO repayRecordBO) {
        RepaySubmitBO repaySubmitBO = RepayMapping.INSTANCE.convertRepaySubmitBO(repayRecordBO);
        final RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repaySubmitBO.getExtendInfo(), new RepayExtendInfo());
        BindCardBO bindCardBO = new BindCardBO()
                .setChannelBindCardSerial(bindSerial)
                .setBindScene(BindCardScene.REPAY)
                .setAssetBank(lendRecord.getBank())
                .setChannelLendSerial(lendRecord.getChannelLendSerial())
                .setUserName(extendInfo.getUserName())
                .setIdentificationNo(extendInfo.getIdentificationNo())
                .setBankCardNo(extendInfo.getBankCardNo())
                .setMobile(extendInfo.getMobile())
                .setChannel(repayRecordBO.getChannel())
                .setCuid(repayRecordBO.getCuid())
                .setUid(repayRecordBO.getUid());
        if (bindCardBO.getCardType() == null) {
            bindCardBO.setCardType(CardTypeEnum.DEBIT);
        }
        // 校验绑卡参数
        ValidateUtil.validate(bindCardBO);
        BindCardContext bindCardContext = new BindCardContext();
        bindCardContext.setBindCardBO(bindCardBO);
        bindCardContext.setChannel(lendRecord.getChannel());
        bindCardContext.setChannelBindCardSerial(bindSerial);
        String bindCardFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.BIND_CARD.getMethod());
        // 创建业务流
        bizFlowService.runBizFlowV5(bindCardFlowKey, bindSerial, bindCardContext, null);
        if (BindCardStatus.S.equals(bindCardBO.getBindStatus())) {
            // 发码成功，等待验证
            extendInfo.setTransSerial(bindCardBO.getTransSerial());
            extendInfo.setChannelBindCardSerial(bindSerial);
            repaySubmitBO.setExtendInfo(extendInfo);
            repaySubmitService.repayUpdate(repaySubmitBO);
        }
        return bindCardBO;
    }
}
