package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.domain.lend.LendResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Objects;
import java.util.Optional;

/**
 * 借款结果处理
 *
 * @author liuchenglong
 * @date 2025-02-20 11:09
 */
@Slf4j
@Service
public class LendResultProcess extends BaseProcess<LendSubmitContext> {

    @Autowired
    private LendSubmitService lendSubmitService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        this.loadIfAbsent(lendSubmitContext);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        // 查询借款结果
        LendResultBO lendResultBO = lendSubmitService.getLendResultBO(lendSubmitBO);
        // 更新审核状态
        if (lendResultBO != null && lendResultBO.getAuditStatus() != null) {
            lendSubmitBO.setAuditStatus(lendResultBO.getAuditStatus());
            lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
        }
         // 借据回灌模式
        if (LendSubmitBusinessType.LOAN_PLAN_PULLED == lendSubmitBO.getLendSubmitBusinessType()) {
        	if ( AuditStatus.isTerminalStatus(lendResultBO.getAuditStatus()) ) {
        		lendSubmitBO.setLendStatus(lendResultBO.getLendStatus()).setCode(ResponseEnum.SUCCESS)
        		          .setMsg(lendResultBO.getRespMsg());
        		lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
        		return createSuccessProcessResult();
        	}
        } else {
        	if (lendResultBO != null && LendStatus.isTerminalStatus(lendResultBO.getLendStatus())) {
                this.dealWhenLendTerminal(lendSubmitBO, lendResultBO);
                return createSuccessProcessResult();
            }
        }
        return createPausedProcessResult("借款处理中");
    }

    /**
     * 处理借款结果
     * 1.更新借款记录
     * 2.推送借款结果
     *
     * @param lendSubmitBO 借款提交对象
     * @param lendResultBO 借款结果对象
     */
    private void dealWhenLendTerminal(LendSubmitBO lendSubmitBO, LendResultBO lendResultBO) {
        LendStatus lendStatus = lendResultBO.getLendStatus();
        if (!LendStatus.isTerminalStatus(lendStatus)) {
            return;
        }
        lendSubmitBO.setLendStatus(lendStatus)
                .setCode(ResponseEnum.SUCCESS)
                .setMsg(lendResultBO.getRespMsg());
        if (Objects.equals(LendStatus.SUCCESS, lendStatus)) {
            lendSubmitBO.setMsg(lendStatus.getMessage());
        	// 借款成功时，设置借款时间
            final StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(lendSubmitBO.getUid(), lendResultBO.getOrderNo(), null);
            ValidateUtil.checkArgument(stageOrderBO != null, "获取订单信息失败");
            Optional.ofNullable(stageOrderBO.getCreatedAt())
                    .ifPresent(lendSubmitBO::setLentTime);
        }
        // 和le确认后，借款结果中的订单号可能会有变更，会与提交时的订单不一致，这里重新设置订单号
        if (StringUtils.isNotBlank(lendResultBO.getOrderNo())) {
            lendSubmitBO.setOrderNo(lendResultBO.getOrderNo());
            lendSubmitBO.setBank(lendResultBO.getAssetBank());
            lendSubmitBO.setAssetId(lendResultBO.getAssetProductId());
        }
        lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
    }

    @Override
    protected boolean retryOnException(ProcessContext<LendSubmitContext> processContext, LendSubmitContext bizData, Exception exception) {
        return true;
    }

    @Override
    protected void handException(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext, Exception exception) {
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        lendSubmitBO.setLendStatus(LendStatus.FAILED);
        lendSubmitBO.setCode(ResponseEnum.SYS_ERROR);
        lendSubmitBO.setMsg(exception.getMessage());

        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            lendSubmitBO.setCode(ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode()));
            lendSubmitBO.setMsg(apiBizException.getErrorMsg());
        }
        // 借款记录置为失败
        lendRecordService.updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
    }

    private void loadIfAbsent(LendSubmitContext lendSubmitContext) {
        if (lendSubmitContext.getLendSubmitBO() != null) {
            return;
        }
        LendRecord lendRecordBO = lendRecordService.getLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial());
        Optional.ofNullable(lendRecordBO)
                .map(LendRecord::getLendInfo)
                .map(it -> JSON.parseObject(it, LendSubmitBO.class))
                .ifPresent(lendSubmitContext::setLendSubmitBO);
        if (lendSubmitContext.getLendConfig() == null) {
            lendSubmitContext.setLendConfig(channelConfigService.getLendConfig(lendSubmitContext.getChannel()));
        }
    }

    @Override
    public String getName() {
        return "借款结果处理";
    }
}
