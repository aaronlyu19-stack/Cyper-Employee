package cn.caijiajia.channelcore.components.service.lend;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.GuaranteeCompanyMapBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.*;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.contract.ContractConverter;
import cn.caijiajia.channelcore.components.service.notify.NotifyConverter;
import cn.caijiajia.channelcore.constants.enums.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.req.GetLendResultRequest;
import cn.caijiajia.channelcore.req.LendApplyRequest;
import cn.caijiajia.channelcore.req.LendResultRequest;
import cn.caijiajia.channelcore.req.LendTrialRequest;
import cn.caijiajia.channelcore.resp.*;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.SubStageOrderVO;
import cn.caijiajia.channelcore.vo.UserLendSubVo;
import cn.caijiajia.loancore.common.resp.SubLoanItem;
import cn.caijiajia.loancore.common.resp.TermItem;
import cn.caijiajia.tradengine.apply.common.bo.ContractInfoBo;
import cn.caijiajia.tradengine.lend.common.req.LendAuditSyncReq;
import cn.caijiajia.tradengine.lend.common.req.LendSubmitReq;
import cn.caijiajia.tradengine.lend.common.req.SubLoanInfo;
import cn.caijiajia.tradengine.lend.common.resp.LendAuditSyncResp;
import cn.caijiajia.tradengine.lend.common.resp.LendItemResp;
import cn.caijiajia.tradengine.lend.common.resp.LendSubmitResp;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xiayu
 */
@Service
public class LendConverter {

  @Autowired
  private ContractConverter contractConverter;

  @Resource
  private ConfigIntegrationService configIntegrationService;

  @Autowired
  private NotifyConverter notifyConverter;
  /**
   * 借款失败code码
   * tradeengine 未返回明确的交易状态可根据 code 判断结果结果
   */
  private static final List<Integer> TRADE_ENGINE_LEND_FAIL_CODE_LIST = Lists.newArrayList(1100);

  public LendApplyInfoBo convertReq(LendApplyRequest request, String channel) {
    LendApplyInfoBo lendApplyInfoBo = LendMapper.INSTANCE.mapCreditApplyInfoInBo(request);
    // 转换担保公司
    UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
    String xdGuaranteeCompany = convertXDGuaranteeCompany(userLendInfo.getGuaranteeCompany(), channel);
    userLendInfo.setGuaranteeCompany(xdGuaranteeCompany);
    lendApplyInfoBo.setSubmitStatus(LendSubmitStatusEnum.INIT);
    lendApplyInfoBo.setBizKey(UUID.randomUUID().toString());
    return lendApplyInfoBo;
  }

  private String convertXDGuaranteeCompany(String guaranteeCompany, String channel) {
    if (StringUtils.isBlank(guaranteeCompany)) {
      return guaranteeCompany;
    }
    ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(channel);
    Checker.checkTrueThrowSeverException(CollectionUtils.isNotEmpty(channelConfigBo.getGuaranteeCompanyList()), ChannelBusinessErrorEnum.SERVICE_ERROR, "没有配置担保信息");
    Optional<GuaranteeCompanyMapBo> guaranteeCompanyMapBo = channelConfigBo.getGuaranteeCompanyList().stream().filter(e -> findOneCompany(e, guaranteeCompany)).findFirst();
    String xdGur = guaranteeCompanyMapBo.map(GuaranteeCompanyMapBo::getXdGuaranteeCompany).orElse(null);
    Checker.checkTrueThrowSeverException(StringUtils.isNotBlank(xdGur), ChannelBusinessErrorEnum.SERVICE_ERROR, "担保信息不正确");
    return xdGur;
  }

  private boolean findOneCompany(GuaranteeCompanyMapBo guaranteeCompanyMapBo, String guaranteeCompany) {
    return StringUtils.equals(guaranteeCompany, guaranteeCompanyMapBo.getOuterGuaranteeCompany());
  }

