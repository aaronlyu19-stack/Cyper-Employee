package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.ChannelConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.LoanInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.StagePlan;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.lend.ILendDelegator;
import cn.caijiajia.channelcoreapi.repository.LendTermSnapshotRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * <strong>融担借款服务</strong>
 *
 * @author wangtaotao
 * @date 2021/11/05
 */
@Service("apiLendTradeengineService")
public class LendTradeengineService {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private LendTermSnapshotRepository lendTermSnapshotRepository;



    /**
     * <strong>借款审核结果</strong>
     *
     * @param uid 用户id
     * @param bizSerial 业务流水
     * @return 借款审核结果
     */
    public LeLendResultBO lendAuditReult(String uid, String bizSerial) {
        ILendDelegator lendDelegator = delegatorFactory.getDelegator(ILendDelegator.class);
        return lendDelegator.getLendAuditResult(new LeLendResultQueryBO()
                .setBizSerial(bizSerial)
                .setUid(uid));
    }

    /**
     * <strong> 放款结果查询 </strong>
     *
     * @param lendSubmitBO 借款提交业务对象
     * @param lendConfig 渠道借款配置
     * @return 放款结果
     */
    public LendLoanedNotifyBO loanedResultPulled (LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        //调用外部渠道放款结果
        final LendLoanedResultPullGwResponse baseChannelGwResult = channelGwService.sendMsg(lendSubmitBO.getChannel()
                , lendConfig.getLoanedResultPulledUrl(), new LeLoanedResultPulledBO()
                        .setChannel(lendSubmitBO.getChannel())
                        .setChannelLendSerial(lendSubmitBO.getChannelLendSerial())
                        .setChannelLoanId(lendSubmitBO.getChannelLoanId())
                        .setLendSerial(lendSubmitBO.getLendSerial())
                        .setExtendInfo(BeanUtil.beanToMap(lendSubmitBO.getExtendInfo(), false, false)), LendLoanedResultPullGwResponse.class);
        ValidateUtil.checkArgument(baseChannelGwResult == null
                || ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus()), ResponseEnum.CALL_EXTERNAL_ERROR, "调用渠道放款结果接口异常");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(baseChannelGwResult.getLoanStatus()), ResponseEnum.CALL_EXTERNAL_ERROR, "调用渠道放款结果接口异常");
        return new LendLoanedNotifyBO()
                .setLoanStatus(baseChannelGwResult.getLoanStatus())
                .setDueEndDate(baseChannelGwResult.getDueDate())
                .setLendTime(baseChannelGwResult.getLendTime())
                .setChannel(lendSubmitBO.getChannel())
                .setChannelLoanId(baseChannelGwResult.getLoanNo())
                .setLendSerial(lendSubmitBO.getLendSerial())
                .setChannelLendSerial(baseChannelGwResult.getLendNo())
                ;
    }

    /**
     * <strong>渠道放款通知</strong>
     *
     * @param lendLoanedNotifyBO 渠道放款通知业务对象
     * @return 放款结果
     */
    public boolean lendLoanedNotify(LendLoanedNotifyBO lendLoanedNotifyBO) {
    	 if (TeLendStatus.LENDING.name().equals(lendLoanedNotifyBO.getLoanStatus())) {
       	     return Boolean.FALSE;
         }
    	 TeLendStatus teLendStatus = TeLendStatus.valueOf(lendLoanedNotifyBO.getLoanStatus());
    	 String channel = lendLoanedNotifyBO.getChannel();
         String channelLendSerial = lendLoanedNotifyBO.getChannelLendSerial();
         String channelLoanId = lendLoanedNotifyBO.getChannelLoanId();
         ValidateUtil.checkArgument(!StringUtils.isAllBlank(channelLendSerial, channelLoanId), "渠道订单号和渠道借款流水号不能同时为空");
         if (TeLendStatus.LEND_SUCCESS.name().equals(lendLoanedNotifyBO.getLoanStatus())) {
             ValidateUtil.checkArgument(lendLoanedNotifyBO.getLendTime() != null, "放款成功时间不能为空");
         }
         LendRecord lendRecordBO = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);
         ValidateUtil.checkArgument(lendRecordBO != null, ResponseEnum.LEND_RECORD_NOT_EXIST);
         LendSubmitBO lendSubmitBO = Optional.ofNullable(lendRecordBO).map(LendRecord::getLendInfo).map(it -> JSON.parseObject(it, LendSubmitBO.class)).orElse(null);
         if (Indicator.isTrue(lendSubmitBO.getLendLoanPlanPulled())) {
        	 return Boolean.TRUE;
         }
         if (LendStatus.isTerminalStatus(teLendStatus.getLocalLendStatus())) {
             //江苏银行比较特殊在放款通知更新loanId
             lendSubmitBO.setChannelLoanId(StringUtils.defaultIfBlank(channelLoanId, lendRecordBO.getChannelLoanId()));
        	 lendSubmitBO.setLentTime(lendLoanedNotifyBO.getLendTime()).setMsg(StrUtil.format("渠道{},通知TE状态中",teLendStatus.getDesc()));
        	 lendRecordService.updateLendRecord(channel, lendRecordBO.getLendSerial(), lendSubmitBO);
         }
         Map<String,Object> lendInfo = BeanUtil.beanToMap(lendSubmitBO.getExtendInfo(), false,false);
         LendConfig lendConfig = channelConfigService.getLendConfig(channel);
         lendLoanedNotifyBO.setUid(lendSubmitBO.getUid());
         lendLoanedNotifyBO.setLendSerial(lendSubmitBO.getLendSerial());
         lendLoanedNotifyBO.setLendAmount(lendSubmitBO.getAmount());
         lendLoanedNotifyBO.setTotalStage(lendSubmitBO.getStage());
         lendLoanedNotifyBO.setOrderNo(lendRecordBO.getOrderNo());
         lendLoanedNotifyBO.setCuid(lendRecordBO.getCuid());
         //查询渠道分期信息
         if (Objects.equals(TeLendStatus.LEND_SUCCESS, teLendStatus) &&
                 StringUtils.isNotBlank(lendConfig.getRepayQuerGuaranteePlansQueryUrl()) &&
                 CollectionUtils.isEmpty(lendLoanedNotifyBO.getStagePlanList())) {
        	 RepayQuerGuaranteePlansBO plans = new RepayQuerGuaranteePlansBO()
        			       .setLoanList(Arrays.asList(new RepayQuerGuaranteePlansBO.Loan()
        			    		   .setLendInfo(lendInfo)
        			    		   .setChannelLendSerial(lendRecordBO.getChannelLendSerial())
        			    		   .setChannelLoanId(StringUtils.defaultIfBlank(channelLoanId, lendRecordBO.getChannelLoanId()))));
        	 //调用外部渠道查询分期信息
             final RepayQuerGuaranteePlansGwResponse baseChannelGwResult = channelGwService.sendMsg(lendRecordBO.getChannel()
            		 , lendConfig.getRepayQuerGuaranteePlansQueryUrl(), plans, RepayQuerGuaranteePlansGwResponse.class);
             ValidateUtil.checkArgument(baseChannelGwResult != null 
            		 && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus())
            		   , ResponseEnum.CALL_EXTERNAL_ERROR, "调用渠道还款计划接口异常");
             ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(baseChannelGwResult.getLoanList())
                       , ResponseEnum.CALL_EXTERNAL_ERROR, "调用渠道还款计划接口异常");
             LoanInfo info = baseChannelGwResult.getLoanList().get(0);
             lendLoanedNotifyBO.setDueEndDate(info.getOrderEndDate());
             lendLoanedNotifyBO.setDueStartDate(info.getOrderStartDate());
             // 转换渠道返回的还款计划
             final List<LendLoanedNotifyBO.StagePlan> stagePlanList = LendMapping.INSTANCE.convertToLendLoanedStagePlanList(info.getStagePlanList());
             lendLoanedNotifyBO.setStagePlanList(stagePlanList);
             lendLoanedNotifyBO.setInterestRate(info.getInterestRate());
         }
         // 贷中审核拒绝直接返回
         if (AuditStatus.rejected == lendRecordBO.getAuditStatus()) {
             lendSubmitBO.setMsg(AuditStatus.rejected.getMessage());
             lendRecordService.updateLendRecord(channel, lendRecordBO.getLendSerial(), lendSubmitBO);
             return Boolean.TRUE;
         }
         // 兼容渠道未传年化利率场景
        if (lendLoanedNotifyBO.getInterestRate() == null) {
            lendLoanedNotifyBO.setInterestRate(lendSubmitBO.getLendFeeRate());
        }
         // 保存放款分期计划快照
        this.saveLendTermSnapshot(lendLoanedNotifyBO);
         // 渠道放款通知放款引擎
         ILendDelegator lendDelegator = delegatorFactory.getDelegator(ILendDelegator.class);
         LeLendConfirmResultBO configm = lendDelegator.lendLoanedNotify(lendLoanedNotifyBO);
         if (configm != null && configm.isSuccess()) {
        	 lendSubmitBO.setLendLoanPlanPulled(Indicator.Y)
        	             .setLendStatus(teLendStatus.getLocalLendStatus())
        	             .setMsg(teLendStatus.getLocalLendStatus().getMessage());
        	 lendRecordService.updateLendRecord(channel, lendRecordBO.getLendSerial(), lendSubmitBO);
         }
    	 return (configm != null && configm.isSuccess()) ? Boolean.TRUE:Boolean.FALSE;
    }

    /**
     * 保存借款分期计划快照
     *
     * @param lendLoanedNotifyBO             借款提交信息
     */
    private void saveLendTermSnapshot(LendLoanedNotifyBO lendLoanedNotifyBO) {
        // 检查是否需要保存快照
        final String channel = lendLoanedNotifyBO.getChannel();
        final ChannelConfig channelConfig = channelConfigService.getChannelConfig(channel);
        final LendConfig lendConfig = channelConfig.getLendConfig();
        if (!Indicator.isTrue(lendConfig.getSaveLendTermSnapshot())) {
            log.debug("渠道未配置保存借款分期计划快照, channel: {}", channel);
            return;
        }

        // 检查分期计划数据是否存在
        final String lendSerial = lendLoanedNotifyBO.getLendSerial();
        final List<LendLoanedNotifyBO.StagePlan> stagePlanList = lendLoanedNotifyBO.getStagePlanList();
        if (CollectionUtils.isEmpty(stagePlanList)) {
            log.warn("渠道还款计划响应数据为空,无法保存快照, lendSerial: {}", lendSerial);
            return;
        }

        log.info("开始保存借款分期计划快照, lendSerial: {}", lendSerial);

        // 先检查是否已存在快照(幂等性)
        final String channelLoanId = lendLoanedNotifyBO.getChannelLoanId();
        List<LendTermSnapshot> existingSnapshots = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelLoanId);
        if (CollectionUtils.isNotEmpty(existingSnapshots)) {
            log.info("借款分期计划快照已存在,跳过保存, channelOrderNo: {}", channelLoanId);
            return;
        }

        // 转换并保存分期快照
        List<LendTermSnapshot> snapshotList = stagePlanList.stream()
                .map(stagePlan -> LendMapping.INSTANCE.convertToLendTermSnapshot(stagePlan, lendLoanedNotifyBO))
                .collect(Collectors.toList());

        try {
            lendTermSnapshotRepository.batchSave(snapshotList);
        } catch (Exception e) {
            log.error("批量保存借款分期计划快照失败, lendSerial: {}", lendSerial, e);
            throw e;
        }
    }

}
