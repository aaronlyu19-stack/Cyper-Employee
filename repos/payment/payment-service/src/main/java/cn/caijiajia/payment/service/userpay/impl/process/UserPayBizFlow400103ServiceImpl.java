package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountInput;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 渠道代收成功后置处理
 * 1.节点校验
 * 2.分账
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400103)
public class UserPayBizFlow400103ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private ITransService transService;

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private PaymentConfigs paymentConfigs;
    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        // 扣款渠道列表
        ThirdPartyChannel currentRealChannel = userPayApplyContext.getCurrentRealChannelFullParam();

        // 1.节点校验
        TransLogInfo transLogInfoDB = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), currentRealChannel, TransType.USER_PAY);
        if (Objects.isNull(transLogInfoDB) ||
                !TransResultStatus.SUCCESS.equals(transLogInfoDB.getResult())) {
            return createPausedProcessResult("流程错误");
        }

        List<MulShareInfo> mulShareInfoList = transInfoBo.getPayChannelMulShareInfoList();
        UserPayConfigV2.RealChannelConfig userPayRealChannelConfig = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(userPayApplyContext.getThirdPartyChannelFullParam(), userPayApplyContext.getCurrentRealChannelFullParam());
        if (!CollectionUtils.isEmpty(mulShareInfoList)
                && !Objects.isNull(userPayRealChannelConfig)
                && userPayRealChannelConfig.isAsyncLedgerAccount()) {
            // 异步分账
            return createSuccessProcessResult();
        }

        // 2.代收分账
        LedgerAccountInput ledgerAccountInput = LedgerAccountInput.builder()
                .userPayBizSerial(transInfoBo.getBizSerial())
                .userPayRealChannel(currentRealChannel)
                .shareInfoList(mulShareInfoList)
                .entityTypeEnum(transInfoBo.getEntityTypeEnum())
                .build();
        userPayServiceImpl.ledgerAccount(ledgerAccountInput);

        return createSuccessProcessResult();
    }

}
