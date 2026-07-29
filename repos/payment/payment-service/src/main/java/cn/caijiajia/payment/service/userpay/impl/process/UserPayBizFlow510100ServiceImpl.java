package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.domain.bo.common.task.UserPayAsyncTaskInput;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 异步流程
 *
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_510100)
public class UserPayBizFlow510100ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private TaskExecutorService taskExecutorService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        // 1.执行异步流程key
        // 扣款渠道列表
        ThirdPartyChannel currentRealChannel = userPayApplyContext.getCurrentRealChannelFullParam();
        UserPayConfigV2.RealChannelConfig realChannelConfigMap = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(currentRealChannel.getChannelCode(), currentRealChannel);
        List<String> asyncBizFlowKeyList = realChannelConfigMap.getAsyncBizFlowKey();
        if (CollectionUtils.isEmpty(asyncBizFlowKeyList)) {
            // 无待处理的异步任务
            return createSuccessProcessResult();
        }

        // 2.节点校验
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        TransLogInfo transLogInfoDB = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), currentRealChannel, TransType.USER_PAY);
        if (Objects.isNull(transLogInfoDB) ||
                !TransResultStatus.SUCCESS.equals(transLogInfoDB.getResult())) {
            return createPausedProcessResult("流程错误");
        }

        // 3.异步流程参数组装
        UserPayAsyncTaskContext userPayAsyncTaskContext = assembleUserPayAsyncContextParam(userPayApplyContext);
        UserPayAsyncTaskInput userPayAsyncTaskInput = UserPayAsyncTaskInput.builder()
                .bizFlowKeyList(asyncBizFlowKeyList)
                .userPayAsyncTaskContext(userPayAsyncTaskContext)
                .build();
        taskExecutorService.executeUserPayAsyncTask(userPayAsyncTaskInput);
        return createSuccessProcessResult();
    }

    /**
     * UserPayContext 参数组装
     *
     * @param userPayApplyContext
     * @return
     */
    private UserPayAsyncTaskContext assembleUserPayAsyncContextParam(UserPayApplyContext userPayApplyContext) {

        UserPayAsyncTaskContext userPayAsyncTaskContext = UserPayAsyncTaskContext.buildUserPayApplyContext2This(userPayApplyContext);

        return userPayAsyncTaskContext;
    }
}