  public LendApplyInfoBo convertSyncAuditResult(LendResultRequest request) {
    LendSyncAuditResultBO syncAuditResultBO = LendSyncResultMapper.INSTANCE.mapCreditApplyInfoInBo(request);
    syncAuditResultBO.setAuditTime(request.getAuditTime());
    LendApplyInfoBo lendApplyInfoBo = new LendApplyInfoBo();
    lendApplyInfoBo.setLendSyncAuditResultBO(syncAuditResultBO);
    lendApplyInfoBo.setLendSerial(syncAuditResultBO.getLendSerial());
    lendApplyInfoBo.setUid(syncAuditResultBO.getUid());
    return lendApplyInfoBo;
  }

  public LendApplyInfoBo convertLendApplyInfoBo(GetLendResultRequest request) {
    LendApplyInfoBo lendApplyInfoBo = new LendApplyInfoBo();
    lendApplyInfoBo.setLendSerial(request.getLendSerial());
    lendApplyInfoBo.setUid(request.getUid());
    lendApplyInfoBo.setOrderNo(request.getOrderNo());
    return lendApplyInfoBo;
  }
  public LendAuditSyncReq buildAuditSyncReq(LendApplyInfoBo lendApplyInfoBo) {
    LendSubmitStatusEnum lendSubmitStatusEnum = lendApplyInfoBo.getSubmitStatus();
    String cardId = Optional.ofNullable(lendApplyInfoBo.getUserCardInfo()).map(UserCardInfoBo::getCardId).orElse(null);
    LendAuditSyncReq auditSyncReq = new LendAuditSyncReq();
    auditSyncReq.setLendCardId(cardId);
    auditSyncReq.setLendFeeRate(lendApplyInfoBo.getLendSyncAuditResultBO().getLendFeeRate());
    auditSyncReq.setBizSerial(lendApplyInfoBo.getLendSerial());
    auditSyncReq.setLendPurpose(lendApplyInfoBo.getLendSyncAuditResultBO().getLendPurpose());
    auditSyncReq.setAuditTime(lendApplyInfoBo.getLendSyncAuditResultBO().getAuditTime());
    if (lendSubmitStatusEnum == LendSubmitStatusEnum.ACCEPTED) {
      auditSyncReq.setStatus(LendStatus.audited.name());
    } else if (lendSubmitStatusEnum == LendSubmitStatusEnum.DENIED){
      auditSyncReq.setStatus(LendStatus.rejected.name());
    }
    return auditSyncReq;
  }
    public LendAuditResponse convertRes(LendApplyInfoBo infoInBo) {
      LendAuditResponse lendAuditResponse = new LendAuditResponse();
      lendAuditResponse.setLendSerial(infoInBo.getLendSerial());
      lendAuditResponse.setLendStatus(infoInBo.getSubmitStatus().name());
      lendAuditResponse.setContractStatusEnum(infoInBo.getContractStatusEnum());
      lendAuditResponse.setUid(infoInBo.getUid());
      lendAuditResponse.setOrderNo(infoInBo.getOrderNo());
      return lendAuditResponse;
  }

  public LendOrderExt convertLendOrderExt(LendApplyInfoBo lendApplyInfoBo) {
    UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
    LendOrderExt lendOrderExt = new LendOrderExt();
    lendOrderExt.setSerial(lendApplyInfoBo.getLendSerial());
    lendOrderExt.setChannel(lendApplyInfoBo.getChannel());
    lendOrderExt.setUid(lendApplyInfoBo.getUid());
    lendOrderExt.setInnerSerial(lendApplyInfoBo.getBizKey());
    lendOrderExt.setBusinessType(userLendInfo.getBizType());
    lendOrderExt.setBank(userLendInfo.getAssetBank());
    lendOrderExt.setAssetId(userLendInfo.getAssetId());
    lendOrderExt.setStatus(lendApplyInfoBo.getSubmitStatus().name());
    lendOrderExt.setTradeModel(userLendInfo.getTradeModel().name());
    lendOrderExt.setRequestInfo(JSON.toJSONString(lendApplyInfoBo));
    return lendOrderExt;
  }

