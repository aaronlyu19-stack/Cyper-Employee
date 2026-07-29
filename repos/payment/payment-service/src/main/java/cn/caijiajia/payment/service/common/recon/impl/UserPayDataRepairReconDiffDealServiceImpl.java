package cn.caijiajia.payment.service.common.recon.impl;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDetailBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.common.recon.AbstractReconDiffDealService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 代收数据修复
 */
@Service
@Slf4j
public class UserPayDataRepairReconDiffDealServiceImpl extends AbstractReconDiffDealService {

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ReconDiffDealOutput diffRepair(ReconDiffDealInput reconDiffDealInput) {
        return dataRepair(reconDiffDealInput);
    }

    @Override
    protected void repairTransLogData(EntityTypeEnum entityTypeEnum, TransLog transLogDB, ReconDiffDetailBo reconDiffDetailBo, TransType transType) {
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
        transLogInfoRecord.setTransSerial(transLogDB.getTransSerial());
        mulEntityDataShardingTableService.updateByPrimaryKeySelective(entityTypeEnum, transLogInfoRecord,transType);
    }

    @Override
    protected void repairPaymentTransData(EntityTypeEnum entityTypeEnum, TransLog transLogDB, PaymentTransInfo paymentTransInfoDB, ReconDiffDetailBo reconDiffDetailBo) {
        PaymentTransInfo paymentTransInfoRecord = new PaymentTransInfo();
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

    @Override
    protected void repairTransShareLogData(TransLog transLogDB, PaymentTransInfo paymentTransInfoDB, EntityTypeEnum entityTypeEnum) {
        List<TransShareLogInfo> transShareLogDbList = mulEntityDataShardingTableService.listByTransLogTransSerial(entityTypeEnum, transLogDB.getTransSerial());
        if (!CollectionUtils.isEmpty(transShareLogDbList)) {
            // update
            TransShareLogInfo transShareLogInfo = new TransShareLogInfo();
            transShareLogInfo.setShareReconStatus(ReconResultStatus.SUCCESS.name());
            mulEntityDataShardingTableService.updateTransSerialMerchSerial(entityTypeEnum, transShareLogInfo, transLogDB.getTransSerial(), transLogDB.getMerchSerial());
        }
    }
}
