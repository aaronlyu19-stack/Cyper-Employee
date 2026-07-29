package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.PaymentBindCardCode;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardSubmitBO;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绑卡提交
 *
 * @author 黄士民
 * @date 2025/1/18 17:54
 */
@Component
public class BindCardSubmit extends BaseBindCardProcess {

    @Autowired
    private BindCardService bindCardService;

    @Override
    public ProcessResult process(ProcessContext<BindCardContext> processContext, BindCardContext bindCardContext) {
        BindCardBO bindCardBO = bindCardContext.getBindCardBO();
        // 绑卡申请
        BindCardSubmitBO bindCardSubmitBO = bindCardService.tryBindCard(bindCardBO);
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
    private void covertBindCardResult(BindCardBO bindCardBO, BindCardSubmitBO bindCardSubmitBO) {
        if (PaymentBindCardCode.paymentBindCardSuccess(bindCardSubmitBO.getHbCode())) {
            bindCardBO.setBindStatus(BindCardStatus.S);
            bindCardBO.setCode(ResponseEnum.SUCCESS);
            bindCardBO.setMsg(BindCardStatus.S.getDesc());
            bindCardBO.setTransSerial(bindCardSubmitBO.getTransSerial());
        } else {
            bindCardBO.setBindStatus(BindCardStatus.F);
            bindCardBO.setCode(ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
            bindCardBO.setMsg(StringUtils.defaultIfBlank(bindCardSubmitBO.getMessage(), ResponseEnum.BIND_CARD_SMS_SEND_ERROR.getMsg()));
        }
        // 更新绑卡记录-发码结果
        bindCardBO.setSmsSender(bindCardSubmitBO.getSmsSender());
        bindCardService.updateBindCardRecord(bindCardBO);
    }

    @Override
    public String getName() {
        return "绑卡提交";
    }
}
