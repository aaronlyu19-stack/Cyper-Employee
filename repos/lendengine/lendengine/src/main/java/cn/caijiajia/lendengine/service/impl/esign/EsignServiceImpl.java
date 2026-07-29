package cn.caijiajia.lendengine.service.impl.esign;

import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.req.ProductContractCreatedReq;
import cn.caijiajia.contract.common.req.create.LendCreditContractCreatedReq;
import cn.caijiajia.contract.common.req.create.ProductContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.contract.sdk.dto.ExtParam;
import cn.caijiajia.contract.sdk.service.ContractTransService;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.CommonRequestParametersEnum;
import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplySuccessCompleteModule;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.esign.bo.EsignEventInput;
import cn.caijiajia.lendengine.service.impl.event.handler.EsignProduceEventHandler;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @author: handian
 * @Date: 2021/9/29 3:15 下午
 * @Description:
 */
@Service
@Slf4j
public class EsignServiceImpl implements IEsignService {


    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private ContractFeignClient contractFeignClient;

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private EsignProduceEventHandler esignProduceEventHandler;

    @Autowired
    private FundConfigUtilService fundConfigUtilService;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private Configs configs;

    @Autowired
    private ContractTransService contractTransService;

    @Override
    public void saveEsignEvent(EsignEventInput input) {
        if (UserAccTypeCode.isLightAsset(input.getUserAccTypeCode())) {
            return;
        }
        esignProduceEventHandler.saveEvent(input.getOrderNo(), input.getBizSerial());
    }

    @Override
    public void doProductContract(String orderNo) {
        LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
        if (!LendApplyStatus.isLent(lendApply.getApplyStatus()) || fundConfigUtilService.isLightAssetBank(lendApply.getAssetBank())) {
            return;
        }
        final ProductContractCreatedReq createdReq = buildProductContractCreatedReq(lendApply);
        // 协议生成接入SDK，构建SDK请求，调用SDK方法
        final ProductContractCreatedV2Req req = buildProductContractCreatedV2Req(createdReq);
        contractTransService.createLendProductContracts(req, buildContractTransParams(req));

    }

    @Override
    public void doProductCreditContract(String orderNo) {
        LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
        ProductContractCreatedReq productContractCreatedReq = buildProductCreditContractCreatedReq(lendApply);
        // 协议生成接入SDK，构建SDK请求，调用SDK方法
        final LendCreditContractCreatedReq req = buildLendCreditContractCreatedReq(productContractCreatedReq);
        contractTransService.createLendCreditContracts(req, buildContractTransParams(req));
    }

    @Override
    public boolean doProductCreditContractBlock(ProductContractCreatedReq createdReq) {
        ContractCreatedRespV2 contractCreatedRespV2;
        // 协议生成接入SDK，构建SDK请求，调用SDK方法
        final LendCreditContractCreatedReq req = buildLendCreditContractCreatedReq(createdReq);
        contractCreatedRespV2 = contractTransService.createLendCreditContracts(req, buildContractTransParams(req));
        return contractCreatedRespV2.getBlock();
    }

    @Override
    public ContractCreatedRespV2 queryContractInfo(String uid, String bizSerial, ProductContractSceneEnum sceneEnum) {
        ContractInfoQueryReqV2 req = new ContractInfoQueryReqV2();
        req.setUid(uid);
        req.setBizSerial(bizSerial);
        req.setScenePeriods(Arrays.asList(sceneEnum.name()));
        return contractFeignClient.querySnapshotsInfo(req);
    }

    /**
     * 构建请求参数参考 {@link BfLendApplySuccessCompleteModule#buildLendSuccessResultMsg(LendApplyCommitInput, LendApplyBo, StageOrderBfAdaptInfo, Map)}
     *
     * @param lendApply
     * @return
     */
    private ProductContractCreatedReq buildProductContractCreatedReq(LendApply lendApply) {
        TnqBillRespFeignV2 billV2Resp = loanCoreService.queryTnqBillV2(lendApply.getUid(), lendApply.getOrderNo());
        ProductContractCreatedReq createdReq = new ProductContractCreatedReq();
        //C:授信、LEND_PRODUCT:借款【目前产品协议只有借款】
        createdReq.setScenePeriods(Lists.newArrayList("LEND_PRODUCT"));
        buildFromLe(lendApply, createdReq);
        buildFromLoanCore(billV2Resp, createdReq);
        return createdReq;
    }

