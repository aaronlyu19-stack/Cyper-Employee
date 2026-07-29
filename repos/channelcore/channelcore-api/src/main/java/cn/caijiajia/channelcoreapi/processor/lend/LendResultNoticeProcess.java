package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelPartnerConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiChannelAttributeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendResultNoticeSendBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.feature.IFeatureQueryDelegator;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendNoticeService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 借款结果通知处理
 *
 * @author liuchenglong
 * @date 2025-04-17 09:46
 */
@Slf4j
@Service
public class LendResultNoticeProcess extends BaseLendSubmitProcess {

    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private LendSubmitService lendSubmitService;
    @Autowired
    private LendNoticeService lendNoticeService;

    @Autowired
    private QueryCardService queryCardService;
    @Autowired
    private ChannelConfigService channelConfigService;


    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        loadIfAbsent(lendSubmitContext);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        LendResultNoticeProcess proxy = (LendResultNoticeProcess) AopContext.currentProxy();
        return proxy.lendResultNotice(lendSubmitBO, lendSubmitContext.getLendConfig());
    }

    /**
     * 借款结果通知
     *
     * @param lendSubmitBO 借款提交对象
     * @param lendConfig   借款配置
     * @return ProcessResult
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_NOTIFY)
    public ProcessResult lendResultNotice(@TrackingParam(method = "fillTrackingByLendSubmitBO")LendSubmitBO lendSubmitBO,
                                          LendConfig lendConfig) {
        // 推送借款结果：非终态的结果不推送；未配置借款结果回调的，不推送；已经推送过的，不再推送
    	if (!isTerminalStatus(lendSubmitBO)
                || StringUtils.isBlank(lendConfig.getLendResultNotify())
                || Indicator.isTrue(lendSubmitBO.getLendResultNotice())) {
            log.info("无需执行借款结果通知，lendSerial:{},lendStatus:{},lendResultNotice:{},lendResultNotify:{}",
                    lendSubmitBO.getLendSerial(), lendSubmitBO.getLendStatus(),
                    lendSubmitBO.getLendResultNotice(), lendConfig.getLendResultNotify());
            return createSuccessProcessResult();
        }
        LendRecord lendRecord = lendRecordService.getLendRecord(lendSubmitBO.getLendSerial());
        // 推送借款结果
        LendResultNoticeSendBO lendResultNoticeSendBO = LendMapping.INSTANCE.convertToLendResultNoticeSendBO(lendSubmitBO);
        lendResultNoticeSendBO.setUpdatedAt(lendRecord.getUpdatedAt());
        if (Objects.equals(lendSubmitBO.getLendStatus(), LendStatus.SUCCESS)) {
            // 设置首付贷标识
            final LendRecord firstLendRecord = lendRecordService.queryFirstByChannelAndUid(lendSubmitBO.getChannel(), lendSubmitBO.getUid());
            String bankName = queryCardService.getBankName(lendRecord.getBank(), lendRecord.getAssetId());
            lendResultNoticeSendBO.setBankName(bankName);
            lendResultNoticeSendBO.setFirstLoan(firstLendRecord != null && firstLendRecord.getChannelLendSerial().equals(lendSubmitBO.getChannelLendSerial()) ? Indicator.Y : Indicator.N);
            // 非账务回灌模式
            if (!(LendSubmitBusinessType.LOAN_PLAN_PULLED == lendSubmitBO.getLendSubmitBusinessType())) {
                // 获取年化利率
                StageOrderBO stageOrderBO = lendSubmitService.queryStageOrder(lendSubmitBO.getUid(), lendSubmitBO.getOrderNo());
                Optional.ofNullable(stageOrderBO).map(StageOrderBO::getInterestRate).ifPresent(lendResultNoticeSendBO::setInterestRate);
                Optional.ofNullable(stageOrderBO).map(StageOrderBO::getAnnualFeeRate).ifPresent(lendResultNoticeSendBO::setAnnualFeeRate);
            }
        }
        BaseChannelGwResult baseChannelGwResult = lendNoticeService.lendResultNotice(lendConfig.getLendResultNotify(), lendResultNoticeSendBO);
        if (baseChannelGwResult != null && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus())) {
            lendSubmitBO.setLendResultNotice(Indicator.Y);
            lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("借款结果推送未成功，等待重试");
    }





    /**
     * 账务回灌模式下审核状态为终态
     * 
     * @param lendSubmitBO
     * @return
     */
    private boolean isTerminalStatus (LendSubmitBO lendSubmitBO) {
    	return LendSubmitBusinessType.LOAN_PLAN_PULLED == lendSubmitBO.getLendSubmitBusinessType()?
    			AuditStatus.isTerminalStatus(lendSubmitBO.getAuditStatus())
    			:LendStatus.isTerminalStatus(lendSubmitBO.getLendStatus());
    }
    
    @Override
    protected boolean retryOnException(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext, Exception exception) {
        return true;
    }

    @Override
    public String getName() {
        return "借款结果通知";
    }
}
