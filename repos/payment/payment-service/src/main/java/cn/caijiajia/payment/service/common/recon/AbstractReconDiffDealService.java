package cn.caijiajia.payment.service.common.recon;

import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDetailBo;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountInput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.TransLogQueryResult;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public abstract class AbstractReconDiffDealService implements IReconDiffDealService {

    @Autowired
    private PaymentPayConfigFunctions paymentPayConfigFunctions;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    protected ReconDiffDealOutput dataRepair(ReconDiffDealInput reconDiffDealInput) {
        /**
         * 1.将 payment_trans、trans_log 该笔差异数据的状态值改为成功，并在扩展字段标明该笔交易为差异处理交易；
         * 2.代收交易，在 trans_share_log 表内，根据 payment_trans 成功交易生成数据，并在扩展字段标明该笔交易为差异处理交易；
         */
        List<ReconDiffDetailBo> reconDiffDetailBoList = reconDiffDealInput.getReconDiffDetailBoList();
        TransType transType = reconDiffDealInput.getTransType();
        if (CollectionUtils.isEmpty(reconDiffDetailBoList)
                || Objects.isNull(transType)) {
            return ReconDiffDealOutput.noRepair();
        }

        reconDiffDetailBoList.stream()
                .filter(reconDiffDetailBo ->
                        !StringUtils.isBlank(reconDiffDetailBo.getMerchSerial())
                                && !Objects.isNull(reconDiffDetailBo.getThirdPartyChannel()))
                .forEach(reconDiffDetailBo -> {
                    try {
                        // 明细信息
                        TransLogQueryResult result =  mulEntityDataShardingTableService.getLogByMerchSerialChannelTransType(reconDiffDetailBo.getMerchSerial(), reconDiffDetailBo.getThirdPartyChannel(), transType);

                        TransLog transLogDB = result.getTransLog();
                        if (Objects.isNull(transLogDB)) {
                            log.info("diffRepair transLog not exist merchSerial={}, thirdPartyChannel={}", reconDiffDetailBo.getMerchSerial(), reconDiffDetailBo.getThirdPartyChannel().name());
                            return;
                        }
                        EntityTypeEnum entityTypeEnum = result.getEntityType();
                        repairTransLogData(entityTypeEnum, transLogDB, reconDiffDetailBo, transType);

                        // 订单表信息
                        PaymentTransInfo byOrderNo = mulEntityDataShardingTableService.getByOrderNo(entityTypeEnum, transLogDB.getOrderNo(), transType);
                        if (ObjectUtils.isEmpty(byOrderNo)) {
                            log.info("diffRepair paymentTrans not exist orderNo={}", transLogDB.getOrderNo());
                            return;
                        }
                        repairPaymentTransData(entityTypeEnum,transLogDB, byOrderNo, reconDiffDetailBo);

                        if (TransType.USER_PAY.equals(transType)) {
                            // 分账信息
                            repairTransShareLogData(transLogDB, byOrderNo,entityTypeEnum);
                        }

                    } catch (Exception e) {
                        log.info("diffRepair error reconDiffDetailBo={}", reconDiffDetailBo, e);
                    }
                });
        return ReconDiffDealOutput.repairFinish();
    }

    protected void repairTransLogData(EntityTypeEnum entityTypeEnum,TransLog transLogDB, ReconDiffDetailBo reconDiffDetailBo, TransType transType) {
        JSONObject extendJson = new JSONObject();
        String extendStr = transLogDB.getExtend();
        if (!StringUtils.isBlank(extendStr)) {
            extendJson = JSONObject.parseObject(extendStr);
        }
        extendJson.put(TransLogInfo.EXTEND_KEY_PAY_RECON_DIFF_REPAIR_FLAG, true);
        if (reconDiffDetailBo != null && StringUtils.isNotBlank(reconDiffDetailBo.getDiffReason())) {
            extendJson.put(TransLogInfo.EXTEND_KEY_PAY_RECON_DIFF_REPAIR_REASON, reconDiffDetailBo.getDiffReason());
        }
        TransLogInfo transLogInfoRecord = new TransLogInfo();
        transLogInfoRecord.setExtend(extendJson);
        transLogInfoRecord.setResult(TransResultStatus.SUCCESS);
        transLogInfoRecord.setTransSerial(transLogDB.getTransSerial());
        mulEntityDataShardingTableService.updateByPrimaryKeySelective(entityTypeEnum,transLogInfoRecord,transType);
    }

    protected void repairPaymentTransData(EntityTypeEnum entityTypeEnum, TransLog transLogDB, PaymentTransInfo paymentTransInfoDB, ReconDiffDetailBo reconDiffDetailBo) {
        PaymentTransInfo paymentTransInfoRecord = new PaymentTransInfo();
        paymentTransInfoRecord.setResult(TransResultStatus.SUCCESS.name());
        paymentTransInfoRecord.setThirdPartyChannel(transLogDB.getThirdPartyChannel());
        paymentTransInfoRecord.setThirdPartyMerchId(transLogDB.getMerchId());
        paymentTransInfoRecord.setThirdPartyMerchSerial(transLogDB.getMerchSerial());
        paymentTransInfoRecord.setThirdPartyMerchDay(transLogDB.getMerchDate());
        paymentTransInfoRecord.setThirdPartyMessage(transLogDB.getMessage());
        PaymentTransInfo.Extend paymentTransExtend = paymentTransInfoDB.fetchExtend();
        paymentTransExtend.setReconDiffRepairFlag(true);
        if (reconDiffDetailBo != null && StringUtils.isNotBlank(reconDiffDetailBo.getDiffReason())) {
            paymentTransExtend.setReconDiffRepairReason(reconDiffDetailBo.getDiffReason());
        }
        paymentTransInfoRecord.setExtend(paymentTransExtend);
        paymentTransInfoRecord.setOrderNo(paymentTransInfoDB.getOrderNo());
        paymentTransInfoRecord.setId(paymentTransInfoDB.getId());
        mulEntityDataShardingTableService.updateByPrimaryKeySelective(entityTypeEnum, paymentTransInfoRecord);
    }

    protected void repairTransShareLogData(TransLog transLogDB, PaymentTransInfo paymentTransInfoDB, EntityTypeEnum entityTypeEnum) {
        List<TransShareLogInfo> transShareLogDBList = mulEntityDataShardingTableService.listByTransLogTransSerial( entityTypeEnum,transLogDB.getTransSerial());
        if (CollectionUtils.isEmpty(transShareLogDBList)) {
            // 新增
            String reqParam = paymentTransInfoDB.getReqParam();
            if (StringUtils.isBlank(reqParam)) {
                return;
            }
            JSONObject reqParamJson = JSONObject.parseObject(reqParam);
            String mulShareInfoStr = reqParamJson.getString("mulShareInfos");
            List<MulShareInfo> mulShareInfosReqParamList = JSONObject.parseArray(mulShareInfoStr, MulShareInfo.class);
            if (CollectionUtils.isEmpty(mulShareInfosReqParamList)) {
                return;
            }

            ThirdPartyChannel thirdPartyRealChannel = ThirdPartyChannel.valueOf(transLogDB.getRealChannel());
            List<MulShareInfo> mulShareInfoList = fullShareInfo(mulShareInfosReqParamList, transLogDB.getBizCode(), thirdPartyRealChannel);
            LedgerAccountInput ledgerAccountInput = LedgerAccountInput.builder()
                    .userPayBizSerial(transLogDB.getBizSerial())
                    .userPayRealChannel(thirdPartyRealChannel)
                    .shareInfoList(mulShareInfoList)
                    .entityTypeEnum(entityTypeEnum)
                    .build();
            userPayServiceImpl.ledgerAccount(ledgerAccountInput);
        } else {
            // update
            mulEntityDataShardingTableService.updateShareLogStatusByTransSerial(entityTypeEnum,TransResultStatus.SUCCESS, transLogDB.getTransSerial());
        }
    }

    /**
     * 构建分账信息
     *
     * @param mulShareInfoList
     * @param bizCode
     * @param thirdPartyRealChannel
     * @return
     */
    private List<MulShareInfo> fullShareInfo(List<MulShareInfo> mulShareInfoList, String bizCode,
            ThirdPartyChannel thirdPartyRealChannel) {

        if (CollectionUtil.isEmpty(mulShareInfoList)) {
            // 不需要分账
            return mulShareInfoList;
        }

        // payChannel + 业务类型 -> 获取分账商户配置信息(业务类型,商户号)
        Optional<Pair<PayChannelEnum, BizTypeEnum>> pairOptional = paymentPayConfigFunctions.parseChannelForUserPay(thirdPartyRealChannel);
        if (!pairOptional.isPresent()) {
            return mulShareInfoList;
        }
        Pair<PayChannelEnum, BizTypeEnum> pair = pairOptional.get();
        List<MulShareInfo> shareMerchantInfosConfig = payConfigCommonGather.shareMerchantInfos(bizCode, pair.getLeft(), pair.getRight());
        if (CollectionUtil.isEmpty(shareMerchantInfosConfig)) {
            return mulShareInfoList;
        }

        // 业务类型 - 商户号
        Map<String, String> merchantBizIdConfig = shareMerchantInfosConfig.stream()
                .collect(Collectors.toMap(MulShareInfo::getShareCode, MulShareInfo::getMerchantId));

        // 填充分账商户号
        for (int i = 0; i < mulShareInfoList.size(); i++) {
            MulShareInfo mulShareInfoForm = mulShareInfoList.get(i);
            String merchantIdConfig = merchantBizIdConfig.get(mulShareInfoForm.getShareCode());
            if (StringUtils.isBlank(merchantIdConfig)) {
                continue;
            }
            mulShareInfoList.get(i).setMerchantId(merchantIdConfig);
        }
        return mulShareInfoList;
    }

}
