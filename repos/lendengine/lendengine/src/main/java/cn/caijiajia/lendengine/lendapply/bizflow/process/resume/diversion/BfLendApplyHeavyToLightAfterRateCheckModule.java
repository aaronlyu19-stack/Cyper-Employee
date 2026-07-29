package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Optional;


/**
 * 授信后轻资产利率校验
 *
 * @author: 郭永康
 * @date 2024-05-17 18:26
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_HEAVY_TO_LIGHT_AFTER_RATE_CHECK)
public class BfLendApplyHeavyToLightAfterRateCheckModule extends BfLendApplyDataAssembleCommonModule {

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_RATE_CHECK_SUCCESS);
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();

        // 利率校验
        if (rateCheck(input.getUid(), lendApplyBo, processContext)) {
            // 校验未通过，继续轮询
            return createSuccessProcessResult();
        }

        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_RATE_CHECK_SUCCESS, Boolean.TRUE);
        lendApplyBo.setHeavyToLightHeavy(Boolean.TRUE);
        return createSuccessProcessResult();
    }


    /**
     * 校验利率是否符合要求
     * 该方法用于在贷款申请流程中，检查重新路由到的新资方利率与原资方利率的对比，以确定是否需要继续流程。
     * 如果新利率不低于原利率，则认为校验不通过，流程应停止。
     *
     * @param uid            用户ID，用于查询利率信息。
     * @param lendApplyBo    贷款申请业务对象，包含贷款申请的相关信息，如银行路由信息。
     * @param processContext 流程上下文对象，用于获取原始贷款申请的利率信息。
     * @return 如果新利率低于原利率，则返回false，表示校验不通过；否则返回true，表示校验通过。
     */
    private boolean rateCheck(String uid, LendApplyBo lendApplyBo, ProcessContext<LendApplyCommitContext> processContext) {
        if (null == lendApplyBo.getBankRoute() || null == lendApplyBo.getBankRoute().getBankInfo()) {
            log.error("重转轻利率校验未通过: bankRoute null error! bizSerial-{}", lendApplyBo.getParentBizSerial());
            return true;
        }

        // 获取重路由的新资方利率
        BigDecimal newBankRate = queryReRouteBankRate(uid, lendApplyBo);

        // 获取用户原始轻资产利率，
        BigDecimal originBankRate = queryOriginBankRate(processContext, uid, lendApplyBo);

        // 比较新旧利率，如果新利率不高于（等于）原利率，则校验不通过，返回false
        if (originBankRate.compareTo(newBankRate) >= 0) {
            return false;
        }
        log.info("重转轻利率校验未通过: newBankRate-{},originBankRate-{}", newBankRate, originBankRate);
        lendEngineLogSupport.saveForH2LRateCheck(lendApplyBo.getStageOrderNo(), String.valueOf(newBankRate), String.valueOf(originBankRate));
        return true;
    }


    /**
     * 获取重路由后的资方利率
     * <p>
     * 本方法用于根据用户的UID和贷款申请信息，查询特定银行的年化费率。
     * 如果贷款申请信息中未包含银行的年化费率，或者年化费率为空或为0，
     * 则会调用其他方法查询用户的利率，并返回相应的年化费率。
     *
     * @param uid         用户的唯一标识符，用于查询用户的利率信息。
     * @param lendApplyBo 贷款申请信息，包含银行路由信息和年化费率等。
     * @return 返回特定银行的年化费率，以百分比形式表示。
     */
    private BigDecimal queryReRouteBankRate(String uid, LendApplyBo lendApplyBo) {
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.getBankRoute().getBankInfo();
        BigDecimal lightAnnualFeeRate = lendApplyBo.getBankRoute().getBankInfo().getAnnualFeeRate();
        // 策略吐出未授信的资方， lightAnnualFeeRate 为0 或者为空
        if (null == lightAnnualFeeRate || BigDecimal.ZERO.compareTo(lightAnnualFeeRate) == 0) {
            // 调用资金获取利率
            lightAnnualFeeRate = queryCustomerRate(uid, bankInfo.getBank());
        }
        BigDecimal result = lightAnnualFeeRate.multiply(new BigDecimal(100));
        if (BigDecimal.ZERO.compareTo(result) == 0) {
            log.warn("获取重路由后的资方利率为0异常: uid-{}", uid);
        }
        return result;
    }

    /**
     * 获取用户原始资方利率
     * <p>
     * 1 重转轻流程，获取的事重资产利率，
     * 2 轻资产轮询流程，获取的是轻资产利率
     *
     * @param processContext 流程上下文，包含当前业务流程的相关信息。
     * @param uid            用户ID，用于查询特定用户的利率信息。
     * @param lendApplyBo    贷款申请业务对象，包含贷款申请的详细信息。
     * @return 返回查询到的原始银行利率，以BigDecimal形式表示。
     */
    private BigDecimal queryOriginBankRate(ProcessContext<LendApplyCommitContext> processContext, String uid, LendApplyBo lendApplyBo) {
        BigDecimal result;
        // 尝试从重转轻流程获取
        Optional<String> rateStr = BizFlowContextUtils.getFactString(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_H_RATE);
        //  上下文里没有，从对象获取（代表 重资产-重转轻流程）
        String heavyRateStr = rateStr.orElseGet(lendApplyBo::getHeavyActualAnnualFeeRate);
        // 都没有代表 轻资产流程
        if (StringUtils.isEmpty(heavyRateStr)) {
            LendApplyCommitInput input = processContext.getRequestParam().getInput();
            BigDecimal customerRate = queryCustomerRate(uid, input.getBank());
            if (null == customerRate || BigDecimal.ZERO.compareTo(customerRate) == 0) {
                // 轻资产预借款授信失败，没有利率，默认35.99
                result = new BigDecimal("35.99");
            } else {
                result = customerRate.multiply(new BigDecimal(100));
            }
        } else {
            result = new BigDecimal(heavyRateStr);
        }
        if (result.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("获取用户原始资方利率为0异常: uid-{}", uid);
        }
        return result;
    }

    /**
     * 查询客户的贷款利率。
     * 通过客户的UID和银行代码，从银行网关查询客户的信用信息，提取其中的贷款利率。
     * 如果查询成功，返回贷款利率；如果查询失败或无结果，返回0
     * 案例：0.237600
     *
     * @param uid      客户的唯一标识符。
     * @param bankCode 银行的代码，用于指定查询的银行。
     * @return 客户的贷款利率，如果查询失败则为0。
     */
    private BigDecimal queryCustomerRate(String uid, String bankCode) {
        try {
            // 初始化信用信息数据传输对象，设置客户的UID和渠道（银行代码）。
            CreditInfoDto creditInfoDto = new CreditInfoDto();
            creditInfoDto.setUid(uid);
            creditInfoDto.setChannel(bankCode);

            // 调用银行网关代理服务查询客户的信用信息。
            CreditInfoMsg creditInfoMsg = bankGatewayProxyService.queryCreditInfo(creditInfoDto);
            // 如果查询结果不为空，则返回查询到的贷款利率。
            if (null != creditInfoMsg) {
                return creditInfoMsg.getFundInterestRate();
            }
        } catch (Exception e) {
            // 记录查询客户利率信息失败的日志。
            log.warn("查询客户轻资产对客利率信息失败: uid-{},bankCode-{}", uid, bankCode, e);
        }
        // 如果查询失败或无结果，返回0。
        return BigDecimal.ZERO;
    }

}