  public LendOrder convertLendOrder(LendApplyInfoBo lendApplyInfoBo) {
    UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
    String cardNo = Optional.ofNullable(lendApplyInfoBo.getUserCardInfo()).map(UserCardInfoBo::getCardNo).orElse(null);
    String bankName = Optional.ofNullable(lendApplyInfoBo.getUserCardInfo()).map(UserCardInfoBo::getBankName).orElse(null);
    LendOrder lendOrder = new LendOrder();
    lendOrder.setCuid(lendApplyInfoBo.getOpenId());
    lendOrder.setAmount(Long.valueOf(userLendInfo.getLendAmount()));
    lendOrder.setStage(userLendInfo.getStage());
    lendOrder.setPurpose(userLendInfo.getLendPurpose());
    lendOrder.setLoanStatus(lendApplyInfoBo.getSubmitStatus().name());
    lendOrder.setBankCardNo(cardNo);
    lendOrder.setBankName(bankName);
    lendOrder.setLendDate(userLendInfo.getLendDate());
    lendOrder.setSerial(lendApplyInfoBo.getLendSerial());
    lendOrder.setChannel(lendApplyInfoBo.getChannel());
    lendOrder.setUid(lendApplyInfoBo.getUid());
    lendOrder.setChannelOrderNo(userLendInfo.getChannelOrderNo());
    return lendOrder;
  }

  public LendSubmitStatusEnum convertApplyResult(String lendStatus, LendSubmitResp lendApplyResp) {
      if (StringUtils.isBlank(lendStatus)) {
        int respCode = lendApplyResp.getRespCode();
          if (TRADE_ENGINE_LEND_FAIL_CODE_LIST.contains(respCode)) {
            return LendSubmitStatusEnum.FAIL;
          }
      }
    LendStatus lendStatusEnum = EnumUtils.getEnum(LendStatus.class, lendStatus);
    // todo error 待确认，这样判断风险是否有些高，是否可以根据code判断
//    if (StringUtils.isNotBlank(lendApplyResp.getRespMsg())) {
//      return LendSubmitStatusEnum.FAIL;
//    }
    switch (lendStatusEnum) {
      case not_found:
        return LendSubmitStatusEnum.FAIL;
      case init:
        return LendSubmitStatusEnum.SUBMIT_SUCCESS;
      case auditing:
        return LendSubmitStatusEnum.AUDITING;
      case audited:
        return LendSubmitStatusEnum.ACCEPTED;
      case rejected:
        return LendSubmitStatusEnum.SUBMIT_FAILURE;
      case lending:
        return LendSubmitStatusEnum.LENDING;
      case lent:
      return LendSubmitStatusEnum.LEND_SUCCESS;
      case lendFailed:
        return LendSubmitStatusEnum.LEND_FAILED;
    }
    return null;
  }

  /**
   * 转换授信额度查询响应对象
   *
   * @param lendApplyInfoBo lendApplyInfoBo
   * @param lendOrder       lendOrder
   * @param order
   * @return 授信额度查询响应对象
   */
  public LendApplyInfoBo convertQueryCreditResponse(LendApplyInfoBo lendApplyInfoBo, LendOrderExt lendOrder, LendOrder order) {
    LendSubmitStatusEnum submitStatusEnum = EnumUtil.fromString(LendSubmitStatusEnum.class, lendOrder.getStatus());
    ContractStatusEnum contractStatusEnum = EnumUtil.fromString(ContractStatusEnum.class, lendOrder.getContractStatus(), ContractStatusEnum.NOT_SUBMIT);
    lendApplyInfoBo.setSubmitStatus(submitStatusEnum);
    lendApplyInfoBo.setErrorMessage(lendOrder.getMessage());
    lendApplyInfoBo.setOrderNo(lendOrder.getOrderNo());
    lendApplyInfoBo.setContractStatusEnum(contractStatusEnum);
    UserLendInfoBO userLendInfoBO = new UserLendInfoBO();
    userLendInfoBO.setTradeModel(EnumUtil.fromString(TradeModel.class,lendOrder.getTradeModel()));
    userLendInfoBO.setBizType(lendOrder.getBusinessType());
    userLendInfoBO.setLentTime(order.getLentTime());
    userLendInfoBO.setAssetId(lendOrder.getAssetId());
    lendApplyInfoBo.setUserLendInfo(userLendInfoBO);
    lendOrder.setUid(lendOrder.getUid());
    return lendApplyInfoBo;
  }

