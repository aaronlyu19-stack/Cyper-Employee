package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 还款卡结果处理
 *
 * @author wuqingwu
 * @create 2025/02/13 19:24
 */
@Service
public class RepayCardResultProcess extends BaseRepaySubmitProcess{
    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        super.loadCheck(bizData);
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        final RepayConfig repayConfig = bizData.getRepayConfig();
        //无需二次验卡场景
        if(repaySubmitBO.getRepayStatus().isProcessing()){
            return createSuccessProcessResult();
        }
        //需要二次验卡场景
        if(repaySubmitBO.getRepayStatus().isPreProcessing()){
            repaySubmitBO.setCode(ResponseEnum.REPAY_NEED_SMS_CHECK);
            repaySubmitBO.setMsg(ResponseEnum.REPAY_NEED_SMS_CHECK.getMsg());
            // 判断是否非立即绑卡场景
            Object signStatus = Optional.ofNullable(processContext.getFacts())
                    .map(map -> map.get(BizFactConstant.BIND_CARD_CONFIRM_STATUS.getCode()))
                    .orElse(null);
            if (!Indicator.isTrue(repayConfig.getRepayBindCardImmediately()) && signStatus == null) {
                repaySubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_FAILED);
                repaySubmitService.repayUpdate(repaySubmitBO);
                return createErrorProcessResult("需要增验短信");
            }
            //如果验码状态为成功,继续流程。
            if (Objects.equals(String.valueOf(signStatus), SignStatus.S.name())) {
                return createSuccessProcessResult();
            }
            repaySubmitService.repayUpdate(repaySubmitBO);
            //等待验码
            return createCallbackProcessResult("等待还款二次绑卡验证");
        }
        //状态只能为以上俩种，其他则为异常。
        throw new ApiBizException(ResponseEnum.SYS_ERROR);
    }

    @Override
    public String getName() {
        return "还款卡结果处理";
    }
}
