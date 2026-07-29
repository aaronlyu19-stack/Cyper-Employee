package cn.caijiajia.fundcore.service.focusloan.creditscene;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditQueryReq;
import cn.caijiajia.bankgateway.common.resp.focusloan.CreditResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.riskbizcore.RiskLoanAuditResp;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.service.focusloan.AbstractFocusLoanService;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanSynSubmitCreditService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 贷中处理中流程
 *
 * @author 黄士民
 * @date 2024/8/29 17:23
 */
@Slf4j
@Service
public class FocusLoanCenterService extends AbstractFocusLoanService {


    @Autowired
    private FocusLoanSynSubmitCreditService synSubmitCreditService;
    @Override
    public CreditScene getCreditScene() {
        return CreditScene.LOAN_CENTRE;
    }

    /**
     * 贷中提审流程
     * 授信不存在，新增记录，创建FBP订单数据
     * 1.创建上下文
     * 2.从realrisk获取订单结清信息，填充到上下文
     * 3.根据产品获取共享组
     * 4.查询授信表
     * 5.判断授信记录是否存在，不存在则走授信，存在则走FBP放款流程
     *
     * @param creditForm 请求参数
     * @return
     */
    @Override
    public CreditResp handlerCredit(CreditForm creditForm) {
        // 金额期次产品从风控获取
        RiskLoanAuditResp riskLoanAuditResp = queryLoanAuditBo(creditForm.getBizSerial());
        // 如果返回为空。返回失败
        if (riskLoanAuditResp == null) {
            return buildFailedResp("获取风控订单信息异常");
        }


        LendTransBo lendTransBo = buildlendTransBo(creditForm);
        // 设置贷中借款金额信息
        covertLoanAuditParam(creditForm, lendTransBo, riskLoanAuditResp);
        CreditInfo creditInfo = queryCreditInfo(lendTransBo, lendTransBo.getLendForm().getBizType());

        CreditResp creditResp = queryFocusLoanXdUid(creditForm, creditInfo);

        // 直接查FBP订单即可
        if (StringUtils.isBlank(creditResp.getFundCreditNo()) || hasOrderExist(creditForm.getBizSerial())) {
            return creditResp;
        }

        boolean centreNeedCredit = checkLoanCentreNeedCredit(lendTransBo, creditInfo, creditResp.getFundCreditNo());

        // 假小贷传订单应创建时间
        lendTransBo.getDataJson().put("xdLoanOrderCreatedAt", new Date());

        BizSupportEnum bizSupportEnum = centreNeedCredit ? BizSupportEnum.CREDIT : BizSupportEnum.LEND;

        // 创建FBP订单
        createStageOrder(lendTransBo, creditForm);
        createTransLog(lendTransBo, creditForm);
        lendTransBo.setBizSupport(bizSupportEnum);
        Map<String, Object> facts = buildFacts(creditForm, centreNeedCredit);
        facts.put("bank", lendTransBo.getLendForm().getBank());
        facts.put("assetId", lendTransBo.getLendForm().getAssetId());
        facts.put("uid", Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));
        // 创建业务流
        createBizFlow(lendTransBo, facts);