  public LendSubmitReq buildApplyReq(LendApplyInfoBo lendApplyInfoBo) {
    UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
    LendSubmitReq lendSubmitReq = new LendSubmitReq();
    lendSubmitReq.setUid(lendApplyInfoBo.getUid());
    lendSubmitReq.setBizSerial(lendApplyInfoBo.getLendSerial());
    lendSubmitReq.setParentBizSerial(userLendInfo.getParentBizSerial());
    lendSubmitReq.setBizType(userLendInfo.getBizType());
    lendSubmitReq.setLendPurpose(userLendInfo.getLendPurpose());
    String cardId = Optional.ofNullable(lendApplyInfoBo.getUserCardInfo()).map(UserCardInfoBo::getCardId).orElse(null);
    lendSubmitReq.setLendCardId(cardId);
    lendSubmitReq.setRepayCardId(cardId);
    lendSubmitReq.setAssetBank(userLendInfo.getAssetBank());
    lendSubmitReq.setAssetId(userLendInfo.getAssetId());
    lendSubmitReq.setProductCd(userLendInfo.getProductCd());
    lendSubmitReq.setProduct(userLendInfo.getProduct());
    lendSubmitReq.setGuaranteeCompany(userLendInfo.getGuaranteeCompany());
    lendSubmitReq.setSubGuaranteeCompany(userLendInfo.getSubGuaranteeCompany());
    lendSubmitReq.setLendAmount(userLendInfo.getLendAmount());
    lendSubmitReq.setStage(userLendInfo.getStage());
    lendSubmitReq.setProfession(userLendInfo.getProfession());
    lendSubmitReq.setTradeModel(userLendInfo.getTradeModel().name());
    lendSubmitReq.setCycleIntervalValue(userLendInfo.getCycleIntervalValue());
    lendSubmitReq.setLendFeeRate(userLendInfo.getLendFeeRate());
    lendSubmitReq.setExternalComprehensiveRate(userLendInfo.getExternalComprehensiveRate());
    lendSubmitReq.setChannel(lendApplyInfoBo.getChannel());
    lendSubmitReq.setFirstRepaymentDate(userLendInfo.getFirstRepaymentDate());
    lendSubmitReq.setLendDate(userLendInfo.getLendDate());
    lendSubmitReq.setLendType("LOAN");
    lendSubmitReq.setRepayMethod(userLendInfo.getRepayMethod());
    lendSubmitReq.setCreatedAt(userLendInfo.getCreatedAt());
    List<ContractInfoBo> contactInfo = contractConverter.convertContractInfoList(lendApplyInfoBo.getFileInfoBoList());
    lendSubmitReq.setContractInfo(contactInfo);
    Map<String, Object> extField = new HashMap<>();
    extField.put("collaborativeEntity", userLendInfo.getCollaborativeEntity());
    lendSubmitReq.setExtField(extField);
    lendSubmitReq.setJointLoan(Optional.ofNullable(userLendInfo.getJointLoan()).map(Indicator::name).orElse(null));
    List<UserLendSubVo> userLendSubVoList = lendApplyInfoBo.getUserLendInfo().getUserLendSubVoList();
    if(CollectionUtils.isNotEmpty(userLendSubVoList)){
      List<SubLoanInfo> loanInfos = LendMapper.INSTANCE.convert(userLendSubVoList);
      lendSubmitReq.setSubLoanInfoList(loanInfos);
    }
    return lendSubmitReq;
  }


