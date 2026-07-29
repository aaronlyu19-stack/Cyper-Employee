package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 重资产绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Slf4j
@Service("assetBindCard")
public class AssetBindCard extends BaseChannelProcess {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        BindCardInBo bindCardInBo = bizContext.getBindCardInBo();
        PreconditionUtil.checkArgument(bindCardInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        IBindCardService bindCardService = (IBindCardService) SpringContextHelper.getBean("bindCardServiceImpl", IBindCardService.class);
        final boolean bindCardFlag = bindCardService.bindCardV2(bindCardInBo);
        if (bindCardFlag) {
            processContext.addFact(BizFact.BIND_CARD_RESULT.getCode(), Indicator.Y.name());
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
            return createErrorProcessResult("绑卡失败");
        }
        processContext.addFact(BizFact.BIND_CARD_SIGN_ERROR.getCode(), ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "重资产绑卡";
    }
}
