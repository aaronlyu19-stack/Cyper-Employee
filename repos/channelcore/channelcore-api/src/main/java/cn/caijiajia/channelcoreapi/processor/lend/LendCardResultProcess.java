package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 借款卡结果处理
 *
 * @author liuchenglong
 * @date 2025-02-20 11:00
 */
@Service
public class LendCardResultProcess extends BaseLendSubmitProcess {

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        super.loadIfAbsent(lendSubmitContext);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        final LendConfig lendConfig = lendSubmitContext.getLendConfig();
        // 验卡状态
        Object signStatus = Optional.ofNullable(processContext.getFacts())
                .map(map -> map.get(BizFactConstant.BIND_CARD_CONFIRM_STATUS.getCode()))
                .orElse(null);

        // 同步流程，需要二次绑卡验卡
        if (Objects.equals(lendSubmitBO.getLendStatus(), LendStatus.PRE_PROCESSING) && signStatus == null) {
            // 设置code、message，以便借款提交借款提交接口返回使用
            lendSubmitBO.setCode(ResponseEnum.LEND_NEED_SMS_CHECK);
            lendSubmitBO.setMsg(ResponseEnum.LEND_NEED_SMS_CHECK.getMsg());
            if (!Indicator.isTrue(lendConfig.getLendBindCardImmediately())) {
                lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
                super.updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
                return createErrorProcessResult("需要增验短信");
            }
            super.updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
            return createCallbackProcessResult("等待借款二次绑卡验证");
        }

        // 验卡流程需要吐出验卡结果，验卡成功，更新借款记录状态
        if (Objects.equals(lendSubmitBO.getLendStatus(), LendStatus.PRE_PROCESSING)
                && Objects.equals(String.valueOf(signStatus), SignStatus.S.name())) {
            lendSubmitBO.setLendStatus(LendStatus.PROCESSING);
            super.updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
            return createSuccessProcessResult();
        }

        // sampan TODO 2025/2/24: 验卡失败，验卡流程不会拉起借款流程，现状：验卡失败，流程会卡主

        // 同步流程，不需要二次绑卡验卡
        if (Objects.equals(lendSubmitBO.getLendStatus(), LendStatus.INIT)) {
            lendSubmitBO.setLendStatus(LendStatus.PROCESSING);
            super.updateLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial(), lendSubmitBO);
            // 设置code、message，以便借款提交借款提交接口返回使用
            lendSubmitBO.setCode(ResponseEnum.SUCCESS);
            lendSubmitBO.setMsg(LendStatus.SUBMIT_SUCCESS.getMessage());
            // 先同步返回结果，再继续拉起流程，异步执行接下来的流程
            return createCallbackProcessResult("等待借款异步提交");
        }

        // callback 后流程，继续发起借款异步提交
        if (Objects.equals(lendSubmitBO.getLendStatus(), LendStatus.PROCESSING)) {
            return createSuccessProcessResult();
        }

        throw new ApiBizException(ResponseEnum.SYS_ERROR);
    }

    @Override
    public String getName() {
        return "借款卡结果处理";
    }
}
