package cn.caijiajia.payment.service.merchpay.impl.process;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONObject;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayIndexStatisticsInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;

/**
 * 代付结果处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400110)
public class MerchPayBizFlow400110ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Autowired
    private MulEntityDataShardingTableService merchPayMulEntityDataShardingTableService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        String bizSerial = merchPayTransInfo.getBizSerial();
        try {
            // 1.节点校验，代收结果
            // 交易终态校验
            EntityTypeEnum entityTypeEnum = merchPayTransInfo.getEntityTypeEnum();
            PaymentTransInfo paymentTransInfoDB = merchPayMulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, bizSerial, TransType.MERCH_PAY);
            if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfoDB.getResult()))) {
                // 交易已终态

                // 交易成功统计指标
                if (TransResultStatus.SUCCESS.name().equals(paymentTransInfoDB.getResult())) {
                    MerchPayIndexStatisticsInput merchPayIndexStatisticsInput = new MerchPayIndexStatisticsInput();
                    BeanUtils.copyProperties(merchPayApplyContext, merchPayIndexStatisticsInput);
                    merchPayService.indexStatistics(merchPayIndexStatisticsInput);
                }
                return createSuccessProcessResult();
            }

            // 是否有无可用渠道
            ChannelInfoBo channelInfoBoFullParam = merchPayApplyContext.getChannelInfoBoFullParam();
            PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
            if (Objects.isNull(channelInfoBoFullParam)
                    || CollectionUtils.isEmpty(payRouterResultBoFullParam.getAvailableChannelList())) {
                // 无可用渠道
                TransResultBo transResultBoFullParam = merchPayApplyContext.getTransResultBoFullParam();
                if (Objects.isNull(transResultBoFullParam)
                        || !TransResultStatus.FAILED.equals(transResultBoFullParam.getTransResultStatus())) {
                    return createPausedProcessResult("交易异常");
                }

                // 构建待更新的 payment_trans 信息
                PaymentTransInfo updRecord = buildFailPaymentTrans(merchPayApplyContext);

                // 更新订单表中结果字段
                if (merchPayMulEntityDataShardingTableService.updatePrepareOrUnknownBizSerialTransTypeSelect(entityTypeEnum, bizSerial, TransType.MERCH_PAY, updRecord) < 1) {
                    // 订单表结果更新失败
                    return createPausedProcessResult("更新 payment_trans 失败");
                }
                return createSuccessProcessResult();
            }

            // 审批流
            ApprovalProcessInfoBo approvalProcessInfoBoFullParam = merchPayApplyContext.getApprovalProcessInfoBoFullParam();
            if (!Objects.isNull(approvalProcessInfoBoFullParam)
                    && !Objects.isNull(approvalProcessInfoBoFullParam.getApprovalProcessKeyEnum())
                    && TaskStatusEnum.STATUS_REJECTED.equals(approvalProcessInfoBoFullParam.getTaskStatusEnum())) {
                // 审批拒绝
                TransResultBo transResultBoFullParam = merchPayApplyContext.getTransResultBoFullParam();
                if (Objects.isNull(transResultBoFullParam)
                        || !TransResultStatus.FAILED.equals(transResultBoFullParam.getTransResultStatus())) {
                    return createPausedProcessResult("交易异常");
                }

                // 构建待更新的 payment_trans 信息
                PaymentTransInfo updRecord = buildFailPaymentTrans(merchPayApplyContext);

                // 更新订单表中结果字段
                if (merchPayMulEntityDataShardingTableService.updatePrepareOrUnknownBizSerialTransTypeSelect(entityTypeEnum, bizSerial, TransType.MERCH_PAY, updRecord) < 1) {
                    // 订单表结果更新失败
                    return createPausedProcessResult("更新 payment_trans 失败");
                }
                return createSuccessProcessResult();
            }

            List<TransLogInfo> transLogInfoList = merchPayMulEntityDataShardingTableService.listBizSerialTransTypeDesc(entityTypeEnum, bizSerial, TransType.MERCH_PAY);
            if (CollectionUtils.isEmpty(transLogInfoList)
                    || transLogInfoList.size() > 1) {
                // 代付场景中 bizSerial 和 trans_log 是一对一的关系
                return createPausedProcessResult("trans log DB 数据异常");
            }

            TransLogInfo transLogInfoDB = transLogInfoList.get(0);
            if (!PayUtils.isFinalStatus(transLogInfoDB.getResult())) {
                // 交易非终态
                return createPausedProcessResult("trans_log 交易非终态");
            }

            // 2.构建待更新的 payment_trans 信息
            PaymentTransInfo updRecord = buildPaymentTransByTransLogInfo(transLogInfoDB, merchPayApplyContext);

            // 3.更新订单表中结果字段
            if (merchPayMulEntityDataShardingTableService.updatePrepareOrUnknownBizSerialTransTypeSelect(entityTypeEnum, bizSerial, TransType.MERCH_PAY, updRecord) < 1) {
                // 订单表结果更新失败
                return createPausedProcessResult("更新 payment_trans 失败");
            }

            // 4.交易成功统计指标
            if (TransResultStatus.SUCCESS.equals(transLogInfoDB.getResult())) {
                MerchPayIndexStatisticsInput merchPayIndexStatisticsInput = new MerchPayIndexStatisticsInput();
                BeanUtils.copyProperties(merchPayApplyContext, merchPayIndexStatisticsInput);
                merchPayService.indexStatistics(merchPayIndexStatisticsInput);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("Process={} update paymentTrans order_no={} error", BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400110, bizSerial, e);
            return createPausedProcessResult("更新payment_trans异常");
        }

    }

    /**
     * transLogInfo to PaymentTransInfo
     *
     * @param transLogInfo
     * @param merchPayApplyContext
     * @return
     */
    private PaymentTransInfo buildPaymentTransByTransLogInfo(TransLogInfo transLogInfo, MerchPayApplyContext merchPayApplyContext) {
        PaymentTransInfo updRecord = new PaymentTransInfo();

        updRecord.setResult(transLogInfo.getResult().name());
        updRecord.setThirdPartyMessage(transLogInfo.getMessage());
        if (transLogInfo.getCode() != null) {
            updRecord.setThirdPartyCode(String.valueOf(transLogInfo.getCode()));
        } else {
            JSONObject transLogExtendJson = transLogInfo.fetchExtend();
            if (!Objects.isNull(transLogExtendJson)
                    && !StringUtils.isBlank(transLogExtendJson.getString(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE))) {
                updRecord.setThirdPartyCode(transLogExtendJson.getString(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE));
            }
        }
        if (!StringUtils.isBlank(transLogInfo.getThirdPartyChannel())) {
            updRecord.setThirdPartyChannel(transLogInfo.getThirdPartyChannel());
        }

        if (!Objects.isNull(transLogInfo.getRealChannel())) {
            updRecord.setRealChannel(transLogInfo.getRealChannel());
        }

        if (StringUtils.isNotBlank(transLogInfo.getMerchSerial())) {
            updRecord.setThirdPartyMerchSerial(transLogInfo.getMerchSerial());
        }
        if (StringUtils.isNotBlank(transLogInfo.getMerchId())) {
            updRecord.setThirdPartyMerchId(transLogInfo.getMerchId());
        }
        if (transLogInfo.getMerchDate() != null) {
            updRecord.setThirdPartyMerchDay(transLogInfo.getMerchDate());
        }
        if (!StringUtils.isBlank(transLogInfo.getThirdPartySerial())) {
            updRecord.setThirdPartySerial(transLogInfo.getThirdPartySerial());
        }


        // 上下文参数
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        if (!Objects.isNull(payRouterResultBoFullParam)) {
            // 策略结果
            if (!CollectionUtils.isEmpty(payRouterResultBoFullParam.getAvailableChannelList())) {
                updRecord.setChannelList(JSONObject.toJSONString(payRouterResultBoFullParam.getAvailableChannelList()));
            }
        }

        updRecord.setFinishAt(ObjectUtils.defaultIfNull(transLogInfo.getFinishAt(), new Date()));
        return updRecord;
    }

    /**
     * transLogInfo to PaymentTransInfo
     *
     * @param merchPayApplyContext
     * @return
     */
    private PaymentTransInfo buildFailPaymentTrans(MerchPayApplyContext merchPayApplyContext) {
        PaymentTransInfo updRecord = new PaymentTransInfo();

        TransResultBo transResultBoFullParam = merchPayApplyContext.getTransResultBoFullParam();
        updRecord.setResult(transResultBoFullParam.getTransResultStatus().name());
        updRecord.setThirdPartyMessage(transResultBoFullParam.getMessage());
        if (transResultBoFullParam.getCode() != null) {
            updRecord.setThirdPartyCode(String.valueOf(transResultBoFullParam.getCode()));
        }
        if (!Objects.isNull(transResultBoFullParam.getLastThirdPartyChannel())) {
            updRecord.setThirdPartyChannel(transResultBoFullParam.getLastThirdPartyChannel().name());
        }

        if (!Objects.isNull(transResultBoFullParam.getLastRealChannel())) {
            updRecord.setRealChannel(transResultBoFullParam.getLastRealChannel());
        }

        if (StringUtils.isNotBlank(transResultBoFullParam.getMerchSerial())) {
            updRecord.setThirdPartyMerchSerial(transResultBoFullParam.getMerchSerial());
        }
        if (StringUtils.isNotBlank(transResultBoFullParam.getMerchId())) {
            updRecord.setThirdPartyMerchId(transResultBoFullParam.getMerchId());
        }
        if (transResultBoFullParam.getMerchDate() != null) {
            updRecord.setThirdPartyMerchDay(transResultBoFullParam.getMerchDate());
        }

        // 上下文参数
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        if (!Objects.isNull(payRouterResultBoFullParam)) {
            // 策略结果
            if (!CollectionUtils.isEmpty(payRouterResultBoFullParam.getAvailableChannelList())) {
                updRecord.setChannelList(JSONObject.toJSONString(payRouterResultBoFullParam.getAvailableChannelList()));
            }
        }

        updRecord.setFinishAt(new Date());
        return updRecord;
    }

}
