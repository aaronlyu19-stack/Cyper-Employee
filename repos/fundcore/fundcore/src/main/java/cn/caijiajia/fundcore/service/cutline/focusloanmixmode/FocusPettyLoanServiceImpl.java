package cn.caijiajia.fundcore.service.cutline.focusloanmixmode;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.creditfront.common.enums.ThirdGwEnum;
import cn.caijiajia.creditfront.common.req.FrontReq;
import cn.caijiajia.creditfront.common.resp.FrontResp;
import cn.caijiajia.creditfront.feign.CreditFrontFeignClient;
import cn.caijiajia.feignclient.focusloanengine.FocusLoanCutLineClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.cutline.ApplyLendObtainDataBo;
import cn.caijiajia.fundcore.bo.cutline.focusloan.ApplyCreditInfoBo;
import cn.caijiajia.fundcore.bo.cutline.focusloan.CreditInfoResp;
import cn.caijiajia.fundcore.bo.cutline.le.ApplyLendBo;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.ApplyLendReq;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.ApplyLendResp;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.LendQueryResultReq;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.cutline.CutLineErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cutline.ApplyCreditStatusEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineResponseCode;
import cn.caijiajia.fundcore.service.cutline.ICommonCutLineModeService;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.cutline.FocusPettyLoanCreditAccountAssistService;
import cn.caijiajia.fundriskbizcore.common.req.LbRiskAuditReq;
import cn.caijiajia.fundriskbizcore.common.resp.LbRiskAuditResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.ErrorResponse.RESPONSE_BLANK_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.RESPONSE_BLANK_MSG;