  public LendApplyResp convertApplyResp(LendSubmitResp lendSubmitResp) {
    LendApplyResp lendApplyResp = LendResultMapper.INSTANCE.mapLendResultMapper(lendSubmitResp);
    LendSubmitStatusEnum lendSubmitStatusEnum = convertApplyResult(lendSubmitResp.getLendStatus(), lendSubmitResp);
    lendApplyResp.setLendSubmitStatusEnum(lendSubmitStatusEnum);
    lendApplyResp.setErrorMessage(lendSubmitStatusEnum.getDesc());
    if (lendSubmitStatusEnum == LendSubmitStatusEnum.SUBMIT_FAILURE || lendSubmitStatusEnum == LendSubmitStatusEnum.LEND_FAILED) {
      lendApplyResp.setErrorEnum(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL);
      lendApplyResp.setErrorMessage(lendSubmitResp.getRespMsg());
    }
    return lendApplyResp;
  }

  /**
   * 转换授信订单对象
   * @param orderNo orderNo
   * @param message message
   * @param submitStatus submitStatus
   * @return lendOrder
   */
  public LendOrder convertLendOrder(String orderNo, String message, String submitStatus, Date lentTime) {
    LendOrder lendOrder = new LendOrder();
    lendOrder.setLoanStatus(submitStatus);
    lendOrder.setMessage(message);
    lendOrder.setOrderNo(orderNo);
    lendOrder.setLentTime(lentTime);
    return lendOrder;
  }

  /**
   * 转换授信订单对象
   * @param orderNo orderNo
   * @param message message
   * @param submitStatus submitStatus
   * @return lendOrder
   */
  public LendOrderExt convertLendOrderExt(String orderNo, String message, String submitStatus, String code) {
    LendOrderExt lendOrder = new LendOrderExt();
    lendOrder.setStatus(submitStatus);
    lendOrder.setMessage(message);
    lendOrder.setOrderNo(orderNo);
    lendOrder.setCode(code);
    return lendOrder;
  }

  public LendResultResponse convertQueryLendResponse(LendApplyInfoBo lendApplyInfoBo) {
    LendResultResponse lendResultResponse = new LendResultResponse();
    lendResultResponse.setLendSerial(lendApplyInfoBo.getLendSerial());
    lendResultResponse.setUid(lendApplyInfoBo.getUid());
    lendResultResponse.setOrderNo(lendApplyInfoBo.getOrderNo());
    TradeModel tradeModel = Optional.ofNullable(lendApplyInfoBo.getUserLendInfo()).map(UserLendInfoBO::getTradeModel).orElse(null);
    String bizType = Optional.ofNullable(lendApplyInfoBo.getUserLendInfo()).map(UserLendInfoBO::getBizType).orElse(null);
    Date lentTime = Optional.ofNullable(lendApplyInfoBo.getUserLendInfo()).map(UserLendInfoBO::getLentTime).orElse(null);
    Indicator jointLoan = Optional.ofNullable(lendApplyInfoBo.getUserLendInfo()).map(UserLendInfoBO::getJointLoan).orElse(null);
    String assetBank = Optional.ofNullable(lendApplyInfoBo.getUserLendInfo()).map(UserLendInfoBO::getAssetBank).orElse(null);
    String assetId = Optional.ofNullable(lendApplyInfoBo.getUserLendInfo()).map(UserLendInfoBO::getAssetId).orElse(null);
    lendResultResponse.setTradeModel(tradeModel);
    lendResultResponse.setBizType(bizType);
    lendResultResponse.setLentTime(lentTime);
    lendResultResponse.setJointLoan(jointLoan);
    lendResultResponse.setAssetBank(assetBank);
    lendResultResponse.setAssetId(assetId);
    LendSubmitStatusEnum submitStatus = lendApplyInfoBo.getSubmitStatus();
    if (submitStatus != LendSubmitStatusEnum.LEND_SUCCESS) {
      lendResultResponse.setMsg(lendApplyInfoBo.getErrorMessage());
    }
    lendResultResponse.setLendStatus(Optional.ofNullable(submitStatus).map(LendSubmitStatusEnum::name).orElse(null));
    lendResultResponse.setStageOrderInfoList(lendApplyInfoBo.getStageOrderInfoList());
    return lendResultResponse;
  }

  public LendPlanInfoBo convertLendPlanInfoBo(GetLendResultRequest bizRequest) {
    LendPlanInfoBo lendPlanInfoBo = new LendPlanInfoBo();
    lendPlanInfoBo.setLendSerial(bizRequest.getLendSerial());
    lendPlanInfoBo.setUid(bizRequest.getUid());
    lendPlanInfoBo.setOrderNo(bizRequest.getOrderNo());
    return lendPlanInfoBo;
  }

