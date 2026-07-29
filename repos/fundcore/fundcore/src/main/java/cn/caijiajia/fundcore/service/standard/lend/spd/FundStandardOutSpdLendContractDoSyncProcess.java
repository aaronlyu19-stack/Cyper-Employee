package cn.caijiajia.fundcore.service.standard.lend.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.DOWN_INFO_KEY;

/**
 * 异步上传资料，开启一个新的业务流，进行资料上传
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_AFTER_PERSONALIZATION)
public class FundStandardOutSpdLendContractDoSyncProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static String UPLOAD_INFO = "uploadInfo";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 开启一个新的业务流，异步上送还款计划给资方
        String syncRepayPlanBizKey = Optional.ofNullable(commonConfigs.getSyncBizFlowKeyConfig())
                .map(entry -> entry.get(DOWN_INFO_KEY))
                .orElse(null);
        if (Strings.isNullOrEmpty(syncRepayPlanBizKey)) {
            return createPausedProcessResult("异步下载资料业务流未配置");
        }

        String bizSerial = String.join("_", lendForm.getBizSerial(), lendTransBo.getBizSupport().name(), DOWN_INFO_KEY);
        bizFlowFactory.runBizFlow(lendForm.getBank(), syncRepayPlanBizKey, bizSerial, processContext.getFacts(), lendTransBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
