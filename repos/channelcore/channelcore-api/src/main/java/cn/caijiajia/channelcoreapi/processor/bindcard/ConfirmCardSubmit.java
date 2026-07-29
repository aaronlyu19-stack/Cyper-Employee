package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.domain.card.BindCardConfirmBO;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.util.FactsUtils;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绑卡验证提交
 *
 * @author 黄士民
 * @date 2025/1/26 17:29
 */
@Slf4j
@Component
public class ConfirmCardSubmit extends BaseBindCardProcess {

    @Autowired
    private BindCardService bindCardService;

    @Override
    public ProcessResult process(ProcessContext<BindCardContext> processContext, BindCardContext bindCardContext) {
        // 判断是否有验卡请求调用
        String bindCardSigning = FactsUtils.getFactsString(processContext.getFacts(), BizFactConstant.BIND_CARD_CONFIRM.getCode(), Indicator.N.name());
        if (!Indicator.Y.name().equals(bindCardSigning)) {
            return createCallbackProcessResult("等待签约验证回调");
        }
        // 从上下文获取绑卡确认业务对象
        final BindCardConfirmBO bindCardConfirmBO = FactsUtils.getFactsObj(processContext.getFacts(), BizFactConstant.BIND_CARD_CONFIRM_IN_BO.getCode(), new TypeToken<BindCardConfirmBO>() {
        });
        try {
            ValidateUtil.checkArgument(bindCardConfirmBO != null, ResponseEnum.BIND_CARD_SMS_CHECK_ERROR);
            // 绑卡签约验证
            bindCardService.confirmBindCard(bindCardConfirmBO);
            ValidateUtil.checkArgument(SignStatus.S.equals(bindCardConfirmBO.getSignStatus()), ResponseEnum.BIND_CARD_SMS_CHECK_ERROR,
                    StringUtils.defaultIfBlank(bindCardConfirmBO.getMsg(), ResponseEnum.BIND_CARD_SMS_CHECK_ERROR.getMsg()));
        } catch (Exception e) {
            log.warn("绑卡验证提交异常", e);
            processContext.getFacts().putAll(bindCardService.buildBindCardConfirmStatusFacts(SignStatus.F));
            return createCallbackProcessResult("绑卡验证提交异常-等待重试");
        }
        processContext.getFacts().putAll(bindCardService.buildBindCardConfirmStatusFacts(SignStatus.S));
        // 绑卡验证环节结束后回调动作
        bindCardService.afterBindCardConfirmAction(bindCardConfirmBO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "绑卡验证提交";
    }
}