    /**
     * 构建请求参数参考 {@link BfLendApplySuccessCompleteModule#buildLendSuccessResultMsg(LendApplyCommitInput, LendApplyBo, StageOrderBfAdaptInfo, Map)}
     *
     * @param lendApply
     * @return
     */
    private ProductContractCreatedReq buildProductCreditContractCreatedReq(LendApply lendApply) {
        ProductContractCreatedReq createdReq = new ProductContractCreatedReq();
        createdReq.setScenePeriods(Lists.newArrayList(Lists.newArrayList(ProductContractSceneEnum.CREDIT_PRODUCT.name())));
        buildFromLe(lendApply, createdReq);
         String lendSourceCode = LendSourceService.transferToAlias(lendApply.getSource());
         if(StringUtils.isBlank(lendSourceCode)){
             lendSourceCode = LendSourceCode.HB.name();
         }
        String productCd = BizTypeToProductCdConverter.calcProductCd(null, lendApply.getBizType(), null, lendApply.getBizTypeTag(),
                lendSourceCode , null);
        createdReq.setProductCd(productCd);
        createdReq.setScenePeriods(Lists.newArrayList(Lists.newArrayList(ProductContractSceneEnum.CREDIT_PRODUCT.name())));
        createdReq.setSignDate(TradeUtils.nvl(lendApply.getApplyTime(), lendApply.getCreatedAt()));
        TnqBillRespFeignV2 billV2Resp = loanCoreService.queryTnqBillV2(lendApply.getUid(), lendApply.getOrderNo());
        if (billV2Resp != null && CollectionUtils.isNotEmpty(billV2Resp.getLoanList())) {
            buildFromLoanCore(billV2Resp, createdReq);
        }
        return createdReq;
    }

    /**
     * 从LE构建参数
     *
     * @param lendApply
     * @param createdReq
     */
    private void buildFromLe(LendApply lendApply, ProductContractCreatedReq createdReq) {
        createdReq.setReqSerial(lendApply.getBizSerial());
        createdReq.setUid(lendApply.getUid());
        createdReq.setOrderNo(lendApply.getOrderNo());
        createdReq.setBank(lendApply.getAssetBank());
        createdReq.setAssetId(lendApply.getAssetProductId());
        createdReq.setPrinciple(lendApply.getLendAmount());
        if (configs.getFocusLoanZhxAssetIdList().contains(lendApply.getAssetProductId())) {
            BigDecimal capitalIrr = configFunctions.safetyCapitalIrr(lendApply.getAssetBank(), lendApply.getAssetProductId());
            createdReq.setFundCostIntRate(capitalIrr == null ? " " : capitalIrr.setScale(2, RoundingMode.HALF_UP) + "");
        }
        createdReq.setStage(lendApply.getStage());
        createdReq.setLendCardId(lendApply.getLendCardId());
        createdReq.setBusinessModel(lendApply.getCutLineMode());
        buildByRecord(lendApply, createdReq);

    }

