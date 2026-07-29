package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.guaranteewall.common.enums.AuditSceneEnum;
import cn.caijiajia.guaranteewall.common.enums.AuditType;
import cn.caijiajia.guaranteewall.common.req.SubmitAuditReq;
import cn.caijiajia.guaranteewall.common.resp.BaseResponse;
import cn.caijiajia.guaranteewall.common.resp.SubmitAuditResp;
import cn.caijiajia.guaranteewall.feignclient.GuaranteeWallFeignClient;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Objects;

/**
 * 放款前增信处理，只有担保的资方需要
 *
 * @author: 黄昊
 * @date: 2025/3/24 11:19 AM
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_SUBMIT_CREDIT)
public class BfLendApplyDoLendSubmitCreditModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private Configs configs;

    @Autowired
    private GuaranteeWallFeignClient guaranteeWallFeignClient;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    @Qualifier("asyncThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor executor;

    private static final String GUARANTEE_COMPANY_CODE_ZHX = "ZHX";

    private static final String STATUS_SUCCESS = "SUCCESS";

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {

        LendApplyCommitInput input = context.getInput();
        if (!LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.LEND_SUBMIT_CREDIT_GRAY_CONFIG, input.getUid(), configs.getFunGraySwitchNew())) {
            // 如果开关关闭，不走增信直接返回
            return createSuccessProcessResult();
        }

        // 根据开关判断是否同步调用，开关打开，同步调用，异常会阻塞流程，开关关闭，异步调用，走异步不需要关注增信结果
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.LEND_SUBMIT_CREDIT_SYNC_GRAY_CONFIG, input.getUid(), configs.getFunGraySwitchNew())) {
            // 同步调用增信，如果返回异常阻塞，由bizflow进行重试
            lendSubmitCreditHandle(input, context);
        } else {
            // 异步调用增信
            executor.execute(() -> lendSubmitCreditHandle(input, context));
        }

        return createSuccessProcessResult();
    }

    /**
     * 借款提交增信请求
     *
     * @param input   借款提交参数
     * @param context 借款流程上下文参数
     */
    private void lendSubmitCreditHandle(LendApplyCommitInput input, LendApplyCommitContext context) {

        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        String assetBank = lendRecordDataBo.getBank();
        String assetId = lendRecordDataBo.getAssetId();

        if (StringUtils.isBlank(assetBank) || StringUtils.isBlank(assetId)) {
            LELog.warn(log, null, () -> LogPayLoad.of("增信获取资方为空", lendRecordDataBo));
            return;
        }
        // 判断当前资方是否是担保资方
        FundConfigBasicConfig fundConfigBasicConfig = fundWorkshopConfigClient.getBasicConfig(assetBank, assetId);
        if (Objects.isNull(fundConfigBasicConfig) || Objects.isNull(fundConfigBasicConfig.getPartnerBasicConfigModule())) {
            // 获取资方基本信息异常处理
            exceptionHandle(input, assetBank, assetId, ErrorRspCode.FUND_BASIC_CONFIG_ERROR);
        }

        // 当前资方有担保才需要调用增信
        Boolean guarantee = fundConfigBasicConfig.getPartnerBasicConfigModule().getGuarantee();
        LELog.info(log, () -> LogPayLoad.of("从资金配置中心获取到的是否增信", guarantee));
        if (BooleanUtils.isTrue(guarantee)) {
            // 组装增信调用参数
            SubmitAuditReq submitAuditReq = buildSubmitAuditReq(input, context, assetBank, assetId);

            // 调用增信
            BaseResponse<SubmitAuditResp> response = guaranteeWallFeignClient.submitCredit(submitAuditReq);

            // 增信失败打印日志
            boolean isFail = Objects.isNull(response)
                    || Objects.isNull(response.getData())
                    || !STATUS_SUCCESS.equals(response.getData().getStatus());
            if (isFail) {
                // 增信失败处理
                exceptionHandle(input, assetBank, assetId, ErrorRspCode.LEND_SUBMIT_CREDIT_ERROR);
            }
        }
    }


    /**
     * @param input     借款提交参数
     * @param assetBank 资方bank
     * @param assetId   资金包
     */
    private void exceptionHandle(LendApplyCommitInput input, String assetBank, String assetId, ErrorRspCode errCode) {

        // 打印日志异常，sls监控
        LELog.warn(log, null, () -> LogPayLoad.of(errCode.getMsg(), input.getBizSerial(), input.getUid(), assetBank));

        // 打印logmonitor监控,配告警，业务接收
        logMonitorService.lendSubmitCreditErr(assetBank, assetId, input.getBizSerial(), input.getUid());

        // 抛出异常，阻塞流程用以bizflow重试
        throw ExceptionUtils.newClientException(errCode);
    }

    /**
     * 组装增信调用参数
     *
     * @param input     借款提交参数
     * @param context   借款流程上下文参数
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @return 增信调用参数
     */
    private SubmitAuditReq buildSubmitAuditReq(LendApplyCommitInput input, LendApplyCommitContext context, String assetBank, String assetId) {
        String lendFeeRate = "";
        if (Objects.nonNull(context.getLendApplyBo()) && Objects.nonNull(context.getLendApplyBo().getLendRecordDataBo())) {
            lendFeeRate = context.getLendApplyBo().getLendRecordDataBo().getActualAnnualFeeRate();
        }
        return SubmitAuditReq.builder()
                .uid(input.getUid())
                // 和资金沟通，当前写死
                .guaranteeCompanyCode(GUARANTEE_COMPANY_CODE_ZHX)
                .auditScene(AuditSceneEnum.CREDIT_ENHANCEMENT_AUDIT.name())
                .auditSerialNo(context.getLendApplyBo().getStageOrderNo())
                .auditType(AuditType.RH.name())
                .fund(assetBank)
                .assetId(assetId)
                .lendAmount(input.getLendAmount())
                .stage(input.getStage())
                .lendCardId(input.getLendCardId())
                .bizSerial(input.getBizSerial())
                .lendPurpose(input.getLendPurpose())
                .fundLendMode(input.getFundLendMode())
                .lendFeeRate(lendFeeRate)
                .build();
    }
}
