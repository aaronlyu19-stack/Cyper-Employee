package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.userpay.UserPayChannelSubmitBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayChannelSubmitResultBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 渠道代扣申请
 * 1.当前渠道幂等
 * 1.落trans_log
 * 2.申请
 * 3.构建
 *
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_300100)
public class UserPayBizFlow300100ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;


    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        // 扣款渠道列表
        ThirdPartyChannel currentRealChannel = userPayApplyContext.getCurrentRealChannelFullParam();

        // 1.幂等处理
        TransLogInfo transLogInfo = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), currentRealChannel, TransType.USER_PAY);
        if (!Objects.isNull(transLogInfo)) {
            // 直接走下个process
            return createSuccessProcessResult();
        }

        try {
            // 2.代收申请处理
            UserPayChannelSubmitBo userPayChannelSubmitBo = UserPayChannelSubmitBo.userPayContext2This(userPayApplyContext);
            UserPayChannelSubmitResultBo userPayChannelSubmitResultBo = userPayServiceImpl.applyChannel(userPayChannelSubmitBo);
            // 实际分账信息
            transInfoBo.setPayChannelMulShareInfoList(userPayChannelSubmitResultBo.getPayChannelMulShareInfo());
            transInfoBo.setSignContractOrderNoFullParam(userPayChannelSubmitResultBo.getSignContractOrderNo());
        } catch (Exception e) {
            log.warn("process={} 执行异常 bizSerial={} currentChannel={}", BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_300100, transInfoBo.getBizSerial(), currentRealChannel.name(), e);
        }

        // 3.同步将 payment_trans 更新为开始处理状态 PREPARE->UNKNOWN
        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY);
        if (TransResultStatus.PREPARE.name().equals(paymentTransInfoDB.getResult())) {
            PaymentTransInfo record = PaymentTransInfo.builder()
                    .result(TransResultStatus.UNKNOWN.name())
                    .build();
            mulEntityDataShardingTableService.updatePrepareBizSerialTransTypeSelect(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY, record);
        }

        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS)
                .build();
    }
}
