package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.creditportrait.CommonCreditPortraitService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author huangshimin
 * @desc ：联合建模 征信准入查询
 * @auth ：majc
 * @date ：2023/9/12
 **/
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardOutCreditPortraitQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CommonCreditPortraitService commonCreditPortraitService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private CreditPortraitService creditPortraitService;

    private static final List<StatusEnum> CREDIT_FINALLY_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        CreditPortraitResult result;
        // 回调拉起业务流，还是需要走查询
        if (!redisSerivce.fundgwCallbackFlag(lendForm.getBank(), BizSupportEnum.CREDIT_PORTRAIT_NOTIFY, lendForm.getBizSerial())) {
            // 减轻资方系统压力，给他们一点反应时间，先等待两分钟
            if (StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
                return createPausedProcessResult("等待一会再查询人行结果");
            }
        }

        LendProcessParam lendProcess = lendTransBo.getLendProcess();

        String bank = lendForm.getBank();
        String uid = lendForm.getUid();

        String creditApplyRetCode = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(LendProcessParam::getCreditPortraitResult)
                .map(CreditPortraitResult::getRetCode).orElse(null);

        String creditApplyRetMsg = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(LendProcessParam::getCreditPortraitResult)
                .map(CreditPortraitResult::getRetMsg).orElse(null);

        try {
            String queryApplyNo = lendProcess.getPortraitApplyNo();
            //设置交易接口的返回结果
            lendTransBo.getDataJson().fluentPut("creditApplyRetCode", creditApplyRetCode);
            lendTransBo.getDataJson().fluentPut("creditApplyRetMsg", creditApplyRetMsg);
            // 查询授信结果
            CreditApplyInfoBo creditApplyInfoBo = CreditApplyInfoBo.builder()
                    .uid(uid).bank(bank).orderNo(lendForm.getStageOrderNo())
                    .applyNo(queryApplyNo)
                    .dataJson(lendTransBo.getDataJson())
                    .lendForm(lendForm).idCardNo(lendTransBo.getUserIdCardNo())
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .build();

            result = commonCreditPortraitService.queryCreditPortraitResult(creditApplyInfoBo);

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = CreditPortraitResult.builder()
                        .status(StatusEnum.PROCESS)
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, TransCodeEnum.CREDIT_PORTRAIT_QUERY.getBizName()))
                        .build();
            }

            // 查询如果不返回响应，则以申请的返回描述为查询响应描述
            if (StringUtils.isBlank(result.getRetMsg()) && StatusEnum.SUCCESS != result.getStatus()) {
                result.setRetMsg(creditApplyRetMsg);
            }

            // 超出时间仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                // 为了防止查询时不存在的消息覆盖了实际错误原因
                result.setRetCode(Strings.isNullOrEmpty(creditApplyRetCode) ? result.getRetCode() : creditApplyRetCode);
                // 优先使用reason作为错误描述
                result.setRetMsg(Strings.isNullOrEmpty(creditApplyRetMsg) ?
                        (Strings.isNullOrEmpty(result.getReason()) ? result.getRetMsg() : result.getReason()) :
                        creditApplyRetMsg);
                result.setReason(Strings.isNullOrEmpty(creditApplyRetMsg) ?
                        (Strings.isNullOrEmpty(result.getReason()) ? result.getRetMsg() : result.getReason()) :
                        creditApplyRetMsg);

                result.setStatus(bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null)
                        ? StatusEnum.FAIL : StatusEnum.PROCESS);
            }
            // 处理返回结果，及分支选择fact
            if (CREDIT_FINALLY_STATUS.contains(result.getStatus())) {
                // 将授信结果存储到上下文中
                lendTransBo.getLendProcess().setCreditPortraitResult(result);

                // 更新失败返回的原因
                if (StatusEnum.FAIL.equals(result.getStatus())) {
                    creditPortraitService.updateCreditPortraitByBizSerials(lendForm.getBizSerial(), result);
                }

                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.CREDIT_PORTRAIT_STATUS, result.getStatus());
                // 资方返回状态码
                context.addFact(DecisionInputConstant.RETRY_PORTRAIT_APPLY_CODE, result.getRetryPortraitApplyCode());
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }


            String msg = String.format("查询用户%s在资方%s的人行结果未明，等待再次处理", uid, bank);
            context.addFact(DecisionInputConstant.CREDIT_PORTRAIT_STATUS, StatusEnum.PROCESS);

            return createPausedProcessResult(msg);

        } catch (Exception e) {
            log.warn("查询人行结果失败，等待再次查询", e);
            // 设置输入项，重试查询
            context.addFact(DecisionInputConstant.CREDIT_PORTRAIT_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("查询人行结果失败，等待再次查询");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
