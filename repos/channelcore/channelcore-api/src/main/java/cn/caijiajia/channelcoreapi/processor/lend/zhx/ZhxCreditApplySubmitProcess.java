package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 中禾信(ZHX)渠道进件提交处理器
 * <p>
 * 负责将用户进件信息提交到进件中心(AC),并处理 AC 返回的审核结果。
 * 支持的业务场景包括:
 * <ul>
 *   <li>进件提交成功,状态流转至 AUDITING</li>
 *   <li>进件审核拒绝,状态设置为 SUBMIT_FAIL (BS-6469 新增)</li>
 *   <li>进件资料审核不通过,返回特定错误码 E_C_3</li>
 *   <li>幂等性处理,避免重复提交</li>
 * </ul>
 * </p>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Service
public class ZhxCreditApplySubmitProcess extends BaseZhxLendApplyProcess {

    /**
     * 进件提交资料审核不通过
     */
    private static final String CREDIT_DATA_NOT_PASS = "E_C_3";

    @Autowired
    private CreditApplyService creditApplyService;




    /**
     * 1.进件提交AC
     * 2.渠道归因上传
     *
     * @param processContext     业务流上下文
     * @param zhxLendApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        // 进件业务对象检查
        super.loadCheck(zhxLendApplyContext);
        final CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        // 进件提交AC
        final CreditApplySubmitBO creditApplySubmitBO = creditApplyService.channelApply(creditApplyBO);
        //处理结果
        this.setCreditApplyResult(zhxLendApplyContext, creditApplySubmitBO);
        // 更新进件记录
        updateApplyLendRecord(zhxLendApplyContext);
        // 处理状态流转
        return handleProcess(zhxLendApplyContext);
    }

    @Override
    protected ProcessResult handleProcess(ZhxLendApplyContext zhxLendApplyContext) {
        CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        CreditApplyStatus creditApplyStatus = creditApplyBO.getCreditApplyStatus();
        if (creditApplyStatus == CreditApplyStatus.SUBMIT_FAIL) {
            return createErrorProcessResult(creditApplyBO.getMsg());
        } else if (creditApplyStatus == CreditApplyStatus.AUDITING) {
            return createSuccessProcessResult();
        } else {
            return createPausedProcessResult("授信记录未到审核中，请重试");
        }
    }


    @Override
    protected boolean retryOnException(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext creditApplyContext, Exception exception) {
        return true;
    }

    @Override
    protected ProcessResult idempotent(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        final CreditApplyRecord creditApplyRecord = findApplyRecord(zhxLendApplyContext.getChannel(), zhxLendApplyContext.getApplySerial());
        if (creditApplyRecord != null && creditApplyRecord.getCreditStatus().getOrder() >= CreditApplyStatus.SUBMIT_SUCCESS.getOrder()) {
            return createSuccessProcessResult();
        }
        return null;
    }


    /**
     * 转换进件出参,根据 AC 返回结果设置业务对象状态
     *
     * @param zhxLendApplyContext 进件上下文
     * @param creditApplySubmitBO AC 返回的进件提交结果
     */
    private void setCreditApplyResult(ZhxLendApplyContext zhxLendApplyContext, CreditApplySubmitBO creditApplySubmitBO) {
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();

        // 场景1: 进件提交失败(AC返回null或processStatus为空)
        if (creditApplySubmitBO == null || StringUtils.isBlank(creditApplySubmitBO.getProcessStatus())) {
            ResponseEnum code = ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR;
            if (creditApplySubmitBO != null && CREDIT_DATA_NOT_PASS.equals(creditApplySubmitBO.getErrorCode())) {
                code = ResponseEnum.CREDIT_DATA_NOT_PASS;
            }
            String msg = getErrorMessage(creditApplySubmitBO, code);
            this.setFailResult(creditApplyBO, lendSubmitBO, code, msg);
            return;
        }

        // 场景2: 进件审核拒绝(AC返回DENIED状态)
        if (CreditAuditStatus.DENIED.name().equals(creditApplySubmitBO.getProcessStatus())) {
            ResponseEnum code = ResponseEnum.CREDIT_APPLY_AUDITING_DENIED;
            String msg = getErrorMessage(creditApplySubmitBO, code);
            this.setFailResult(creditApplyBO, lendSubmitBO, code, msg);
            return;
        }

        // 场景3: 进件提交成功,判断是否到达审核中
        if (StringUtils.equals(creditApplySubmitBO.getProcessStatus(), CreditApplyStatus.AUDITING.name())) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.AUDITING);
            creditApplyBO.setCode(ResponseEnum.SUCCESS);
            creditApplyBO.setMsg(StringUtils.defaultIfBlank(creditApplySubmitBO.getReturnMessage(), CreditApplyStatus.AUDITING.getMessage()));
        } else {
            // 没到审核中，暂停等待重试
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.PROCESSING);
            creditApplyBO.setMsg("授信记录未到审核中，请重试");
        }
    }

    /**
     * 获取错误消息,如果AC返回消息为空则使用默认消息
     *
     * @param submitBO    AC返回的进件提交结果
     * @param defaultCode 默认错误码
     * @return 错误消息
     */
    private String getErrorMessage(CreditApplySubmitBO submitBO, ResponseEnum defaultCode) {
        if (submitBO == null) {
            return defaultCode.getMsg();
        }
        return StringUtils.defaultIfBlank(submitBO.getReturnMessage(), defaultCode.getMsg());
    }

    /**
     * 设置进件提交失败结果
     *
     * @param creditApplyBO 进件业务对象
     * @param lendSubmitBO  借款业务对象
     * @param code          错误码
     * @param errorMessage  错误信息(不为空)
     */
    private void setFailResult(CreditApplyBO creditApplyBO, LendSubmitBO lendSubmitBO, ResponseEnum code, String errorMessage) {
        // 设置授信状态
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        creditApplyBO.setCode(code);
        creditApplyBO.setMsg(errorMessage);

        // 设置借款状态
        lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
        lendSubmitBO.setCode(code);
        lendSubmitBO.setMsg(errorMessage);
    }


    @Override
    public String getName() {
        return "进件提交";
    }
}
