package cn.caijiajia.fundcore.service.standard.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 异步上传资料，开启一个新的业务流，进行资料上传
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardSyncUploadProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static String UPLOAD_INFO = "uploadInfo";

    private static String CREDIT_FAIL_NO_UPLOAD_FILE = "creditFailNoUploadFile";

    private static String LEND_FAIL_NO_UPLOAD_FILE = "lendFailNoUploadFile";

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 开启一个新的业务流，异步上送还款计划给资方
        String syncRepayPlanBizKey = Optional.ofNullable(commonConfigs.getSyncBizFlowKeyConfig())
                .map(entry -> entry.get(BizFlowFactsConstants.UPLOAD_INFO_KEY))
                .orElse(null);
        if (Strings.isNullOrEmpty(syncRepayPlanBizKey)) {
            return createPausedProcessResult("异步上传资料业务流未配置");
        }

        List<String> creditFailNoUploadFileBanks = configs.getBankAssetidList().get(CREDIT_FAIL_NO_UPLOAD_FILE);
        // 如果配置了，授信失败后 或 放款失败后不传，则不生成业务流
        if (creditFailNoUploadFileBanks != null && creditFailNoUploadFileBanks.contains(lendTransBo.getBank()) && BizSupportEnum.CREDIT.name().equals(lendTransBo.getBizSupport().name())) {
            String status = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getCreditResult).map(CreditApplyResult::getStatus).map(StatusEnum::name).orElse(null);
            if (StatusEnum.FAILED.name().equals(status) || StatusEnum.FAIL.name().equals(status)) {
                return createSuccessProcessResult();
            }
        }
        List<String> lendFailNoUploadFileBanks = configs.getBankAssetidList().get(LEND_FAIL_NO_UPLOAD_FILE);
        if (lendFailNoUploadFileBanks != null && lendFailNoUploadFileBanks.contains(lendTransBo.getBank()) && BizSupportEnum.LEND.name().equals(lendTransBo.getBizSupport().name())) {
            String status = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getLendResult).map(QuotaHandleResult::getStatus).map(StatusEnum::name).orElse(null);
            if (StatusEnum.FAILED.name().equals(status) || StatusEnum.FAIL.name().equals(status)) {
                return createSuccessProcessResult();
            }
        }
        String bizSerial = String.join("_", lendForm.getBizSerial(), lendTransBo.getBizSupport().name(), UPLOAD_INFO);
        bizFlowFactory.createBizFlow(syncRepayPlanBizKey, bizSerial, processContext.getFacts(), lendTransBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
