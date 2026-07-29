package cn.caijiajia.hbloandeal.service.preloan;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.bo.Coupon;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanFailReason;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanMsgTypeEnum;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanStatus;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PrincipalStrategy;
import cn.caijiajia.hbloandeal.bo.loan.LendParams;
import cn.caijiajia.hbloandeal.bo.loan.PreLoanBo;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import cn.caijiajia.hbloandeal.domain.PendingLendRequestExtend;
import cn.caijiajia.hbloandeal.domain.PendingLendRequestExtendExample;
import cn.caijiajia.hbloandeal.mapper.PendingLendRequestExtendMapper;
import cn.caijiajia.hbloandeal.mapper.PendingLendRequestMapper;
import cn.caijiajia.hbloandeal.producer.PreLoanProducer;
import cn.caijiajia.hbloandeal.service.PendingLendRequestService;
import cn.caijiajia.hbloandeal.service.baseinfo.BaseInfoService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.lend.SendLendStepMsgService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.CouponService;
import cn.caijiajia.hbloandeal.service.lend.trylend.UserLendDataService;
import cn.caijiajia.hbloandeal.service.preloan.v2.PreLendManageProcess;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.resp.LendApplyConfirmResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/6/17
 */
@Service
@Slf4j
public class PreLoanConfirmLendProcess extends AbstractPipelineProcess {

    @Resource
    private PendingLendRequestMapper pendingLendRequestMapper;

    @Resource
    private PendingLendRequestExtendMapper pendingLendRequestExtendMapper;

    @Autowired
    private PreLoanProducer preLoanProducer;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private SendLendStepMsgService sendLendStepMsgService;

    @Autowired
    private BaseInfoService baseInfoService;

    @Autowired
    private UserLendDataService userLendDataService;

    @Autowired
    private Configs configs;

    @Autowired
    private PreLendManageProcess preLendManageProcess;

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        PreLoanBo preLoanBo = (PreLoanBo) processParameter.getRequestParam();
        PendingLendRequest pendingLendRequest = preLoanBo.getPendingLendRequest();

        PendingLendRequestExtendExample extendExample = new PendingLendRequestExtendExample();
        extendExample.createCriteria()
                .andLendTokenEqualTo(pendingLendRequest.getLendToken());

        List<PendingLendRequestExtend> pendingLendRequestExtends = pendingLendRequestExtendMapper.selectByExampleWithBLOBs(extendExample);
        PendingLendRequestExtend currentExtend = pendingLendRequestExtends.get(0);
        LendParams lendParams = JSON.parseObject(currentExtend.getRequestParams(), LendParams.class);

        LendApplyConfirmResp lendApplyConfirmResp = null;

