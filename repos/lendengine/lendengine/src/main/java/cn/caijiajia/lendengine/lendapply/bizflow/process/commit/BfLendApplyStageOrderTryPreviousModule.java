package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_TRY_PREVIOUS)
public class BfLendApplyStageOrderTryPreviousModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        try {
            sendMonitorCreateOrder(context.getInput(), context.getLendApplyBo());
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("发送创建订单监控消息异常", context.getInput().getBizSerial()));
        }
        return createSuccessProcessResult();
    }

    private void sendMonitorCreateOrder(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        Map<String, Object> createOrderMonitor = Maps.newHashMap();
        createOrderMonitor.put("uid", input.getUid());
        createOrderMonitor.put("accountType", account.getAccountType());
        createOrderMonitor.put("bizType", account.getBizType());
        createOrderMonitor.put("cjjId", null);
        createOrderMonitor.put("channel", LendSourceService.getChannel(lendApplyBo.getLendSource()));
        createOrderMonitor.put("orderType", OrderTypeEnum.NORMAL.name());
        createOrderMonitor.put("assetProductId", lendRecordDataBo.getAssetId());
        createOrderMonitor.put("productId", null);
        createOrderMonitor.put("groupId", null);
        createOrderMonitor.put("stage", BizFlowFieldGetter.stage(input, lendApplyBo));
        createOrderMonitor.put("assetBank", lendRecordDataBo.getBank());
        createOrderMonitor.put("principal", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        createOrderMonitor.put("creationSerial", input.getBizSerial());
        createOrderMonitor.put("lendSource", lendApplyBo.getLendSource());
        createOrderMonitor.put("couponId", StringUtils.trimToEmpty(input.getCouponId()));
        createOrderMonitor.put("bizSerial", input.getBizSerial());

        createOrderMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
        createOrderMonitor.put("createAt", System.currentTimeMillis());
        lendengineEventProducer.sendLendStepMonitorMsg(MonitorStepEnum.CREATE_ORDER, createOrderMonitor, input.getUid());
    }
}
