package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.lend.LendEngineService;
import cn.caijiajia.channelcoreapi.util.FactsUtils;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 授信审核同步结果
 *
 * @author liuchenglong
 * @date 2025-02-20 11:08
 */
@Slf4j
@Service
public class ZhxSyncCreditResultProcess extends BaseZhxLendApplyProcess {


    @Autowired
    private CreditApplyService creditApplyService;

    @Override
    public ProcessResult process(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        super.loadCheck(zhxLendApplyContext);
        final CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        // 进件业务对象检查
        final CreditApplyAuditBO creditApplyAuditBO = FactsUtils.getFactsObj(processContext.getFacts(), BizFactConstant.SYNC_CREDIT_RESULT.getCode(), new TypeToken<CreditApplyAuditBO>() {});
        try {
            if (creditApplyAuditBO != null && CreditAuditStatus.approved(creditApplyAuditBO.getResult())) {
                // 调用外部同步结果
                creditApplyService.syncAuditResult(creditApplyAuditBO);
                // 更新授信记录状态
                setAuditStatus(creditApplyAuditBO, creditApplyBO);
                updateApplyRecord(creditApplyBO);
                return createSuccessProcessResult();
            } else {
                creditApplyBO.setCreditApplyStatus(CreditApplyStatus.AUDITING);
                creditApplyBO.setCode(ResponseEnum.SUCCESS);
                creditApplyBO.setMsg(CreditApplyStatus.AUDITING.getMessage());
                updateApplyRecord(creditApplyBO);
                return createCallbackProcessResult(CreditApplyStatus.AUDITING.getMessage());
            }
        } catch (Exception e) {
            return createCallbackProcessResult("同步失败请重试：" + e.getMessage());
        }
    }



    private static void setAuditStatus(CreditApplyAuditBO creditApplyAuditBO, CreditApplyBO creditApplyBO) {
        if (CreditAuditStatus.ACCEPTED.equals(creditApplyAuditBO.getResult())) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.ACCEPTED);
            creditApplyBO.setMsg(CreditApplyStatus.ACCEPTED.getMessage());
        }
        if (CreditAuditStatus.DENIED.equals(creditApplyAuditBO.getResult())) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.DENIED);
            creditApplyBO.setMsg(CreditApplyStatus.DENIED.getMessage());
        }
        creditApplyBO.setCode(ResponseEnum.SUCCESS);
    }


    @Override
    public String getName() {
        return "授信审核同步结果";
    }

}