  public RepayPlanResp convertQueryLendResponse(LendPlanInfoBo lendPlanInfoBo) {
    return LendPlanMapper.INSTANCE.mapLendPlanInfo(lendPlanInfoBo);
  }

  public StageOrderBO convertQueryLendPlanResp(LendItemResp planList, LendPlanInfoBo lendPlanInfoBo) {
    StageOrderBO stageOrderBO = new StageOrderBO();
    stageOrderBO.setUid(lendPlanInfoBo.getUid());
    stageOrderBO.setOrderNo(lendPlanInfoBo.getOrderNo());
    stageOrderBO.setTotalTerm(planList.getLoanTerm());
    stageOrderBO.setOrderStatus(planList.getLoanStatus());
    stageOrderBO.setAmount(planList.getScheduledAmount());
    stageOrderBO.setPrinciple(planList.getScheduledPrincipal());
    stageOrderBO.setInterest(planList.getScheduledInterest());
    stageOrderBO.setWarrantyFee(planList.getScheduledGuaranteeFee());
    stageOrderBO.setPen(planList.getScheduledPen());
    stageOrderBO.setPreFee(planList.getScheduledPreFee());
    stageOrderBO.setPaidAmount(planList.getPaidAmount());
    stageOrderBO.setPaidPrinciple(planList.getPaidPrincipal());
    stageOrderBO.setPaidInterest(planList.getPaidInterest());
    stageOrderBO.setPaidWarrantyFee(planList.getPaidGuaranteeFee());
    stageOrderBO.setPaidPen(planList.getPaidPen());
    stageOrderBO.setPaidPreFee(planList.getPaidPreFee());
    stageOrderBO.setUnPaidAmount(planList.getUnpaidAmount());
    stageOrderBO.setUnPaidPrinciple(planList.getUnpaidPrincipal());
    stageOrderBO.setUnPaidInterest(planList.getUnpaidInterest());
    stageOrderBO.setUnPaidWarrantyFee(planList.getUnpaidGuaranteeFee());
    stageOrderBO.setUnPaidPen(planList.getUnpaidPen());
    stageOrderBO.setUnPaidPreFee(planList.getUnpaidPreFee());
    stageOrderBO.setCouponPrinciple(planList.getCouponPrincipal());
    stageOrderBO.setCouponInterest(planList.getCouponInterest());
    stageOrderBO.setCouponWarrantyFee(planList.getCouponGuaranteeFee());
    stageOrderBO.setAdjustPrinciple(planList.getAdjustPrincipal());
    stageOrderBO.setAdjustInterest(planList.getAdjustInterest());
    stageOrderBO.setAdjustWarrantyFee(planList.getAdjustGuaranteeFee());
    List<StagePlanBO> stagePlanBOList = planList.getTermList().stream().map(this::getStagePlanBO).collect(Collectors.toList());
    stageOrderBO.setStagePlanList(stagePlanBOList);

    //设置子订单信息
    List<SubLoanItem> subLoanList = planList.getSubLoanList();
    if(CollectionUtils.isNotEmpty(subLoanList)){
      List<SubStageOrderVO> subStageOrderVOS = subLoanList.stream().map(it -> {
        SubStageOrderVO subStageOrderVO = new SubStageOrderVO();
        subStageOrderVO.setSubStageOrderInfo(LendMapper.INSTANCE.convertSubOrder(it));
        subStageOrderVO.setStagePlanList(LendMapper.INSTANCE.convertSubTerm(it.getSubTermList()));
        return subStageOrderVO;
      }).collect(Collectors.toList());
      stageOrderBO.setSubStageOrderVOList(subStageOrderVOS);
    }
    return stageOrderBO;


  }

