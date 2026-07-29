package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.bindcard.BindCardContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款流程中绑卡
 *
 * @author: wuqingwu
 * @create: 2025/02/17 16:23
 */
@Service
public class RepayBindCardProcess extends BaseRepaySubmitProcess {


    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        BindCardBO repayCardBo = bizData.getRepayCardBo();
        final RepayConfig repayConfig = bizData.getRepayConfig();
        RepayBindCardProcess proxy = (RepayBindCardProcess) AopContext.currentProxy();
        return proxy.repayBindCard(repaySubmitBO, repayCardBo, repayConfig);

    }

    /**
     * 还款二次绑卡-发码
     *
     * @param repaySubmitBO 还款请求
     * @param cardBO        还款卡
     * @param repayConfig   还款配置
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_CARD_BIND)
    public ProcessResult repayBindCard(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, BindCardBO cardBO, RepayConfig repayConfig) {
        if (cardBO != null && Indicator.isTrue(cardBO.getCardDataSync())) {
            // 绑卡协议同步场景，不需要二次绑卡
            return createSuccessProcessResult();
        }
        Indicator repayBindCardImmediately = repayConfig.getRepayBindCardImmediately();
        if (!Indicator.isTrue(repayBindCardImmediately)) {
            // 不支持还款流程发送短信
            return createSuccessProcessResult();
        }
        ValidateUtil.checkArgument(cardBO != null, "还款绑卡数据不能为空");
        LendRecord lendRecord = lendRecordService.queryByChannelLoanIdAndChannel(repaySubmitBO.getChannelLoanId(), repaySubmitBO.getChannel());
        BindCardBO repayCardBo = cardBO
                .setChannelBindCardSerial(repaySubmitBO.getRepaySerial())
                .setBindScene(BindCardScene.REPAY)
                .setAssetBank(repaySubmitBO.getAssetBank())
                .setChannelLendSerial(lendRecord.getChannelLendSerial())
                .setCuid(repaySubmitBO.getCuid())
                .setUid(repaySubmitBO.getUid());
        if (repayCardBo.getCardType() == null) {
            repayCardBo.setCardType(CardTypeEnum.DEBIT);
        }
        // 构建业务流上下文
        BindCardContext bindCardContext = new BindCardContext();
        bindCardContext.setBindCardBO(repayCardBo);
        bindCardContext.setChannel(repayCardBo.getChannel());
        bindCardContext.setChannelBindCardSerial(repayCardBo.getChannelBindCardSerial());
        String bindCardFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.BIND_CARD.getMethod());
        // 创建业务流
        bizFlowService.runBizFlowV5(bindCardFlowKey, repaySubmitBO.getRepaySerial(), bindCardContext, null);
        if (BindCardStatus.S.equals(repayCardBo.getBindStatus())) {
            //发码成功，等待验证
            final RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repaySubmitBO.getExtendInfo(), new RepayExtendInfo());
            extendInfo.setTransSerial(repayCardBo.getTransSerial());
            extendInfo.setChannelBindCardSerial(repayCardBo.getChannelBindCardSerial());
            extendInfo.setBankCardNo(repayCardBo.getBankCardNo());
            extendInfo.setMobile(repayCardBo.getMobile());
            extendInfo.setUserName(repayCardBo.getUserName());
            extendInfo.setIdentificationNo(repayCardBo.getIdentificationNo());
            repaySubmitBO.setExtendInfo(extendInfo);
            repaySubmitService.repayUpdate(repaySubmitBO);
            return createSuccessProcessResult();
        }
        throw new ApiBizException(ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
    }

    @Override
    public String getName() {
        return "还款绑卡";
    }
}
