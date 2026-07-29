package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.accounting.common.constant.BusinessTypeEnum;
import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.riskbizcore.RiskAuditStatusMsg;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.constant.rediskey.RedisKey;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanXdCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.riskbizcore.RiskBizCoreSystemService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.riskbizcore.common.resp.OpenAccountResp;
import cn.caijiajia.riskbizcore.common.resp.RiskAuditStatusResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 通知小贷授信额度
 * 贷前：额度从风控获取
 * <p>
 * 贷中、调额：从额度中心获取
 *
 * @author 黄士民
 * @date 2024/9/4 11:38
 */
@Slf4j
@Service
public class FundStandardXdCreditLimitNotifyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private RiskBizCoreSystemService riskBizCoreSystemService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private FocusLoanXdCreditLimitService focusLoanXdCreditLimitService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String creditScene = lendTransBo.getDataJson().getString("creditScene");

        RiskAuditStatusMsg riskAuditStatusMsg = findAuditResult(creditScene, context.getFacts(), lendTransBo);

        // 贷中不用关注审核消息
        if (!CreditScene.LOAN_CENTRE.name().equals(creditScene) && riskAuditStatusMsg == null) {
            return createPausedProcessResult("未收到风控审核结果");
        }

        // 贷前拿风控给的额度，贷中/调额从额度系统获取额度
        List<CustomerLimitGroupLevelInfo> creditLimitList = getCreditLimitList(creditScene, riskAuditStatusMsg, lendTransBo);

        // 贷前/调额拿风控给的结果，贷中默认通过
        String hbHeavyStatus = getHbHeavyStatus(riskAuditStatusMsg, creditScene);

        // 只有审核通过，才需要额度信息
        if (creditLimitList.isEmpty() && CreditStatusEnum.ACCEPTED.name().equals(hbHeavyStatus)) {
            return createPausedProcessResult("客户额度获取异常");
        }

        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByBizSerial(lendTransBo.getBizSerial());

        CreditPortraitResult result = notifyFocusLoan(lendTransBo, creditScene, creditPortrait, creditLimitList, hbHeavyStatus);

        // 状态为成功或者失败，则继续往下走，否则继续提交
        if (result != null && BIZ_FINALLY_STATUS.contains(result.getStatus())) {
            lendTransBo.getLendProcess().setCreditPortraitResult(result);

            // 授信审核状态
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, result.getStatus());
            return createSuccessProcessResult();
        }
        LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_CREDIT_NOTIFY_XD_FAIL, lendTransBo.getUid(), creditScene);
        return createPausedProcessResult("客户额度通知失败，待重试");
    }
    /**
     * 获取客户额度
     * 贷前取风控给的额度
     * <p>
     * 贷中/调额，从还呗额度系统获取额度
     *
     * @param creditScene
     * @param riskAuditStatusMsg
     * @param lendTransBo
     * @return
     */
    private List<CustomerLimitGroupLevelInfo> getCreditLimitList(String creditScene, RiskAuditStatusMsg riskAuditStatusMsg, LendTransBo lendTransBo) {
        return CreditScene.LOAN_FRONT.name().equals(creditScene)
                ? buildRiskCreditLimit(riskAuditStatusMsg)
                : focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfoList(lendTransBo.getUid(), lendTransBo.getLendForm().getBizType());
    }

    /**
     * 获取还呗风控的审核状态
     * <p>
     * 贷前取贷前审核给的消息
     * 贷中默认通过
     * 调额取调额审核结果消息
     *
     * @param riskAuditStatusMsg
     * @param creditScene
     * @return
     */
    private String getHbHeavyStatus(RiskAuditStatusMsg riskAuditStatusMsg, String creditScene) {
        return CreditScene.LOAN_CENTRE.name().equals(creditScene)
                ? CreditStatusEnum.ACCEPTED.name()
                : riskAuditStatusMsg.getHeavyStatus();
    }

    /**
     * 通知小贷额度
     *
     * @param creditPortrait
     * @param creditLimitList
     * @param hbHeavyStatus
     * @return
     */
    private CreditPortraitResult notifyFocusLoan(LendTransBo lendTransBo,
                                                 String creditScene, CreditPortraitWithBLOBs creditPortrait,
                                                 List<CustomerLimitGroupLevelInfo> creditLimitList
            , String hbHeavyStatus) {
        // 请求网关的参数
        JSONObject paramJson = new JSONObject();
        paramJson.put(GwParamKeyConstant.APPLY_NO, creditPortrait.getApplyNo());
        paramJson.put("portraitApplyNo", lendTransBo.getLendProcess().getPortraitApplyNo());
        paramJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        paramJson.put("creditLimitList", creditLimitList);
        // 贷前拿风控给的结果，贷中/调额默认通过
        paramJson.put("status", hbHeavyStatus);
        paramJson.put(GwParamKeyConstant.OPEN_ID, creditPortrait.getRsv2());
        paramJson.put("creditScene", creditScene);

        return fundGatewayAdaptor.sendMsg(creditPortrait.getBank(),
                TransCodeEnum.CREDIT_APPLY_NOTICE, paramJson.toJSONString(), CreditPortraitResult.class);
    }

    /**
     * 贷前审核结果参数
     *
     * @param riskAuditStatusMsg
     * @return
     */
    private List<CustomerLimitGroupLevelInfo> buildRiskCreditLimit(RiskAuditStatusMsg riskAuditStatusMsg) {
        List<CustomerLimitGroupLevelInfo> creditAccount = new ArrayList<>();
        Set<String> businessTypeSet = new HashSet<>();
        if (CollectionUtils.isNotEmpty(riskAuditStatusMsg.getOpenAccountList())) {
            for (RiskAuditStatusMsg.Account account : riskAuditStatusMsg.getOpenAccountList()) {
                List<String> covertBusinessType = standardGrayChecker.covertBusinessType(account.getBusinessType());
                if (businessTypeSet.containsAll(covertBusinessType)) {
                    log.warn("{}已包含额度类型，跳过,{}", JSONObject.toJSONString(businessTypeSet), account.getBusinessType());
                    continue;
                }
                businessTypeSet.addAll(covertBusinessType);

                List<CustomerLimitGroupLevelInfo> customerLimitGroupLevelInfos = focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfoList(riskAuditStatusMsg.getUid(), account.getBusinessType());
                creditAccount.addAll(customerLimitGroupLevelInfos);

            }
        }
        return creditAccount;

    }

    /**
     * 等后续riskbizcore开发后再调用接口
     * <p>
     * RiskAuditStatusResp hbRiskAuditStatus = riskbizcoreFeignClient.getHbRiskAuditStatus(uid, bizSerial);
     *
     * @return 风控审核结果
     * @lendTransBo 上下游参数
     */
    private RiskAuditStatusMsg findAuditResult(String creditScene, Map<String, Object> facts, LendTransBo lendTransBo) {
        if (CreditScene.LOAN_CENTRE.name().equals(creditScene)) {
            // 贷中无需关注消息
            return null;
        }
        // 先获取缓存有没有数据，数据不存在调用接口查询
        String auditKey = String.format(RedisKey.FOCUS_LOAN_XD_CREDIT_REDIS_KEY, lendTransBo.getBank(), lendTransBo.getUid(), lendTransBo.getBizSerial());
        String auditResult = redisSerivce.get(auditKey);
        if (StringUtils.isNotBlank(auditResult)) {
            return JSONObject.parseObject(auditResult, RiskAuditStatusMsg.class);
        }

        // 贷前主动调用查询接口获取结果
        if (CreditScene.LOAN_FRONT.name().equals(creditScene)) {
            return queryLoanFrontResult(lendTransBo);
        }

        // 调额场景, 默认成功
        if (CreditScene.ADJUST_LIMIT.name().equals(creditScene)) {
            RiskAuditStatusMsg riskAuditStatusMsg = new RiskAuditStatusMsg();
            riskAuditStatusMsg.setHeavyStatus(CreditStatusEnum.ACCEPTED.name());
            return riskAuditStatusMsg;
        }

        return null;

    }


    /**
     * 获取贷前风控结果
     *
     * @param lendTransBo
     * @return
     */
    private RiskAuditStatusMsg queryLoanFrontResult(LendTransBo lendTransBo) {
        RiskAuditStatusResp hbRiskAuditStatus = riskBizCoreSystemService.getHbCreditAuditStatus(lendTransBo.getUid(), lendTransBo.getBizSerial());
        if (hbRiskAuditStatus != null && StringUtils.isNotBlank(hbRiskAuditStatus.getHeavyStatus())
                && !CreditStatusEnum.AUDITING.name().equals(hbRiskAuditStatus.getHeavyStatus())) {
            RiskAuditStatusMsg riskAuditStatusMsg = new RiskAuditStatusMsg();
            BeanUtils.copyProperties(hbRiskAuditStatus, riskAuditStatusMsg);
            // 开户列表
            if (CollectionUtils.isNotEmpty(hbRiskAuditStatus.getOpenAccountList())) {
                riskAuditStatusMsg.setOpenAccountList(covertAccount(hbRiskAuditStatus.getOpenAccountList()));
            } else {
                // 如果贷前额度风控没有传，默认查cash额度即可
                RiskAuditStatusMsg.Account account = new RiskAuditStatusMsg.Account();
                account.setBusinessType(BusinessTypeEnum.CASH.name());
                riskAuditStatusMsg.setOpenAccountList(Lists.newArrayList(account));
            }
            return riskAuditStatusMsg;
        }
        return null;
    }

    private List<RiskAuditStatusMsg.Account> covertAccount(List<OpenAccountResp> openAccountList) {
        List<RiskAuditStatusMsg.Account> accounts = new ArrayList<>();
        for (OpenAccountResp openAccount : openAccountList) {
            RiskAuditStatusMsg.Account account = new RiskAuditStatusMsg.Account();
            BeanUtils.copyProperties(openAccount, account);
            accounts.add(account);

        }
        return accounts;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
