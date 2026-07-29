package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 重资产验卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Service("verifyCard")
public class VerifyCard extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        BindCardInBo bindCardInBo = bizContext.getBindCardInBo();
        PreconditionUtil.checkArgument(bindCardInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        // 是否去除卡校验
        boolean removeVerifyCard = configsUtil.commonInGray(CommonGraySwitch.REMOVE_VERIFY_CARD, bindCardInBo.getChannel(), bindCardInBo.getUid());
        // true则不校验
        if(BooleanUtils.isTrue(removeVerifyCard)){
            return createSuccessProcessResult();
        }

        IBindCardService bindCardService = (IBindCardService) SpringContextHelper.getBean("bindCardServiceImpl", IBindCardService.class);
        // payment 验卡
        ValidationResultResp validateCardResult = bindCardService.verifyCardV2(bindCardInBo);
        boolean verifyCard = null != validateCardResult && ValidationResultStatus.SUCCESS.equals(validateCardResult.getStatus());
        if (!verifyCard) {
            processContext.addFact(BizFact.BIND_CARD_RESULT.getCode(), Indicator.N.name());
            if (validateCardResult != null) {
                processContext.addFact(BizFact.ERROR_MSG.getCode(), validateCardResult.getMessage());
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        if (e instanceof ServiceException) {
            ServiceException ex = (ServiceException) e;
            processContext.addFact(BizFact.BIND_CARD_RESULT.getCode(), Indicator.N.name());
            processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), ex.getErrorCode());
            processContext.addFact(BizFact.ERROR_MSG.getCode(), ex.getErrorMessage());
            if (ChannelBusinessErrorEnum.CREDIT_CARD_ERROR.getCode().equals(ex.getErrorCode())) {
                return createErrorProcessResult("重资产验卡失败");
            }
        }
        processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "重资产验卡";
    }
}
