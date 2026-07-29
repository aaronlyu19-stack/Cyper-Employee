package cn.caijiajia.fundcore.service.standard.lend.fmbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.bo.lendcheck.LendBeforeCheckContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.lend.beforecheck.LendBeforeCheckHandler;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 富民银行,借款前检查当前可用额度是否大于本次借款金额
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutFmbankCheckLimitProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static final String LIMIT_CHECK_RESP_MSG = "超过可用额度，用户可用额度是%s，借款金额是%s";
    private static final String LIMIT_CHECK_RESP_CODE = "LIMIT_CHECK_001";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

    @Autowired
    private LendBeforeCheckHandler lendBeforeCheckHandler;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Override
    protected ProcessResult doProcessAction(ProcessContext processContext, LendTransBo context) {
        String uid = context.getUid();
        String bank = context.getBank();
        String bizSerial = context.getBizSerial();
        Integer lendAmount = context.getLendForm().getAmount();

        log.info("富民额度校验 start, uid={}, bank={}, bizSerial={}, lendAmount={}",
                uid, bank, bizSerial, lendAmount);

        //不在灰度内，走原有额度检查逻辑
        if (!standardGrayChecker.support(StandardBusinessTypeEnum.ADJUST_WHILE_LEND_GRAY.name(), context.getBank(), context.getUid(), context.getAssetId())) {
            LendBeforeCheckContext checkContext = new LendBeforeCheckContext();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(context.getCreditInfoCondition());
            checkContext.setCreditInfo(creditInfo);
            CheckResult checkResult = lendBeforeCheckHandler.check(context, checkContext);

            Integer creditAvailableLimit = Optional.ofNullable(creditInfo).map(CreditInfo::getCreditAvailableLimit).orElse(BigDecimal.ZERO.intValue());
            if (creditAvailableLimit < context.getLendForm().getAmount()) {
                checkResult =  CheckResult.builder()
                        .result(false)
                        .msg(String.format(LIMIT_CHECK_RESP_MSG, MoneyUtil.fen2Yuan(creditAvailableLimit), MoneyUtil.fen2Yuan(context.getLendForm().getAmount())))
                        .code(LIMIT_CHECK_RESP_CODE)
                        .build();
            }
            // 获取资方额度，与用户借款金额比较，如果不满足，就返回失败
            if (checkResult != null && !checkResult.getResult()) {
                processContext.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
                QuotaHandleResult result = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(checkResult.getMsg())
                        .retCode(checkResult.getCode())
                        .build();
                context.getLendProcess().setLendResult(result);
            }
            //不用走调额
            processContext.addFact("creditLimitEnoughToLend", YesNoEnum.YES.name());
            return createSuccessProcessResult();
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, context.getUid());
        dataJson.put(GwParamKeyConstant.DATA_JSON, context.getDataJson());
        dataJson.put(GwParamKeyConstant.BANK, context.getBank());
        CreditRealAccountResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUERY_REAL_ACCOUNT,
                dataJson.toJSONString(), CreditRealAccountResult.class);

        log.info("富民银行账户信息查询返回：{}", JSONObject.toJSONString(result));
        if (result != null && StatusEnum.SUCCESS == result.getStatus() && CreditStatusEnum.SUCCESS.toString().equals(result.getRealAccountStatus())) {
            //授信可用额度
            int creditAvailableLimit = result.getAvailableLimit().intValue();
            //在贷金额
            int balance = result.getBalance().intValue();
            //授信可用额度>借款金额，不用走调额
            if (creditAvailableLimit >= lendAmount) {
                processContext.addFact("creditLimitEnoughToLend", YesNoEnum.YES.name());
            } else {
                //需要走调额，调额金额为借款余额+在贷金额，放参数里
                processContext.addFact("creditLimitEnoughToLend", YesNoEnum.NO.name());
                context.getDataJson().put("creditLimitToAdjust", balance + lendAmount);
            }
        } else {
            log.warn("富民银行账户信息查询返回异常，{}", JSONObject.toJSONString(result));
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
