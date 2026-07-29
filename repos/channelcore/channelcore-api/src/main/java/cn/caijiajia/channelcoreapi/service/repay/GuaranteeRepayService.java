package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.SequenceKeyEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.convertor.GuaranteeDeductMapping;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendExtendInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.SequenceUtil;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 融担还款服务
 *
 * @author liuchenglong
 * @date 2025-10-10 13:56
 */
@Service
public class GuaranteeRepayService {

    @Autowired
    private LockService lockService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private RepayRecordRepository repayRecordRepository;
    @Autowired
    @Qualifier("repayApplySubmitExecutor")
    private ThreadPoolTaskExecutor repayApplySubmitExecutor;

    /**
     * 融担渠道待还查询
     *
     * @param guaranteeUnpaidQueryBO 待还查询BO
     * @return 待还查询结果
     */
    public GuaranteeUnpaidQueryResultBO guaranteeUnpaidQuery(GuaranteeUnpaidQueryBO guaranteeUnpaidQueryBO) {
        String channel = guaranteeUnpaidQueryBO.getChannel();
        String requestSerial = guaranteeUnpaidQueryBO.getRequestSerial();
        String uid = guaranteeUnpaidQueryBO.getUid();
        String orderNo = guaranteeUnpaidQueryBO.getOrderNo();

        // 查询并校验借款记录
        List<LendRecord> lendRecordList = lendRecordService
                .queryByUidAndChannelAndOrders(uid, channel, Collections.singletonList(orderNo));
        if (CollectionUtils.isEmpty(lendRecordList)) {
            GuaranteeUnpaidQueryResultBO guaranteeUnpaidQueryResultBO = new GuaranteeUnpaidQueryResultBO();
            guaranteeUnpaidQueryResultBO.setCode(ResponseEnum.LEND_RECORD_NOT_EXIST);
            guaranteeUnpaidQueryResultBO.setMsg(ResponseEnum.LEND_RECORD_NOT_EXIST.getMsg());
            return guaranteeUnpaidQueryResultBO;
        }

        LendRecord lendRecord = lendRecordList.get(0);
        String channelLoanId = lendRecord.getChannelLoanId();
        String channelLendSerial = lendRecord.getChannelLendSerial();
        guaranteeUnpaidQueryBO.setChannelLoanId(channelLoanId)
                .setChannelLendSerial(channelLendSerial);

        // 查询还款配置，获取待还查询接口地址
        RepayConfig repayConfig = channelConfigService.getRepayConfig(channel);
        String guaranteeUnpaidQueryUrl = repayConfig.getGuaranteeUnpaidQueryUrl();

        return lockService.lock(String.format(LockKey.GUARANTEE_UNPAID_QUERY_LOCK_KEY, channel, requestSerial), () -> {
            GuaranteeUnpaidQueryGwResult gwResult = channelGwService.sendMsg(channel, guaranteeUnpaidQueryUrl, guaranteeUnpaidQueryBO, GuaranteeUnpaidQueryGwResult.class);
            if (gwResult == null || !ChannelGwStatus.SUCCESS.equals(gwResult.getStatus())) {
                GuaranteeUnpaidQueryResultBO guaranteeUnpaidQueryResultBO = new GuaranteeUnpaidQueryResultBO();
                guaranteeUnpaidQueryResultBO.setCode(ResponseEnum.REPAY_TRIAL_ERROR);
                String msg = gwResult != null && StringUtils.isNotBlank(gwResult.getRetMsg()) ? gwResult.getRetMsg() : "待还查询失败";
                guaranteeUnpaidQueryResultBO.setMsg(msg);
                return guaranteeUnpaidQueryResultBO;
            }
            GuaranteeUnpaidQueryResultBO guaranteeUnpaidQueryResultBO = GuaranteeDeductMapping.INSTANCE.toGuaranteeUnpaidQueryResultBO(gwResult);
            guaranteeUnpaidQueryResultBO.setChannel(channel)
                    .setOrderNo(orderNo)
                    .setUid(uid)
                    .setChannelLoanId(channelLoanId);
            guaranteeUnpaidQueryResultBO.setCode(ResponseEnum.SUCCESS)
                    .setMsg(ResponseEnum.SUCCESS.getMsg());
            return guaranteeUnpaidQueryResultBO;
        });
    }