    private void buildByRecord(LendApply lendApply, ProductContractCreatedReq createdReq) {
        LendRecord lendRecord = lendRecordService.getByOrderNo(lendApply.getOrderNo(), LendApplyStatus.lent.name());
        if (lendRecord == null) {
            return;
        }
        try {
            LendApplyBo lendApplyBo = JSONObject.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);
            createdReq.setChannel(LendSourceService.getChannel(lendApplyBo.getLendSource()));
            if (lendApplyBo.fetchAccount() != null) {
                createdReq.setBusinessType(lendApplyBo.fetchAccount().getAccountType());
            }
            if (MapUtils.isNotEmpty(lendApplyBo.getRequestParam())) {
                createdReq.setCommonParam(CommonRequestParametersEnum.buildContractParams(lendApplyBo.getRequestParam()));
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("lendApplyBo处理异常，已忽略并继续流程", lendRecord));
        }
    }

    /**
     * 从loanCore构建参数
     * d
     *
     * @param billV2Resp
     * @param createdReq
     */
    private void buildFromLoanCore(TnqBillRespFeignV2 billV2Resp, ProductContractCreatedReq createdReq) {
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billV2Resp.getLoanList().get(0);
        createdReq.setSignDate(TradeUtils.nvl(loanInfoNewItemFeignV2.getWithdrawDate(), new Date()));
        // 获取原始担保费
        createdReq.setTotalWarrantyFee(LoanInfoMapping.getLoanOrigSchdAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfoNewItemFeignV2));
        createdReq.setAnnualFeeRate(handlerFeeRate(loanInfoNewItemFeignV2.getInterestRate()).stripTrailingZeros().toPlainString());
        if (configs.getFocusLoanZhxAssetIdList().contains(createdReq.getAssetId())) {
            createdReq.setAnnualFeeRate(loanInfoNewItemFeignV2.getFundCostIntRate()
                    .multiply(new BigDecimal(100)).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());
        }
        createdReq.setChannel(loanInfoNewItemFeignV2.getChannel());
        createdReq.setBusinessType(loanInfoNewItemFeignV2.getBusinessType());
        createdReq.setProductCd(loanInfoNewItemFeignV2.getProductCd());
        createdReq.setLoanStartDate(loanInfoNewItemFeignV2.getWithdrawDate());
        createdReq.setLoanEndDate(fetchLastPlanRepaymentDate(loanInfoNewItemFeignV2.getTermList()));
        createdReq.setRepayDay(String.valueOf(new DateTime(loanInfoNewItemFeignV2.getTermList().get(0).getPmtDueDate()).getDayOfMonth()));
    }

    /**
     * 最大分期的应还时间
     *
     * @param termList
     * @return
     */
    private Date fetchLastPlanRepaymentDate(List<LoanTermNewItemFeignV2> termList) {
        return termList.stream()
                .max(Comparator.comparingInt(plan -> Integer.parseInt(plan.getTermNo())))
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.STAGE_PLAN_CAN_NOT_FETCH))
                .getPmtDueDate();
    }


    private BigDecimal handlerFeeRate(BigDecimal feeRate) {
        return feeRate != null && feeRate.compareTo(new BigDecimal(1)) < 0 ? feeRate.multiply(new BigDecimal(100)) : feeRate;
    }

    /**
     * 根据给定的配置和请求对象，从请求对象中提取指定的参数字段，将其封装到扩展参数列表中。
     *
     * @param createdReq 创建请求的对象，将从该对象中提取参数。
     * @param <T>        泛型类型，表示创建请求的对象类型。
     * @return 返回一个包含提取的扩展参数的列表。
     */
    private <T> List<ExtParam> buildContractTransParams(T createdReq) {
        List<ExtParam> list = new ArrayList<>();
        // 将创建的请求对象转换为JSON对象
        final JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(createdReq));
        // 获取配置中指定的参数字段列表
        final List<String> paramField = configs.getContractTransParamField();
        // 遍历JSON对象，将配置中指定的字段添加到扩展参数列表中
        jsonObject.forEach((k, v) -> {
            if (paramField.contains(k)) {
                // 对于配置中指定的字段，创建一个扩展参数实例并添加到列表中
                final ExtParam extParam = new ExtParam(k, v);
                list.add(extParam);
            }
        });
        return list;
    }

    /**
     * 根据原借款产品协议生成请求构建 SDK 请求入参
     *
     * @param createdReq 原借款产品协议生成请求
     * @return SDK 请求入参
     */
    private ProductContractCreatedV2Req buildProductContractCreatedV2Req(ProductContractCreatedReq createdReq) {
        ProductContractCreatedV2Req v2Req = new ProductContractCreatedV2Req();
        // 业务流水号为借款业务流水号，为原来的请求流水号
        v2Req.setBizSerial(createdReq.getReqSerial());
        // 协议流水号为订单号
        v2Req.setContractSerial(createdReq.getOrderNo());
        v2Req.setChannel(createdReq.getChannel());
        v2Req.setIrrFeeRate(createdReq.getAnnualFeeRate());
        v2Req.setBusinessModels(StringUtils.isNotBlank(createdReq.getBusinessModel()) ? Arrays.asList(createdReq.getBusinessModel()) : null);
        v2Req.setGuaranteeModels(StringUtils.isNotBlank(createdReq.getGuaranteeModel()) ? Arrays.asList(createdReq.getGuaranteeModel()) : null);
        v2Req.setProductCd(createdReq.getProductCd());
        v2Req.setUid(createdReq.getUid());
        v2Req.setOrderNo(createdReq.getOrderNo());
        v2Req.setSignDate(createdReq.getSignDate());
        if (StringUtils.isNotBlank(createdReq.getAssetId())) {
            v2Req.setAssetIds(Arrays.asList(createdReq.getAssetId()));
            v2Req.setBanks(Arrays.asList(createdReq.getBank()));
        }
        final Map<String, Object> commonParam = createdReq.getCommonParam();
        // 公参铺平赋值
        if (commonParam != null && !commonParam.isEmpty()) {
            if (commonParam.get(CommonRequestParametersEnum.PM.getCommonParamKey()) != null) {
                v2Req.setAppMarket(String.valueOf(commonParam.get(CommonRequestParametersEnum.PM.getCommonParamKey())));
            }
            if (commonParam.containsKey(CommonRequestParametersEnum.IV.getCommonParamKey())) {
                v2Req.setIv(String.valueOf(commonParam.get(CommonRequestParametersEnum.IV.getCommonParamKey())));
            }
            if (commonParam.containsKey(CommonRequestParametersEnum.OS.getCommonParamKey())) {
                v2Req.setOperationSystem(String.valueOf(commonParam.get(CommonRequestParametersEnum.OS.getCommonParamKey())));
            }
        }
        v2Req.setRepaymentDay(createdReq.getRepayDay());
        v2Req.setLendCardId(createdReq.getLendCardId());
        v2Req.setLoanStartDate(createdReq.getLoanStartDate());
        v2Req.setLoanEndDate(createdReq.getLoanEndDate());
        v2Req.setFeeRate(createdReq.getFundCostIntRate());
        v2Req.setPrinciple(createdReq.getPrinciple());
        v2Req.setStage(createdReq.getStage());
        v2Req.setBusinessType(createdReq.getBusinessType());
        v2Req.setShuhefuwufeiall(createdReq.getTotalWarrantyFee());
        v2Req.setContractNoNew(createdReq.getOrderNo());

        // 构建助贷平台
        buildCollaborativeEntity(createdReq, v2Req);
        return v2Req;
    }

    /**
     * 根据借款授信协议生成请求构建 SDK 请求入参
     *
     * @param createdReq 借款授信协议生成请求
     * @return SDK请求入参
     */
    private LendCreditContractCreatedReq buildLendCreditContractCreatedReq(ProductContractCreatedReq createdReq) {
        LendCreditContractCreatedReq v2Req = new LendCreditContractCreatedReq();
        // 业务流水号为借款业务流水号，为原来的请求流水号
        v2Req.setBizSerial(createdReq.getReqSerial());
        // 协议流水号为订单号
        v2Req.setContractSerial(createdReq.getOrderNo());
        v2Req.setChannel(createdReq.getChannel());
        v2Req.setProductCd(createdReq.getProductCd());
        v2Req.setBusinessType(createdReq.getBusinessType());
        v2Req.setUid(createdReq.getUid());
        v2Req.setOrderNo(createdReq.getOrderNo());
        v2Req.setSignDate(createdReq.getSignDate());
        if (StringUtils.isNotBlank(createdReq.getAssetId())) {
            v2Req.setAssetIds(Arrays.asList(createdReq.getAssetId()));
            v2Req.setBanks(Arrays.asList(createdReq.getBank()));
        }
        final Map<String, Object> commonParam = createdReq.getCommonParam();
        // 公参铺平赋值
        if (commonParam != null && !commonParam.isEmpty()) {
            if (commonParam.get(CommonRequestParametersEnum.PM.getCommonParamKey()) != null) {
                v2Req.setAppMarket(String.valueOf(commonParam.get(CommonRequestParametersEnum.PM.getCommonParamKey())));
            }
            if (commonParam.containsKey(CommonRequestParametersEnum.IV.getCommonParamKey())) {
                v2Req.setIv(String.valueOf(commonParam.get(CommonRequestParametersEnum.IV.getCommonParamKey())));
            }
            if (commonParam.containsKey(CommonRequestParametersEnum.OS.getCommonParamKey())) {
                v2Req.setOperationSystem(String.valueOf(commonParam.get(CommonRequestParametersEnum.OS.getCommonParamKey())));
            }
        }
        v2Req.setPrinciple(createdReq.getPrinciple());
        v2Req.setContractNoNew(createdReq.getOrderNo());
        return v2Req;
    }


    /**
     * 根据ProductContractCreatedReq和ProductContractCreatedV2Req对象构建合作实体信息
     * 此方法旨在从借贷记录中提取合作实体信息，并将其设置到v2Req对象中
     *
     * @param createdReq 产品合同创建请求对象，包含请求序列号等信息
     * @param v2Req      产品合同创建V2请求对象，用于设置合作实体信息
     */
    private void buildCollaborativeEntity(ProductContractCreatedReq createdReq, ProductContractCreatedV2Req v2Req) {
        try {
            // 根据业务序列号获取借贷记录对象
            List<LendRecord> lendRecordList = lendRecordService.getListByOrderNo(createdReq.getOrderNo(), true);
            if (CollectionUtils.isEmpty(lendRecordList)) {
                return;
            }
            LendRecord lendRecord = lendRecordList.stream().filter(record ->
                            (StringUtils.equals(record.getAssetBank(), createdReq.getBank())
                                    && StringUtils.equals(record.getAssetProductId(), createdReq.getAssetId())))
                    .findFirst().orElse(null);
            if (null == lendRecord){
                lendRecord = lendRecordList.stream().max(Comparator.comparing(LendRecord::getId)).orElse(null);
            }
            if (null == lendRecord) {
                return;
            }
            // 将借贷快照转换为LendApplyBo对象
            LendApplyBo lendApplyBo = JSON.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);

            // 如果LendApplyBo对象不为空且合作实体信息存在，则将其设置到v2Req对象中
            if (Objects.nonNull(lendApplyBo) && StringUtils.isNotBlank(lendApplyBo.getCollaborativeEntity())) {
                v2Req.setCollaborativeEntity(lendApplyBo.getCollaborativeEntity());
            }
        } catch (Exception e) {
            // 日志记录异常信息
            log.warn("生产产品协议时，构建助贷平台异常error : bizSerial-{} ", createdReq.getReqSerial(), e);
        }
    }
}