/**
 * 断直连假小贷
 *
 * @Author chenyeting
 * @Date 2022-11-18
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.FOCUS_PETTY_LOAN, cutLineMode = CutLineConstant.CUT_LINE_FOCUS_LOAN_MIX_MODE)
public class FocusPettyLoanServiceImpl implements ICommonCutLineModeService {
    @Autowired
    private FocusLoanCutLineClient focusLoanCutLineClient;

    @Autowired
    private CreditFrontFeignClient creditFrontFeignClient;

    @Autowired
    private FocusPettyLoanCreditAccountAssistService focusPettyLoanCreditAccountAssistService;

    /**
     * 授信申请
     *
     * @param lendForm        表单数据
     * @param creditApplyInfo 授信申请基本信息
     * @return 授信申请返回结果
     */
    @Override
    public CreditApplyResult applyCredit(LendForm lendForm, CreditApplyInfoBo creditApplyInfo) {
        JSONObject dataJson = creditApplyInfo.getDataJson();
        if (dataJson == null) {
            log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_PARAMS);
            return null;
        }

        // 向focusloan申请授信 构建结果
        ApplyCreditInfoBo applyCreditInfoBo = focusPettyLoanCreditAccountAssistService.getApplyCreditDataFromAc(JSON.toJSONString(dataJson.get(CutLineConstant.PARAMS)));

        // 参数为空则挂起
        if (applyCreditInfoBo == null) {
            log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_PARAMS);
            return null;
        }

        //creditFrontFeignClient.fundCredit()


        // 构建请求
        LbRiskAuditResp lbRiskAuditResp = focusLoanCutLineClient.applyAudit(LbRiskAuditReq.builder()
                .applyChannel(applyCreditInfoBo.getApplyChannel())
                .applyCompleteAt(applyCreditInfoBo.getApplyCompleteAt())
                .auditStage(applyCreditInfoBo.getAuditStage())
                .creditType(applyCreditInfoBo.getCreditType())
                .businessMode(applyCreditInfoBo.getBusinessMode())
                .executeMode(applyCreditInfoBo.getExecuteMode())
                .lawId(applyCreditInfoBo.getLawId())
                .uid(applyCreditInfoBo.getUid())
                .extInfo(applyCreditInfoBo.getExtInfo())
                .lbScene(applyCreditInfoBo.getLbScene())
                .product(applyCreditInfoBo.getProduct())
                .template(applyCreditInfoBo.getTemplate())
                .build());

        // 结果为空则挂起
        if (lbRiskAuditResp == null) {
            log.warn(CutLineErrorResponse.ERROR_MSG_BY_APPLY_CREDIT_RESP_EMPTY);
            return null;
        }

        return CreditApplyResult.builder()
                .uid(lendForm.getUid()).bank(lendForm.getBank())
                .applyNo(creditApplyInfo.getApplyNo()).status(StatusEnum.PROCESS)
                .build();
    }

    /**
     * 授信申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    @Override
    public CreditApplyResult queryCreditApply(CreditApplyInfoBo creditApplyInfoBo) {

        String uid = creditApplyInfoBo.getUid();
        String bank = creditApplyInfoBo.getBank();
        String applyNo = creditApplyInfoBo.getApplyNo();

        JSONObject dataJson = creditApplyInfoBo.getDataJson();
        // 扩展参数如果为空 置为失败并添加失败原因
        if (dataJson == null) {
            log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_PARAMS);
            return CreditApplyResult.builder()
                    .uid(uid).bank(bank)
                    .applyNo(applyNo).status(StatusEnum.FAIL)
                    .retCode(CutLineResponseCode.CODE_000001.getCode())
                    .retMsg(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_PARAMS)
                    .build();
        }

        // 调fosunLoan接口查询最新额度
        CreditInfoResp creditInfoFromFocusLoan = focusPettyLoanCreditAccountAssistService.getCreditInfoFromFocusLoan(JSON.toJSONString(dataJson.get(CutLineConstant.PARAMS)), false);

        // 结果报错或者结果为空 则卡单
        if (creditInfoFromFocusLoan == null) {
            log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_CREDIT_RESP_EMPTY);
            return CreditApplyResult.builder().uid(uid).bank(bank).applyNo(applyNo)
                    .status(StatusEnum.PROCESS)
                    .retCode(String.valueOf(RESPONSE_BLANK_CODE))
                    .retMsg(String.format(RESPONSE_BLANK_MSG, creditApplyInfoBo.getBank()))
                    .build();
        }


        // 成功
        if (ApplyCreditStatusEnum.ACCEPTED.name().equals(creditInfoFromFocusLoan.getAuditStatus())) {
            return CreditApplyResult.builder().uid(uid).bank(bank).applyNo(applyNo)
                    .availLimitAmt(Objects.nonNull(creditInfoFromFocusLoan.getFinalResult()) && StringUtils.isNotBlank(creditInfoFromFocusLoan.getFinalResult().getLimit()) ? Integer.parseInt(creditInfoFromFocusLoan.getFinalResult().getLimit()) * 100 : 0)
                    .limitAmt(Objects.nonNull(creditInfoFromFocusLoan.getFinalResult()) && StringUtils.isNotBlank(creditInfoFromFocusLoan.getFinalResult().getLimit()) ? Integer.parseInt(creditInfoFromFocusLoan.getFinalResult().getLimit()) * 100 : 0)
                    .retMsg(JSON.toJSONString(creditInfoFromFocusLoan.getOuts()))
                    .status(StatusEnum.SUCCESS)
                    .build();
        }

        // 失败存返回的授信数据
        if (ApplyCreditStatusEnum.DENIED.name().equals(creditInfoFromFocusLoan.getAuditStatus())
                || ApplyCreditStatusEnum.NOT_FOUND.name().equals(creditInfoFromFocusLoan.getAuditStatus())
                || ApplyCreditStatusEnum.FAILED.name().equals(creditInfoFromFocusLoan.getAuditStatus())) {
            return CreditApplyResult.builder().uid(uid).bank(bank).applyNo(applyNo)
                    .status(StatusEnum.FAIL)
                    .retCode(CutLineResponseCode.CODE_000001.getCode())
                    .retMsg(Objects.nonNull(creditInfoFromFocusLoan.getOuts()) ? JSON.toJSONString(CreditApplyResult.builder().retMsg(JSON.toJSONString(creditInfoFromFocusLoan.getOuts())).build()) : StringUtils.isBlank(creditInfoFromFocusLoan.getReason()) ? CutLineErrorResponse.FAILED_MSG_BY_QUERY_CREDIT_RESULT : creditInfoFromFocusLoan.getReason())
                    .build();
        }

        // 通过focusLoan进行授信结果查询 RetMsg retCode字段没有
        return CreditApplyResult.builder()
                .uid(uid).bank(bank)
                .applyNo(applyNo).status(StatusEnum.PROCESS)
                .build();
    }

    /**
     * 断直连小贷额度支用
     *
     * @param lendForm          额度支用请求参数
     * @param quotaHandleInfoBo 额度支用参数
     * @return
     */
    @Override
    public QuotaHandleResult handleQuota(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo) {
        try {
            // 获取放款申请数据
            ApplyLendBo applyLendBo = JSON.parseObject(JSON.toJSONString(lendForm.getExtField()), ApplyLendBo.class);

            // 体系化取数结果
            JSONObject jsonObject = quotaHandleInfoBo.getDataJson();

            // 风险资信前置系统放款审核
            FrontResp frontResp = creditFrontFeignClient.fundCredit(buildCreditFrontReq(lendForm.getUid(), lendForm.getLoanLifeToken(), CutLineConstant.CF_FC001,
                    buildApplyLendReq(lendForm, applyLendBo, jsonObject)));

            // 申请成功
            if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode())) {
                return QuotaHandleResult.builder()
                        .retCode(frontResp.getResponseCode())
                        .retMsg(frontResp.getResponseMsg())
                        .cutLineBizSerial(lendForm.getBizSerial())
                        .build();
            }

            // 征信前置调用返回失败
            return QuotaHandleResult.builder()
                    .retCode(CutLineResponseCode.CODE_000001.getCode())
                    .retMsg(Objects.isNull(frontResp) ? CutLineErrorResponse.ERROR_MSG_BY_CREDIT_FRONT : frontResp.getResponseMsg())
                    .cutLineBizSerial(lendForm.getBizSerial())
                    .build();
        } catch (Exception e) {
            // 异常直接失败
            log.warn(CutLineErrorResponse.EXCEPTION_MSG_BY_CREDIT_FRONT, e);
            return QuotaHandleResult.builder()
                    .retCode(CutLineResponseCode.CODE_000001.getCode())
                    .retMsg(CutLineErrorResponse.EXCEPTION_MSG_BY_CREDIT_FRONT)
                    .build();
        }
    }

    /**
     * 假小贷放款结果查询
     *
     * @param quotaHandleQueryBo
     * @return
     */
    @Override
    public QuotaHandleResult queryLendResult(QuotaHandleQueryBo quotaHandleQueryBo) {
        try {
            // 获取借款申请的结果
            QuotaHandleResult quotaHandleResult = quotaHandleQueryBo.getQuotaHandleResult();

            // 如果是借款申请异常
            if (CutLineErrorResponse.EXCEPTION_MSG_BY_CREDIT_FRONT.equals(quotaHandleResult.getRetMsg())) {
                return QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(quotaHandleResult.getRetMsg())
                        .build();
            }

            //调用creditFront查询放款结果
            FrontReq frontReq = buildCreditFrontReq(quotaHandleQueryBo.getUid()
                    , quotaHandleQueryBo.getLendForm().getLoanLifeToken(), CutLineConstant.CF_FC002, LendQueryResultReq.builder()
                            .assetId(quotaHandleQueryBo.getLendForm().getAssetId())
                            .fund(quotaHandleQueryBo.getLendForm().getBank())
                            .stageOrderNo(quotaHandleQueryBo.getOrderNo())
                            .bizSerial(quotaHandleResult.getCutLineBizSerial())
                            .build());

            FrontResp frontResp = creditFrontFeignClient.queryResult(frontReq);
            // 接口调用成功
            if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode())) {
                ApplyLendResp applyLendResp = JSON.parseObject(JSON.toJSONString(frontResp.getOuts()), ApplyLendResp.class);

                // todo 先判断审核结果再判断放款结果 如果未到终态 需要暂停bizFlow
                if (Objects.isNull(applyLendResp)) {
                    log.warn("查询放款结果为空,uid:{},orderNo:{}", quotaHandleQueryBo.getUid(), quotaHandleQueryBo.getOrderNo());
                    return QuotaHandleResult.builder()
                            .status(StatusEnum.PROCESS)
                            .retMsg(String.format(CutLineErrorResponse.EXCEPTION_MSG_BY_QUERY_LEND_RESULT_EMPTY, quotaHandleQueryBo.getLendForm().getCutLineMode()))
                            .build();
                }

                StatusEnum statusEnum = StatusEnum.PROCESS;
                // 审核状态非UNKNOWN 都直接至为终态
                if (!TransResultStatus.UNKNOWN.name().equals(applyLendResp.getAuditStatus())) {
                    return QuotaHandleResult.builder()
                            // todo 状态后续以资方状态为准
                            .status(TransResultStatus.UNKNOWN.name().equals(applyLendResp.getOrderStatus()) ? statusEnum : StatusEnum.FAIL)
                            .cutLineMode(quotaHandleQueryBo.getLendForm().getCutLineMode())
                            .executeMode(quotaHandleQueryBo.getLendForm().getExecuteMode())
                            .applyLendResp(applyLendResp)
                            .orderNo(quotaHandleQueryBo.getOrderNo())
                            .retMsg(applyLendResp.getMessage())
                            .retCode(frontResp.getResponseCode())
                            .build();
                }

                // 挂起
                return QuotaHandleResult.builder()
                        .status(statusEnum)
                        .retMsg(applyLendResp.getMessage())
                        .retCode(frontResp.getResponseCode())
                        .build();
            } else {
                log.warn(CutLineErrorResponse.ERROR_MSG_BY_QUERY_LEND_RESP_EMPTY);
                return QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS)
                        .retMsg(CutLineErrorResponse.ERROR_MSG_BY_QUERY_LEND_RESP_EMPTY)
                        .build();
            }
        } catch (Exception e) {
            log.warn(CutLineErrorResponse.EXCEPTION_MSG_BY_QUERY_LEND_RESULT, e);
            return QuotaHandleResult.builder()
                    .status(StatusEnum.PROCESS)
                    .retMsg(String.format(CutLineErrorResponse.EXCEPTION_MSG_BY_QUERY_LEND_RESULT, quotaHandleQueryBo.getLendForm().getCutLineMode()))
                    .build();
        }
    }

    /**
     * 构建征信前置贷中二审req
     *
     * @param uid          用户id
     * @param bizSerialNo  业务流水号
     * @param businessCode 业务编号
     * @param object       需要透传的对象
     * @return 构建征信前置贷中二审req
     */
    public FrontReq buildCreditFrontReq(String uid, String bizSerialNo, String businessCode, Object object) {
        FrontReq frontReq = new FrontReq();
        // 业务序列号 订单号
        frontReq.setBizSerialNo(bizSerialNo);
        // 请求序列号
        frontReq.setReqSerialNo(UUID.randomUUID().toString());
        frontReq.setUid(uid);
        // 业务类型 由征信前置提供
        frontReq.setBusinessCode(businessCode);
        frontReq.setThirdGwCode(ThirdGwEnum.PD);
        // 透传的参数
        frontReq.setFacts(JSONObject.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
        }));
        return frontReq;
    }


    /**
     * applyLendBo和ApplyLendReq的转换
     *
     * @param lendForm    放款请求参数
     * @param applyLendBo 请求bo
     * @param jsonObject  放款体系化取数json
     * @return 转换的ApplyLendReq
     */
    private ApplyLendReq buildApplyLendReq(LendForm lendForm, ApplyLendBo applyLendBo, JSONObject jsonObject) {
        ApplyLendReq applyLendReq = new ApplyLendReq();
        applyLendReq.setFund(lendForm.getBank());
        applyLendReq.setAssetId(lendForm.getAssetId());
        applyLendReq.setLendCardNo(lendForm.getDebitCardNo());
        applyLendReq.setAmount(lendForm.getAmount());
        applyLendReq.setBusinessMode(lendForm.getCutLineMode());
        applyLendReq.setExecuteMode(lendForm.getExecuteMode());
        applyLendReq.setLoanUse(lendForm.getComUseType());
        applyLendReq.setStage(lendForm.getTotalStage());
        applyLendReq.setOrderNo(lendForm.getStageOrderNo());
        applyLendReq.setChannel(lendForm.getLendSource());

        // 业务流水号用le的bizSerial
        applyLendReq.setBizSerial(lendForm.getBizSerial());
        applyLendReq.setProduct(applyLendBo.getProductCd());
        applyLendReq.setAnnualFeeRate(lendForm.getAnnualFeeRate());
        applyLendReq.setFirstLend(applyLendBo.getIsFirstLend());
        applyLendReq.setCutLineCreditParam(applyLendBo.getCutLineCreditParam());
        applyLendReq.setLoanLifeToken(lendForm.getLoanLifeToken());

        // 体系化结果
        ApplyLendObtainDataBo applyLendObtainDataBo = JSONObject.parseObject(JSON.toJSONString(jsonObject), ApplyLendObtainDataBo.class);

        // 借款卡从体系化结果中取数
        applyLendReq.setLendCardBo(Objects.isNull(applyLendObtainDataBo.getCard()) ? Maps.newHashMap() : JSON.parseObject(JSON.toJSONString(
                ApplyLendReq.LendCardBo.builder()
                        .bankName(applyLendObtainDataBo.getCard().getBankName())
                        .cardName(applyLendObtainDataBo.getCard().getCardName())
                        .cardNo(applyLendObtainDataBo.getCard().getCardNo())
                        .name(applyLendObtainDataBo.getCard().getUname())
                        .mobile(applyLendObtainDataBo.getCard().getMobile())
                        .build()), new TypeReference<Map<String, Object>>() {
        }));

        // 用户信息
        applyLendReq.setUserInfo(Objects.isNull(applyLendObtainDataBo.getUserApplyInfoResp()) ? Maps.newHashMap() : JSON.parseObject(JSON.toJSONString(ApplyLendReq
                .UserInfo.builder()
                .uid(lendForm.getUid())
                .address(applyLendObtainDataBo.getUserApplyInfoResp().getAddress())
                .cjjId(applyLendObtainDataBo.getUserApplyInfoResp().getCjjId())
                .closeMobile(applyLendObtainDataBo.getUserApplyInfoResp().getCloseMobile())
                .closeName(applyLendObtainDataBo.getUserApplyInfoResp().getCloseName())
                .commonMobile(applyLendObtainDataBo.getUserApplyInfoResp().getCommonMobile())
                .commonName(applyLendObtainDataBo.getUserApplyInfoResp().getCommonName())
                .email(applyLendObtainDataBo.getUserApplyInfoResp().getEmail())
                .idAddress(applyLendObtainDataBo.getUserApplyInfoResp().getIdentAddress())
                .userMobile(applyLendObtainDataBo.getUserApplyInfoResp().getMobile())
                .userName(applyLendObtainDataBo.getUserApplyInfoResp().getName())
                .idNo(applyLendObtainDataBo.getUserApplyInfoResp().getIdentificationNo())
                .cardValidDateBegin(applyLendObtainDataBo.getUserApplyInfoResp().getCardValidDateBegin())
                .cardValidDateEnd(applyLendObtainDataBo.getUserApplyInfoResp().getCardValidDateEnd())
                .sex(applyLendObtainDataBo.getUserApplyInfoResp().getSex())
                .nation(applyLendObtainDataBo.getUserApplyInfoResp().getNation())
                .customerLimit(lendForm.getLimit())
                .availableLimit(applyLendBo.getAvailableLimit())
                .accountNo(lendForm.getAccountNo())
                .build()), new TypeReference<Map<String, Object>>() {
        }));

        applyLendReq.setExtField(JSONObject.parseObject(JSON.toJSONString(
                ApplyLendReq.ExtFieldBo.builder()
                        .job(applyLendBo.getJob())
                        .cardNo(applyLendObtainDataBo.getCardNo())
                        .name(applyLendObtainDataBo.getCustName())
                        .productCd(applyLendBo.getProductCd())
                        .build()

        )));

        applyLendReq.setBizType(StringUtils.isNotBlank(applyLendBo.getBusinessType()) ? applyLendBo.getBusinessType() : lendForm.getBizType());

        return applyLendReq;
    }
}
