package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.agreementcreation;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ProductContractCreatedReq;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.CommonRequestParametersEnum;
import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 产品授信协议生成
 *
 * @author fuxiaofei
 * at 2022/6/24 10:18 上午
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_PRODUCT_CREDIT_CONTRACT_CREATION)
public class BfLendApplyProductCreditContractCreationModule extends AbstractLendApplyCommitBizFlowService {

    private final String productCreditContractFuse = "product_credit_contract_fuse";
    @Autowired
    private IEsignService esignService;
    @Autowired
    private Configs configs;
    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LOAN_AUDIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        boolean block = doContractCreate(processContext, true);
        lendEngineLogSupport.saveForCreateAgreementCreate(processContext.getRequestParam().getLendApplyBo().getLendApplyNo(), null);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.PRODUCT_CONTRACT_CREATE_BLOCK, block);
        return createSuccessProcessResult();
    }

    public boolean doContractCreate(ProcessContext<LendApplyCommitContext> processContext, boolean fuse) {
        LendApplyCommitContext context = processContext.getRequestParam();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        final Date applyTime = lendApplyBo.fetchTime().getApplyTime();
        ProductContractCreatedReq createdReq = ProductContractCreatedReq.builder()
                .assetId(input.getAssetId())
                .productCd(input.getProductCd())
                .bank(input.getBank())
                .orderNo(lendApplyBo.getStageOrderNo())
                .principle(input.getLendAmount())
                .commonParam(CommonRequestParametersEnum.buildContractParams(ParameterThreadLocal.getAllParamsMap()))
                .signDate(applyTime == null ? new Date() : applyTime)
                .reqSerial(input.getBizSerial())
                .stage(input.getStage())
                .uid(input.getUid())
                .channel(LendSourceService.getChannel(lendApplyBo.getLendSource()))
                .businessType(lendApplyBo.fetchAccount().getAccountType())
                .businessModel(context.getLendApplyBo().getCutLineMode())
                .scenePeriods(Lists.newArrayList(ProductContractSceneEnum.CREDIT_PRODUCT.name())).build();
        HttpFuseResp<Boolean> fuseResp;
        // 协议阻塞生成
        fuseResp = HttpFuseUtils.doPostWithFuse(() -> esignService.doProductCreditContractBlock(createdReq),
                HttpFuseConfig.of(configs.getCreditAgreementConfig().getProductContractCreateFuseTimeoutTime(), fuse),
                () -> true);
        if (fuseResp.isFused()) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.PRODUCT_CONTRACT_CREATE_SUBMIT_FUSE, Boolean.TRUE);
            logMonitorService.logJson(productCreditContractFuse, "orderNo", lendApplyBo.getStageOrderNo());
            LELog.warn(log, null, () -> LogPayLoad.of("协议生成熔断", lendApplyBo.getStageOrderNo()));
        }
        return fuseResp.getData();
    }

}