    /**
     * 融担代扣申请
     *
     * @param repaySubmitBO 代扣申请 业务对象
     */
    public RepaySubmitBO guaranteeDeductApply(RepaySubmitBO repaySubmitBO) {
        String channel = repaySubmitBO.getChannel();
        String repaySerial = repaySubmitBO.getRepaySerial();
        String uid = repaySubmitBO.getUid();
        String orderNo = repaySubmitBO.getOrderNo();

        if (repaySubmitBO.getStages() == null) {
            repaySubmitBO.setStages(new ArrayList<>());
        }

        List<String> orderNos = new ArrayList<>();
        if (StringUtils.isNotBlank(orderNo)) {
            orderNos.add(orderNo);
        }

        // 查询并校验借款记录
        List<LendRecord> lendRecordList = lendRecordService
                .queryByUidAndChannelAndOrders(uid, channel, orderNos);
        if (CollectionUtils.isEmpty(lendRecordList)) {
            repaySubmitBO.setCode(ResponseEnum.LEND_RECORD_NOT_EXIST);
            repaySubmitBO.setMsg(ResponseEnum.LEND_RECORD_NOT_EXIST.getMsg());
            return repaySubmitBO;
        }

        LendRecord lendRecord = lendRecordList.get(0);
        repaySubmitBO.setCuid(lendRecord.getCuid());
        repaySubmitBO.setChannelLoanId(lendRecord.getChannelLoanId());
        repaySubmitBO.setChannelLendSerial(lendRecord.getChannelLendSerial());
        putLendChannelParamsForRepay(lendRecord, repaySubmitBO);
        if (StringUtils.isBlank(repaySubmitBO.getOrderNo())) {
            repaySubmitBO.setOrderNo(lendRecord.getOrderNo());
        }

        return lockService.lock(String.format(LockKey.GUARANTEE_DEDUCT_APPLY_LOCK_KEY, channel, repaySerial), () -> {

            //幂等校验
            RepayRecord repayRecord = repayRecordRepository.queryByChannelAndRepaySerial(channel, repaySerial);
            if (repayRecord != null) {
                RepayRecordBO repayRecordBO = RepayMapping.INSTANCE.convertRepayRecordBO(repayRecord);
                return RepayMapping.INSTANCE.convertRepaySubmitBO(repayRecordBO);
            }

            String channelRepaySerial = sequenceUtil.getSeqNo(channel, SequenceKeyEnum.GUARANTEE_DEDUCT_APPLY);
            if (StringUtils.isBlank(channelRepaySerial)) {
                channelRepaySerial = UUID.randomUUID().toString().replace("-", "");
            }
            repaySubmitBO.setChannelRepaySerial(channelRepaySerial);

            RepaySubmitContext repaySubmitContext = new RepaySubmitContext();
            repaySubmitContext.setRepaySubmitBO(repaySubmitBO);
            repaySubmitContext.setChannel(channel);
            repaySubmitContext.setChannelRepaySerial(channelRepaySerial);
            repaySubmitContext.setRepaySerial(repaySerial);

            // 执行bizFlow
            String bizFlowKey = channelConfigService.getBizFlowKeyMapping().get(Method.GUARANTEE_DEDUCT_APPLY.getMethod());
            final BizflowResp<RepaySubmitContext> bizFlowResp = bizFlowService.runBizFlowV5(bizFlowKey, repaySerial, repaySubmitContext, null);

            // 处理代扣申请业务流结果
            if (bizFlowResp == null || repaySubmitContext.getRepaySubmitBO() == null) {
                repaySubmitBO.setCode(ResponseEnum.SYS_ERROR);
                repaySubmitBO.setMsg("业务流执行失败");
                repaySubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_FAILED);
                return repaySubmitBO;
            }

            if (RepayStatusEnum.SUBMIT_SUCCESS.equals(repaySubmitContext.getRepaySubmitBO().getRepayStatus())) {
                // callback 重拉业务流，达到先返回结果，再异步拉取流程的效果
                ThreadUtil.execute(repayApplySubmitExecutor,
                        () -> bizFlowService.callBackBizFlowV2(repaySerial, bizFlowKey, bizFlowResp.getFacts()),
                        bizFlowKey);
            }
            return repaySubmitBO;
        });
    }

    private void putLendChannelParamsForRepay(LendRecord lendRecord, RepaySubmitBO repaySubmitBO) {
        if (lendRecord == null) {
            return;
        }
        String lendInfo = lendRecord.getLendInfo();
        if (StringUtils.isBlank(lendInfo)) {
            return;
        }
        LendSubmitBO lendSubmitBO = JSON.parseObject(lendInfo, LendSubmitBO.class);
        Map<String, Object> channelParam = Optional.ofNullable(lendSubmitBO)
                .map(LendSubmitBO::getExtendInfo)
                .map(LendExtendInfo::getChannelParam)
                .orElse(null);
        if (MapUtils.isEmpty(channelParam)) {
            return;
        }
        if (repaySubmitBO.getExtendInfo() == null) {
            repaySubmitBO.setExtendInfo(new RepayExtendInfo());
        }
        RepayExtendInfo extendInfo = repaySubmitBO.getExtendInfo();
        if (extendInfo.getChannelParam() == null) {
            extendInfo.setChannelParam(channelParam);
        } else {
            extendInfo.getChannelParam().putAll(channelParam);
        }
    }


    /**
     * 融担代扣查询
     *
     * @param channel      渠道
     * @param deductSerial 代扣流水号
     * @return 代扣结果
     */
    public GuaranteeDeductResultBO guaranteeDeductQuery(String channel, String deductSerial) {
        RepayRecord repayRecord = repayRecordRepository.queryByChannelAndRepaySerial(channel, deductSerial);
        if (repayRecord == null) {
            GuaranteeDeductResultBO deductResultBO = new GuaranteeDeductResultBO();
            deductResultBO.setCode(ResponseEnum.REPAY_RECORD_NOT_EXIST);
            deductResultBO.setMsg("代扣记录不存在");
            return deductResultBO;
        }

        RepayRecordBO repayRecordBO = RepayMapping.INSTANCE.convertRepayRecordBO(repayRecord);
        return GuaranteeDeductMapping.INSTANCE.toGuaranteeDeductResultBO(repayRecordBO);
    }


}
