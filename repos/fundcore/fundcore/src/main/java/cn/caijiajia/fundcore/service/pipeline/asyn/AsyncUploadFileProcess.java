package cn.caijiajia.fundcore.service.pipeline.asyn;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2020-04-04.
 */
@Slf4j
@Component
public class AsyncUploadFileProcess extends AutoNameProcess<LendTransBo> {

    private static final List<BizSupportEnum> BIZ_SUPPORT_ENUM_LIST = Lists.newArrayList(BizSupportEnum.UPLOAD_CREDIT_FILE,BizSupportEnum.UPLOAD_IMAGES_FILE);

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        String bizSupportName = bizSupport.name();
        String supportName = new StringBuilder(bank).append(".").append(bizSupportName).toString();
        String bizKey;
        //优先找出业务流ID
        if (configs.getLendSuccessGenContractMap().containsKey(supportName)) {
            bizKey = configs.getLendSuccessGenContractMap().get(supportName);
        } else {
            bizKey = configs.getLendSuccessGenContractMap().get(bank);
        }

        //目前只实现了授信，其他需要可自行实现
        switch (bizSupport) {
            case CREDIT:
                return buildUploadCreditFileProcess(lendTransBo, bizKey);
            case CREDIT_PORTRAIT:
                break;
            case LEND:
                break;
            default:
        }
        return createSuccessProcessResult();
    }

    private ProcessResult buildUploadCreditFileProcess(LendTransBo lendTransBo,  String bizKey) {
        //授信异步需分开上传影像和授信协议
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (creditResult != null
                && StringUtils.isNotBlank(creditResult.getApplyNo())
                && StringUtils.isNotBlank(creditResult.getStatus().name())) {
            String applyNo = creditResult.getApplyNo();
            //添加需要的输入项，不拿原有fact的防止冲突
            Map<String, Object> facts = new HashMap<>(1);
            facts.put(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, creditResult.getStatus().name());
            for (BizSupportEnum bizSupportEnum : BIZ_SUPPORT_ENUM_LIST) {
                String bizSerial = String.join("_", applyNo, bizSupportEnum.name().toLowerCase());
                BfFlowInfo bfFlowInfo = bizFlowEngineService.findBizFlowTaskByBizKeyAndSerial(bizKey, bizSerial);
                if (bfFlowInfo == null) {
                    //重新构建一个新的Bo，不对原有流程中的参数做变动
                    LendTransBo newLendTransBo = new LendTransBo();
                    BeanUtils.copyProperties(lendTransBo, newLendTransBo);
                    newLendTransBo.getLendProcess().setApplyNo(applyNo);
                    newLendTransBo.setBizSupport(bizSupportEnum);
                    bizFlowFactory.createBizFlow(bizKey, bizSerial, facts, newLendTransBo);
                }
            }
        } else {
            log.warn("{}授信异步上传文件异常，入参为:{}",lendTransBo.getBank(), JSONObject.toJSONString(lendTransBo));
            return createPausedProcessResult("授信异步上传文件异常");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