        try {
            buildLendParam(lendParams, pendingLendRequest);
            lendApplyConfirmResp = preLendManageProcess.preLendConfirm(lendParams, pendingLendRequest);
            //更新预借款信息
            updatePreLoanInfo(pendingLendRequest, currentExtend, lendParams, lendApplyConfirmResp);

            //发送小时报
            sendLendStepMsgService.sendConfirmPreLoanStepMsg(pendingLendRequest, lendApplyConfirmResp);

        } catch (Exception e) {
            preLoanProducer.sendPreLoanMsg(pendingLendRequest, PreLoanMsgTypeEnum.PRE_LOAN_FAILED);
            pendingLendRequestService.updatePreLoanResultById(pendingLendRequest.getId(), PreLoanFailReason.FAILED_BY_SUBMIT_PRE_LOAN, PreLoanStatus.LEND_FAILED);
            log.error("预借款失败!, 请求参数:{}, 借款返回:{}", JSON.toJSONString(pendingLendRequest), JSON.toJSONString(lendApplyConfirmResp), e);
        }

        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(terminalProcess)
                .build();
    }

    public void buildLendParam(LendParams lendParams, PendingLendRequest pendingLendRequest) {
        String uid = pendingLendRequest.getUid();
        if (StringUtils.isEmpty(lendParams.getBank())) {
            lendParams.setBank(pendingLendRequest.getAssetBank());
        }
        if (StringUtils.isEmpty(lendParams.getAssetId())) {
            lendParams.setAssetId(pendingLendRequest.getAssetId());
        }
        lendParams.setUid(uid);
        String businessType = pendingLendRequest.getBusinessType();
        String assetBank = lendParams.getBank();
        String assetProductId = lendParams.getAssetId();

        String actualAccountType = lpFunctions.getActualAccType(uid, businessType, assetBank, assetProductId);
        if (StringUtils.isEmpty(lendParams.getAccountType())) {
            lendParams.setAccountType(actualAccountType);
        }

        Account account;
        if (LendTypeUtil.isLightPreLoan(pendingLendRequest.getLendType())) {
            account = baseInfoService.queryAccountByBusinessType(uid, actualAccountType);
        } else {
            account = baseInfoService.queryAccountByBusinessType(uid, businessType);
        }

        lendParams.setAccount(account);
        lendParams.setTotalLimit(account.getLimit());
        lendParams.setAvailableLimit(account.getAvailableLimit() > 0 ? account.getAvailableLimit() : 0);

        if (pendingLendRequest.getRequestedPrincipal() > account.getAvailableLimit() || PrincipalStrategy.FULL_EXPENDITURE.name().equals(pendingLendRequest.getPrincipalStrategy())) {
            lendParams.setPrinciple(account.getAvailableLimit());
        } else {
            lendParams.setPrinciple(pendingLendRequest.getRequestedPrincipal());
        }

        pendingLendRequest.setActualPrincipal(lendParams.getPrinciple());

        String lendCardId = pendingLendRequest.getLendCardId();
        CardBo lendCard = cardDelegator.getCardsByCardId(lendCardId);
        lendParams.setCreditCard(lendCard);

        String repayCardId = pendingLendRequest.getRepayCardId();
        CardBo repayCard = cardDelegator.getCardsByCardId(repayCardId);
        lendParams.setDebitCard(repayCard);

        Coupon coupon = couponService.getCouponByCouponId(pendingLendRequest.getCouponId());
        lendParams.setCoupon(coupon);
        lendParams.setCouponId(pendingLendRequest.getCouponId());

        Integer stage = lendParams.getStage();

        Integer productId = null;
        if (StringUtil.isNotEmpty(assetProductId)) {
            productId = lpFunctions.getProductId(businessType, actualAccountType, assetBank, assetProductId);
        }
        if (null == lendParams.getProductId()) {
            lendParams.setProductId(productId);
        }

        Integer groupId = lpFunctions.getGroupId(actualAccountType, stage);
        if (null == lendParams.getGroupId()) {
            lendParams.setGroupId(groupId);
        }
        lendParams.setIsFirstLend(true);
        if (LendTypeUtil.isLightPreLoan(pendingLendRequest.getLendType())) {
            lendParams.setIsFirstLend(userLendDataService.isFirstLend(uid));
        }
        Map<String, Object> extField = Maps.newHashMap();
        extField.put(CommonConstants.LOAN_LIFE_TOKEN_KEY, pendingLendRequest.getLendToken());
        extField.put(CommonConstants.INSURE_LEND_REQ_KEY, lendParams.getInsureLendReq());
        lendParams.setExtField(extField);
    }

    public void updatePreLoanInfo(PendingLendRequest pendingLendRequest, PendingLendRequestExtend currentExtend, LendParams lendParams, LendApplyConfirmResp lendApplyConfirmResp) {
        PendingLendRequest record = new PendingLendRequest();
        record.setOrderNo(lendApplyConfirmResp.getOrderNo());
        record.setActualPrincipal(lendParams.getPrinciple());
        record.setId(pendingLendRequest.getId());
        record.setBusinessType(pendingLendRequest.getBusinessType());
        record.setStatus(PreLoanStatus.PROCESSING.name());
        record.setAssetBank(lendApplyConfirmResp.getAssetBank());
        record.setAssetId(lendApplyConfirmResp.getAssetProductId());

        pendingLendRequestMapper.updateByPrimaryKeySelective(record);

        PendingLendRequestExtend extendRecord = new PendingLendRequestExtend();
        extendRecord.setId(currentExtend.getId());
        extendRecord.setRequestParams(JSON.toJSONString(lendParams));

        pendingLendRequestExtendMapper.updateByPrimaryKeySelective(extendRecord);
    }

    @Override
    public String getName() {
        return "PreLoanConfirmLendProcess";
    }
}
