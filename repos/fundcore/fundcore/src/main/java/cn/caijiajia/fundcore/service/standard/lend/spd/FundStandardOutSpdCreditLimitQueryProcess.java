package cn.caijiajia.fundcore.service.standard.lend.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.config.ConfigConstant.FUND_CREDIT_LIMIT_QUERY_OUT_TIME;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.CUST_LIMIT_ACTIVE_STATUS;

/**
 * @author admin
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSpdCreditLimitQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private Configs configs;

    private static final String CACHE_QUERY_TIMEOUT_KEY = "fundcore_spdbank_limit_query_%s";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行
        String bank = lendForm.getBank();

        // 获取序列号并保存到数据库中
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        if (creditApplyNo == null) {
            CreditInfoWithBLOBs creditInfoWithBLOBs = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            creditApplyNo = creditInfoWithBLOBs.getRsv1();
            lendTransBo.getLendProcess().setCreditApplyNo(creditApplyNo);
            lendTransBo.getLendProcess().setCreditResult(
                    CreditApplyResult.builder().creditNo(creditInfoWithBLOBs.getCreditNo())
                            .certNo(creditInfoWithBLOBs.getCertNo())
                            .creditContractNo(creditInfoWithBLOBs.getCertNo())
                            .applyNo(creditInfoWithBLOBs.getRsv1()).build());
        }
        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                .uid(uid).orderNo(orderNo).bank(bank).applyNo(creditApplyNo)
                .amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                .linkedTransferReq(lendTransBo.getTransferSeq())
                .applyDt(new Date())
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();

        CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(creditApplyInfo), CreditApplyResult.class);
        if (creditApplyResult == null) {
            return createPausedProcessResult("浦发额度信息查询异常，请重试", true);
        }

        if (AccountStatusEnum.NORMAL.getCode().equals(creditApplyResult.getAccountStatus())) {
            processContext.addFact(DecisionInputConstant.ACCOUNT_ACTIVE_STATUS, AccountStatusEnum.NORMAL);

            updateCreditResult(lendTransBo, creditApplyResult);

            if (creditApplyResult.getAvailLimitAmt() != null
                    && lendForm.getAmount() != null
                    && creditApplyResult.getAvailLimitAmt().compareTo(lendForm.getAmount()) < 0) {
                processContext.addFact(DecisionInputConstant.ACCOUNT_ACTIVE_STATUS, AccountStatusEnum.PERMANENT_FREEZE);
            }
        } else if (AccountStatusEnum.TEMPORARY_FREEZE.getCode().equals(creditApplyResult.getAccountStatus())) {
            processContext.addFact(DecisionInputConstant.ACCOUNT_ACTIVE_STATUS, AccountStatusEnum.TEMPORARY_FREEZE);
            if (StatusEnum.FAILED.name().equals(MapUtils.getString(processContext.getFacts(), CUST_LIMIT_ACTIVE_STATUS))) {
                processContext.addFact(DecisionInputConstant.ACCOUNT_ACTIVE_STATUS, AccountStatusEnum.PERMANENT_FREEZE);
            }
            // 如果超过指定时间限制，则判定为永久冻结，并结束
            boolean ifOver = overTime(lendTransBo);
            if (ifOver) {
                processContext.addFact(DecisionInputConstant.ACCOUNT_ACTIVE_STATUS, AccountStatusEnum.PERMANENT_FREEZE);
                return createSuccessProcessResult();
            }
            if (StatusEnum.PROCESS.name().equals(MapUtils.getString(processContext.getFacts(), CUST_LIMIT_ACTIVE_STATUS))) {
                return createPausedProcessResult("浦发额度信息查询处理中", true);
            }
        } else {
            processContext.addFact(DecisionInputConstant.ACCOUNT_ACTIVE_STATUS, AccountStatusEnum.PERMANENT_FREEZE);
        }

        return createSuccessProcessResult();

    }

    private void updateCreditResult(LendTransBo lendTransBo, CreditApplyResult creditApplyResult) {
        // 更新授信表状态
        creditInfoService.updateSpdbCreditLimitInfo(creditApplyResult, lendTransBo);
    }

    /**
     * 默认授信额度查询超时时间
     */
    private static final int DEFAULT_TIMEOUT_MINUTE = 10;

    /**
     *
     * @param lendTransBo
     * @return
     */
    private boolean overTime(LendTransBo lendTransBo) {
        try {
            String cacheKey = String.format(CACHE_QUERY_TIMEOUT_KEY, lendTransBo.getBizSerial());
            String limitTime = redisSerivce.get(cacheKey);
            if (StringUtils.isBlank(limitTime)) {
                redisSerivce.set(cacheKey, DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS), 1, TimeUnit.HOURS);
                return false;
            }
            Date date = DateUtils.stringToDate(limitTime, DateStyle.YYYY_MM_DD_HH_MM_SS);
            int minuteDiff = DateUtils.getMinuteDiff(date, new Date());
            Map<String, Object> bank2Properties = configs.getBankProperties().get(lendTransBo.getBank());
            int queryTimeoutMinutes = DEFAULT_TIMEOUT_MINUTE;
            if (bank2Properties != null && bank2Properties.get(FUND_CREDIT_LIMIT_QUERY_OUT_TIME) != null) {
                queryTimeoutMinutes = Integer.parseInt(bank2Properties.get(FUND_CREDIT_LIMIT_QUERY_OUT_TIME).toString());
            }
            return minuteDiff > queryTimeoutMinutes;
        } catch (Exception e) {
            log.warn("判断超时时间异常,{}", lendTransBo.getBizSerial(), e);
            return false;
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