        return creditResp;
    }

    @Override
    public CreditResp handlerSynCredit(CreditForm creditForm) {
        return synSubmitCreditService.loanCenterSynSubmitCredit(creditForm);
    }

    /**
     * 风险会存在，优先走资方放款成功后，重新进到了空跑策略中，策略会走小贷查资信。这个时候订单已经有了结果了，需要判断是否已经存在相同订单号的流水
     *
     * @param bizSerial
     * @return
     */
    private boolean hasOrderExist(String bizSerial) {
        if (stageOrderService.getStageOrderByOrderAndFund(bizSerial, null) != null) {
            log.info("已存在相同订单号的流水:{}", bizSerial);
            return true;
        }
        return false;
    }

    /**
     * 创建交易记录
     *
     * @param lendTransBo
     * @param creditForm
     */
    private void createTransLog(LendTransBo lendTransBo, CreditForm creditForm) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(lendTransBo.getBizSerial());
        transLog.setTransType(TranType.LEND.toString());
        transLog.setSubTransType(BankEnum.FOCUS_PETTY_LOAN.name() + "_" + TranType.LEND.toString());
        transLog.setStageOrderNo(lendTransBo.getStageOrderNo());
        transLog.setResult(StageOrderStatus.UNKNOWN.name());
        transLog.setUid(lendTransBo.getUid());
        transLog.setAmount(lendTransBo.getLendForm().getAmount());
        transLog.setTryNo("0");
        transLog.setBank(BankEnum.FOCUS_PETTY_LOAN.name());
        transLog.setAssetId(BankEnum.FOCUS_PETTY_LOAN.name());
        transLogService.insertSelective(transLog);
    }

    /**
     * 校验贷中是否需要走授信
     *
     * @param lendTransBo
     * @return
     */
    private boolean checkLoanCentreNeedCredit(LendTransBo lendTransBo, CreditInfo creditInfo, String xdUid) {
        // 判断授信记录是否存在
        boolean needCreditApply = false;
        if (creditInfo == null) {
            // 新增提审记录
            createCreditPortrait(lendTransBo,xdUid);
            needCreditApply = true;
        }

        return needCreditApply;
    }

    /**
     * 获取借款的提交参数，填充到借款的上下文中
     *
     * @param creditForm
     * @param lendTransBo
     * @param riskLoanAuditResp
     */
    private void covertLoanAuditParam(CreditForm creditForm, LendTransBo lendTransBo, RiskLoanAuditResp riskLoanAuditResp) {
        LendForm lendForm = lendTransBo.getLendForm();
        String assetId = standardGrayChecker.queryAssetIdByValue(lendForm.getBank(), riskLoanAuditResp.getBusinessType());
        lendTransBo.setAssetId(assetId);
        // 订单号
        lendForm.setStageOrderNo(creditForm.getBizSerial());
        // 借款金额
        lendForm.setAmount(riskLoanAuditResp.getAmount());
        // 期次
        lendForm.setTotalStage(riskLoanAuditResp.getStage());
        // 产品类型
        lendForm.setBizType(riskLoanAuditResp.getBusinessType());
        // 流水号
        lendForm.setBizSerial(UUID.randomUUID().toString());
        // 资金包
        lendForm.setAssetId(assetId);
    }

    /**
     * 贷中的查询接口
     * 1.查询业务流参数
     * 2.判断参数是否包含了资方的loanNo
     * 2.1.包含直接返回上游小贷订单号
     * 2.2.不包含，返回处理中
     *
     * @param creditQueryReq 请求参数
     * @return
     */
    @Override
    public CreditResp queryCredit(CreditQueryReq creditQueryReq) {
        // FBP订单和真实订单都需要查，有可能还没到更新fund那一个逻辑
        StageOrder focusLoanOrder = stageOrderService.getStageOrderByOrderAndFund(creditQueryReq.getBizSerial(), BankEnum.FOCUS_LOAN_XD.name());
        if (focusLoanOrder != null) {
            return buildProcessResp();
        }

        StageOrder pettyOrder = stageOrderService.getStageOrderByOrderAndFund(creditQueryReq.getBizSerial(), BankEnum.FOCUS_PETTY_LOAN.name());
        if (pettyOrder == null) {
            return buildResultResp(null);
        }

        // 资方借据号存在，就可以直接返回
        if (StringUtils.isNotBlank(pettyOrder.getLoanReceiptNo())) {
            String shareGroup = standardGrayChecker.queryShareGroup(BankEnum.FOCUS_LOAN_XD.name(), pettyOrder.getBizType());
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(pettyOrder.getUid(), BankEnum.FOCUS_LOAN_XD.name(), null, shareGroup);
            CreditResp creditResp = new CreditResp();
            creditResp.setCreditStatus(CreditPortraitStatusEnum.UNKNOWN.name());
            // 只要有小贷uid，就返回成功
            if (StringUtils.isNotBlank(creditInfo.getCreditNo())) {
                creditResp.setCreditStatus(CreditPortraitStatusEnum.SUCCESS.name());
                // 小贷客户编号
                creditResp.setFundCreditNo(creditInfo.getCreditNo());
            }

            return creditResp;
        }

        return buildProcessResp();
    }

    /**
     * 创建订单
     *
     * @param lendTransBo
     */
    private void createStageOrder(LendTransBo lendTransBo, CreditForm creditForm) {
        LendForm form = lendTransBo.getLendForm();
        StageOrder stageOrder = new StageOrder();

        // 还呗订单号，贷中就是bizSerial
        stageOrder.setStageOrderNo(creditForm.getBizSerial());
        // 借款金额
        stageOrder.setAmount(form.getAmount());
        // 分期期数
        stageOrder.setTotalStage(form.getTotalStage());
        // 用户ID
        stageOrder.setUid(form.getUid());
        // 还呗状态
        stageOrder.setHbStatus(StagePlanStatusEnum.UNKNOWN.name());
        // 资方状态
        stageOrder.setFundStatus(StagePlanStatusEnum.UNKNOWN.name());
        // 资金方
        stageOrder.setFund(BankEnum.FOCUS_PETTY_LOAN.name());
        // 业务类型
        stageOrder.setBizType(form.getBizType());
        // 借款请求序号
        stageOrder.setBizSerial(form.getBizSerial());
        // 资方的业务类型
        stageOrder.setAssetId(BankEnum.FOCUS_PETTY_LOAN.name());
        stageOrder.setTransSerial(lendTransBo.getLendProcess().getApplyNo());

        stageOrderService.insertSelective(stageOrder);

    }
}
