package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 代收预处理
 * payment_trans result:CREATE -> PREPARE
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400114)
public class UserPayBizFlow400114ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        // 1.节点校验
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY);
        if (Objects.isNull(paymentTransInfoDB) ||
                !TransResultStatus.CREATE.name().equals(paymentTransInfoDB.getResult())) {
            return createErrorProcessResult("流程错误");
        }

        // 2.代收开始处理:result：CREATE->PREPARE
        if (!occupyCreatePaymentTrans(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial())) {
            return createPausedProcessResult("任务抢占失败");
        }

        return createSuccessProcessResult();
    }

    /**
     * 抢占 create状态 payment trans
     *
     * @param bizSerial
     * @return
     */
    private boolean occupyCreatePaymentTrans(EntityTypeEnum entityTypeEnum, String bizSerial) {
        PaymentTransInfo paymentTransInfo = PaymentTransInfo.builder()
                .result(TransResultStatus.PREPARE.name())
                .build();

        return mulEntityDataShardingTableService.updateCreateBizSerialTransTypeSelect(entityTypeEnum, bizSerial, TransType.USER_PAY, paymentTransInfo) == 1;

    }

}