  private StagePlanBO getStagePlanBO(TermItem termItem) {
    StagePlanBO stagePlanBO = new StagePlanBO();
    stagePlanBO.setPlanStatus(termItem.getTermStatus());
    stagePlanBO.setStageNo(termItem.getTermNo());
    stagePlanBO.setAmount(termItem.getScheduledAmount());
    stagePlanBO.setPrinciple(termItem.getScheduledPrincipal());
    stagePlanBO.setInterest(termItem.getScheduledInterest());
    stagePlanBO.setWarrantyFee(termItem.getScheduledGuaranteeFee());
    stagePlanBO.setPen(termItem.getScheduledPen());
    stagePlanBO.setPreFee(termItem.getScheduledPreFee());
    stagePlanBO.setPaidAmount(termItem.getPaidAmount());
    stagePlanBO.setPaidPrinciple(termItem.getPaidPrincipal());
    stagePlanBO.setPaidInterest(termItem.getPaidInterest());
    stagePlanBO.setPaidWarrantyFee(termItem.getPaidGuaranteeFee());
    stagePlanBO.setPaidPen(termItem.getPaidPen());
    stagePlanBO.setPaidPreFee(termItem.getPaidPreFee());
    stagePlanBO.setUnPaidAmount(termItem.getUnpaidAmount());
    stagePlanBO.setUnPaidPrinciple(termItem.getUnpaidPrincipal());
    stagePlanBO.setUnPaidInterest(termItem.getUnpaidInterest());
    stagePlanBO.setUnPaidWarrantyFee(termItem.getUnpaidGuaranteeFee());
    stagePlanBO.setUnPaidPen(termItem.getUnpaidPen());
    stagePlanBO.setUnPaidPreFee(termItem.getUnpaidPreFee());
    stagePlanBO.setCouponPrinciple(termItem.getCouponPrincipal());
    stagePlanBO.setCouponInterest(termItem.getCouponInterest());
    stagePlanBO.setCouponWarrantyFee(termItem.getCouponGuaranteeFee());
    stagePlanBO.setAdjustPrinciple(termItem.getAdjustPrincipal());
    stagePlanBO.setAdjustInterest(termItem.getAdjustInterest());
    stagePlanBO.setAdjustWarrantyFee(termItem.getAdjustGuaranteeFee());
    stagePlanBO.setRepaymentDate(termItem.getRepaymentDate());
    return stagePlanBO;

  }


  public LendApplyResp convertSyncRes(LendAuditSyncResp lendAuditSyncResp) {
    LendApplyResp lendApplyResp = new LendApplyResp();
    if (Boolean.FALSE.equals(lendAuditSyncResp.getSyncSuccess())) {
      lendApplyResp.setErrorEnum(ChannelBusinessErrorEnum.SERVICE_ERROR);
    }
    return lendApplyResp;
  }

  public LendSubmitStatusEnum convertStatus(LendSubmitStatusEnum lendSubmitStatusEnum) {
      return lendSubmitStatusEnum == LendSubmitStatusEnum.DENIED ? LendSubmitStatusEnum.LEND_FAILED : LendSubmitStatusEnum.LENDING;
  }

  /**
   * 构建放款信息
   * @param lendApplyInfoBo lendApplyInfoBo
   * @param configBo configBo
   */
  public void enhanceLendInfo(LendApplyInfoBo lendApplyInfoBo, ChannelConfigBo configBo) {
    UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
    userLendInfo.setAssetBank(configBo.getBank());
    userLendInfo.setAssetId(configBo.getAssetId());
  }

  public ChannelResp convertNotify(LendApplyInfoBo lendApplyInfoBo) {
    LendResultResponse lendResultResponse = convertQueryLendResponse(lendApplyInfoBo);
    return notifyConverter.buildChannelResp(lendResultResponse);
  }

  public LendTrialBo convertLendTrial(LendTrialRequest bizRequest) {
    LendTrialBo trialBo = LendMapper.INSTANCE.convertTrialBo(bizRequest);
    return trialBo;
  }

  public LendTrialResponse convertLendTrial(LendTrialBo lendTrialBo) {
    LendTrialResponse lendTrialResponse = LendMapper.INSTANCE.convertRes(lendTrialBo);
    return lendTrialResponse;
  }
}
