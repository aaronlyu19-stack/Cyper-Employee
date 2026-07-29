package cn.caijiajia.channelcore.components.bizflow.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.components.service.user.UserIntegrationService;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：授信-用户注册
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class RegisterUserProcess02 extends BaseProcess<CreditContext> {

    @Autowired
    private CreditDbService creditDbService;

    @Autowired
    private UserIntegrationService userIntegrationService;
    @Override
    public String getName() {
        return "授信-用户注册";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param processContext   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<CreditContext> processContext, CreditContext context) {
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        //注册用户
        UserInfo busUserInfo= userIntegrationService.registerUser(creditApplyInfoBo);
        // 校验用户状态
        userIntegrationService.checkUserStatus(busUserInfo.getUid());
        // 更新授信记录用户信息和状态
        creditDbService.updateUserInfo(busUserInfo, creditApplyInfoBo);
        creditApplyInfoBo.setCreditStatus(SubmitStatusEnum.PROCESSING);
        return createSuccessProcessResult();
    }


    @Override
    protected void handCjjServerExceptionBizStatus(CreditContext context, CjjServerException exception) {
        log.info("registerUser error", exception);
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        creditApplyInfoBo.setErrorMessage(exception.getMessage());
        creditApplyInfoBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), SubmitStatusEnum.INIT, SubmitStatusEnum.FAIL, exception.getMessage(), String.valueOf(exception.getCode()));
    }

    @Override
    protected void handExceptionBizStatus(CreditContext context, Exception exception) {
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.CREDIT_ERROR);
        bizData.setErrorMessage("注册用户异常");
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), SubmitStatusEnum.INIT, SubmitStatusEnum.FAIL, bizData.getErrorMessage(), ChannelBusinessErrorEnum.CREDIT_ERROR.getCode());

    }
}
