package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.service.card.CardIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 功能描述：授信-用户注册
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class LendBindCardProcess extends BaseProcess<LendContext> {
    @Autowired
    private CardIntegrationService cardIntegrationService;


    @Autowired
    private LendDbService lendDbService;

    @Override
    public String getName() {
        return "绑卡";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        UserCardInfoBo userCardInfo = lendApplyInfoBo.getUserCardInfo();
        if (userCardInfo != null && userCardInfo.getSceneCode() == null) {
            userCardInfo.setSceneCode(BizSceneEnum.LEND);
        }
        // 绑卡
        cardIntegrationService.bindCard(lendApplyInfoBo.getChannel(), lendApplyInfoBo.getUid(), buildUserCardInfoList(userCardInfo));
        return createSuccessProcessResult();
    }

    private List<UserCardInfoBo> buildUserCardInfoList(UserCardInfoBo userCardInfo) {
        if (userCardInfo == null) {
            return null;
        }
        return Collections.singletonList(userCardInfo);
    }

    @Override
    protected void handCjjServerExceptionBizStatus(LendContext context, CjjServerException exception) {
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        log.info("fileHandle error", exception);
        lendApplyInfoBo.setErrorMessage(exception.getMessage());
        lendApplyInfoBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        // 更新结果为失败
        lendDbService.updateLendOrderInfoStatus(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, LendSubmitStatusEnum.FAIL, exception.getMessage(), String.valueOf(exception.getCode()));
    }

    @Override
    protected void handExceptionBizStatus(LendContext context, Exception exception) {
        LendApplyInfoBo bizData = context.getLendApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL);
        bizData.setErrorMessage("绑卡异常");
        lendDbService.updateLendOrderInfoStatus(bizData.getLendSerial(), bizData.getChannel(), null, LendSubmitStatusEnum.FAIL, bizData.getErrorMessage(), ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode());

    }

}
