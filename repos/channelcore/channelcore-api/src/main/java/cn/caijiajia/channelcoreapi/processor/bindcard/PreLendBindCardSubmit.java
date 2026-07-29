package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.PaymentBindCardCode;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardSubmitBO;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 预借款绑卡提交
 *
 * @author liuchenglong
 * @date 2025-07-02 20:36
 */
@Component
public class PreLendBindCardSubmit extends BaseBindCardProcess {

    @Override
    public ProcessResult process(ProcessContext<BindCardContext> processContext, BindCardContext bindCardContext) {
        BindCardBO bindCardBO = bindCardContext.getBindCardBO();
        // 绑卡申请
        BindCardSubmitBO bindCardSubmitBO = bindCardService.preLendTryBindCard(bindCardBO);
        this.covertBindCardResult(bindCardBO, bindCardSubmitBO);
        ValidateUtil.checkArgument(BindCardStatus.S.equals(bindCardBO.getBindStatus()), ResponseEnum.BIND_CARD_SMS_SEND_ERROR, bindCardBO.getMsg());
        return createSuccessProcessResult();
    }

    /**
     * 对于绑卡状态做一个转换
     *
     * @param bindCardBO       绑卡业务对象
     * @param bindCardSubmitBO 绑卡发码提交对象
     */
    protected void covertBindCardResult(BindCardBO bindCardBO, BindCardSubmitBO bindCardSubmitBO) {
        // 更新绑卡记录-发码结果
        bindCardBO.setSmsSender(bindCardSubmitBO.getSmsSender());
        if (PaymentBindCardCode.paymentBindCardSuccess(bindCardSubmitBO.getHbCode())) {
            bindCardBO.setBindStatus(BindCardStatus.S);
            bindCardBO.setCode(ResponseEnum.SUCCESS);
            bindCardBO.setMsg(BindCardStatus.S.getDesc());
            bindCardBO.setTransSerial(bindCardSubmitBO.getTransSerial());
            bindCardService.updateBindCardRecord(bindCardBO);
            return;
        }
        bindCardBO.setBindStatus(BindCardStatus.F);
        bindCardBO.setCode(ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
        bindCardBO.setMsg(StringUtils.defaultIfBlank(bindCardSubmitBO.getMessage(), ResponseEnum.BIND_CARD_SMS_SEND_ERROR.getMsg()));
        bindCardService.updateBindCardRecord(bindCardBO);
    }

    @Override
    public String getName() {
        return "预借款绑卡提交";
    }
}
