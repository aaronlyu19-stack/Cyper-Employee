package cn.caijiajia.channelcore.components.bizflow.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.service.card.CardIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 功能描述：授信-绑卡
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class BindCardProcess04 extends BaseProcess<CreditContext> {
    @Autowired
    private CardIntegrationService cardIntegrationService;

    @Autowired
    private CreditDbService creditDbService;
    @Override
    public String getName() {
        return "授信-绑卡";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<CreditContext> processContext, CreditContext context) {
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        List<UserCardInfoBo> userCardInfoBoList = creditApplyInfoBo.getApplyInfo().getUserCardInfoList();
        if(CollectionUtils.isNotEmpty(userCardInfoBoList)){
            userCardInfoBoList.forEach(c -> c.setSceneCode(BizSceneEnum.APPLY));
        }
        // 绑卡
        cardIntegrationService.bindCard(creditApplyInfoBo.getChannel(),creditApplyInfoBo.getUid(), userCardInfoBoList);
        return createSuccessProcessResult();
    }

    @Override
    protected void handCjjServerExceptionBizStatus(CreditContext context, CjjServerException exception) {
        log.info("bindCard error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        bizData.setErrorMessage(exception.getMessage());
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), SubmitStatusEnum.PROCESSING, SubmitStatusEnum.FAIL, exception.getMessage(), String.valueOf(exception.getCode()));

    }
    @Override
    protected void handExceptionBizStatus(CreditContext context, Exception exception) {
        log.info("bindCard error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.CREDIT_ERROR);
        bizData.setErrorMessage("绑卡异常");
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), SubmitStatusEnum.PROCESSING, SubmitStatusEnum.FAIL, bizData.getErrorMessage(), ChannelBusinessErrorEnum.CREDIT_ERROR.getCode());
    }


}
