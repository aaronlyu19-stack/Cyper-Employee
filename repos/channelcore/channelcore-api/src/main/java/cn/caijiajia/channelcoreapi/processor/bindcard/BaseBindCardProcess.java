package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.service.card.CardService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绑卡基类业务流
 *
 * @author 黄士民
 * @date 2025/1/18 17:46
 */
@Component
public abstract class BaseBindCardProcess extends BaseProcess<BindCardContext> {

    @Autowired
    protected CardService cardService;
    @Autowired
    protected BindCardService bindCardService;
    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    @Setter
    protected UserService userService;

    @Override
    protected void handException(ProcessContext<BindCardContext> processContext, BindCardContext bindCardContext, Exception exception) {
        // 标记bizflow结束
        this.bizFlowFinish(processContext);
        // 更新绑卡记录
        BindCardBO bindCardBO = bindCardContext.getBindCardBO();
        bindCardBO.setBindStatus(BindCardStatus.F);
        super.setResultWithException(bindCardBO, exception);
        bindCardService.updateBindCardRecord(bindCardContext.getBindCardBO());
    }

    /**
     * 填充业务流结束标志和结果
     *
     * @param processContext 业务流上下文
     */
    public void bizFlowFinish(ProcessContext<BindCardContext> processContext) {
        // 业务流结束
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        // 填充绑卡确认状态
//        processContext.getFacts().put(BizFactConstant.BIND_CARD_CONFIRM_STATUS.getCode(), signStatus);
    }
}
