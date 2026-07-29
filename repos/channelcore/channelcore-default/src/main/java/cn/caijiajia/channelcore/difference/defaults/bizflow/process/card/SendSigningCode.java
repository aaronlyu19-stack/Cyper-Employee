package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.consts.BindCardScene;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * <pre>
 * 发送签约短信
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Slf4j
@Service("sendSigningCode")
public class SendSigningCode extends BaseChannelProcess {

    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        BindCardInBo bindCardInBo = bizContext.getBindCardInBo();
        PreconditionUtil.checkArgument(bindCardInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        //获取埋点节点
        LendBizActionCode lendBizActionCode = getBizActionCode(bindCardInBo.getScene());

        //执行发送动码并埋点
        String seqNo = lendTrackingService.tracking(bindCardInBo, this::sendCardSigningCodeV2,
                lendBizActionCode,
                bindCardInBo.getUid(),bindCardInBo.getChannel(),bindCardInBo.getLoanLifeToken());

        //协议支付序列号
        processContext.addFact("seqNo", seqNo);
        return createSuccessProcessResult();
    }

    private LendBizActionCode getBizActionCode(String scene) {
        if(StringUtils.isNotBlank(scene)){
            BindCardScene bindCardScene = BindCardScene.valueFrom(scene);
            if(Objects.nonNull(bindCardScene) && BindCardScene.LEND_BIND_CARD.equals(bindCardScene)){
                return LendBizActionCode.TRADE_APILEND_LEND_CARDBIND;
            }
        }
        return LendBizActionCode.TRADE_APILEND_CARD_BIND;
    }

    private String sendCardSigningCodeV2(BindCardInBo bindCardInBo){
        IBindCardService bindCardService = (IBindCardService) SpringContextHelper.getBean("bindCardServiceImpl", IBindCardService.class);
        return bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        if (e instanceof ServiceException) {
            ServiceException ex = (ServiceException) e;
            final String errorCode = ex.getErrorCode();
            processContext.addFact(BizFact.BIND_CARD_RESULT.getCode(), Indicator.N.name());
            processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), errorCode);
            processContext.addFact(BizFact.ERROR_CODE.getCode(), errorCode);
            processContext.addFact(BizFact.ERROR_MSG.getCode(), ex.getErrorMessage());
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(errorCode)) {
                log.info("card has sign, ignore...");
                processContext.addFact(BizFact.BIND_CARD_RESULT.getCode(), Indicator.Y.name());
                return createSuccessProcessResult();
            }
            if (ChannelBusinessErrorEnum.SINGING_ERROR.getCode().equals(errorCode)) {
                log.info("send card singing error...");
                return createErrorProcessResult("绑卡发验证码失败");
            }
        }
        processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "发送签约短信";
    }
}
