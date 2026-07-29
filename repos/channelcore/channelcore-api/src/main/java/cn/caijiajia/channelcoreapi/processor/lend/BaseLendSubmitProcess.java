package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 借款流程基础处理器
 *
 * @author liuchenglong
 * @date 2025-02-18 16:51
 */
@Component
public abstract class BaseLendSubmitProcess extends BaseProcess<LendSubmitContext> {

    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelConfigService channelConfigService;

    @Override
    protected void handException(ProcessContext<LendSubmitContext> processContext,
                                 LendSubmitContext lendSubmitContext,
                                 Exception exception) {
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
        lendSubmitBO.setCode(ResponseEnum.SYS_ERROR);
        lendSubmitBO.setMsg(exception.getMessage());

        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            final ResponseEnum responseEnum = ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode());
            lendSubmitBO.setCode(responseEnum);
            lendSubmitBO.setMsg(responseEnum.getMsg() + "-" + apiBizException.getErrorMsg());
        }

        // 借款记录置为提交失败
        updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
    }

    protected LendRecord getLendRecord(String channel, String lendSerial) {
        return lendRecordService.getLendRecord(channel, lendSerial);
    }

    /**
     * 更新借款记录
     *
     * @param lendSerial   借款状态
     * @param lendSubmitBO 借款业务对象
     */
    protected void updateLendRecord(String channel, String lendSerial, LendSubmitBO lendSubmitBO) {
        lendRecordService.updateLendRecord(channel, lendSerial, lendSubmitBO);
    }

    protected void loadIfAbsent(LendSubmitContext lendSubmitContext) {
        if (lendSubmitContext.getLendSubmitBO() == null) {
            LendRecord lendRecordBO = getLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial());
            Optional.ofNullable(lendRecordBO)
                    .map(LendRecord::getLendInfo)
                    .map(it -> JSON.parseObject(it, LendSubmitBO.class))
                    .ifPresent(lendSubmitContext::setLendSubmitBO);
        }
        if (lendSubmitContext.getLendConfig() == null) {
            lendSubmitContext.setLendConfig(channelConfigService.getLendConfig(lendSubmitContext.getChannel()));
        }
    }

}
