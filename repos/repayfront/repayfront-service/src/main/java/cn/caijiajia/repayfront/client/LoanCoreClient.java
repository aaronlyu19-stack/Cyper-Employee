package cn.caijiajia.repayfront.client;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.BnpTypeEnum;
import cn.caijiajia.loan.feignclient.converter.EnumConverter;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.domain.bo.LoanTermBo;
import cn.caijiajia.repayfront.domain.bo.StageOrderBo;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/20 16:56
 **/
@Slf4j
@Service
public class LoanCoreClient {
    @Autowired
    private ContractClient contractClient;

    @Autowired
    private StmtQueryClient stmtQueryClient;

    public static final String RANG_C = "C";
    public static final String RANG_T = "T";
    public static final String DCP_GROUP = "DCP_GROUP";

    /**
     * 根据账期获取账单信息(包含各种状态的分期)
     *
     * @param uid
     * @param stmtNoList
     * @return
     */
    public List<LoanTermBo> getStageOrderByStmtNos(String uid, List<String> stmtNoList) {
        // 根据 uid 查询用户DCP业务的合同号,默认只有一个，取第一个合同编号即可
        String contractNo = queryContractNo4DCPByUid(uid);

        // 处理查询异常的场景
        if (contractNo == null) {
            return Lists.newArrayList();
        }

        // 账期所包含的分期信息
        Set<String> stagePlanNoSet = Sets.newHashSet();
        Set<String> stageOrderNoSet = Sets.newHashSet();
        List<LoanTermBo> loanTermList = Lists.newArrayList();

        if (CollectionUtils.isNotEmpty(stmtNoList) && StringUtils.isNotEmpty(contractNo)) {
            // 根据合同号查询账期明细
            TNTStmtQueryRespFeign stmtQueryRespFeign = queryStmtDetail(contractNo, stmtNoList);
            if (stmtQueryRespFeign != null && CollectionUtils.isNotEmpty(stmtQueryRespFeign.getStmtList())) {
                stmtQueryRespFeign.getStmtList().forEach(stmtListItem -> stagePlanNoSet.addAll(stmtListItem.getTermList().stream().map(TermListFeign::getTermId).collect(Collectors.toSet())));
                stmtQueryRespFeign.getStmtList().forEach(stmtListItem -> stageOrderNoSet.addAll(stmtListItem.getTermList().stream().map(TermListFeign::getBillNo).collect(Collectors.toSet())));
            }
        }

        TNQContractRespFeign contractResp = queryContract4DCP(uid, stageOrderNoSet.stream().collect(Collectors.toList()));

        // 过滤空订单，转换订单列表信息，订单列表信息铺平
        List<LoanInfoItemFeign> loanInfoList = contractResp.getContrList().stream()
                .filter(contractInfoFeign -> CollectionUtils.isNotEmpty(contractInfoFeign.getLoanList()))
                .map(ContractInfoFeign::getLoanList).collect(Collectors.toList())
                .stream().flatMap(Collection::stream).collect(Collectors.toList());

        // 订单信息处理
        loanInfoList.stream()
                .filter(loanInfoItemFeign -> CollectionUtils.isNotEmpty(loanInfoItemFeign.getTermList()))
                .forEach(loanInfoItemFeign -> {
                    loanInfoItemFeign.getTermList().forEach(termItemFeign -> {
                        if (stagePlanNoSet.contains(termItemFeign.getTermId())) {
                            LoanTermBo loanTermBo = new LoanTermBo();
                            BeanUtils.copyProperties(termItemFeign, loanTermBo);
                            loanTermBo.setAssetBank(loanInfoItemFeign.getBank());
                            loanTermBo.setAssetId(loanInfoItemFeign.getAssetId());
                            loanTermBo.setAssetKey(new StringBuffer(loanInfoItemFeign.getBank()).append(Constants.STRING_DELIMITER).append(loanInfoItemFeign.getAssetId()).toString());
                            loanTermBo.setExceedDays(loanTermBo.getPmtDueDate() != null ? DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), loanTermBo.getPmtDueDate()) : null);
                            loanTermBo.setBusinessType(loanInfoItemFeign.getBusinessType());
                            loanTermBo.setLendStatus(EnumConverter.termStatus2StagePlanStatus(termItemFeign.getTermStatus().name()));
                            loanTermBo.setChannel(loanInfoItemFeign.getChannel());
                            loanTermList.add(loanTermBo);
                        }
                    });
                });
        return loanTermList;
    }

    /**
     * 查询合同详情获得合同号
     */
    public TNQContractRespFeign queryContract4DCP(String uid, List<String> billNoList) {
        TNQContractReqFeign req = new TNQContractReqFeign();
        req.setUid(uid);
        req.setRange(RANG_T);
        req.setBillNos(billNoList);
        req.setProductGroupCd(Lists.newArrayList(DCP_GROUP));

        TNQContractRespFeign contractResp = null;
        try {
            contractResp = contractClient.tnqContract(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/TNQContract HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/TNQContract Exception by req %s", req.toString()), ex);
        }
        if (null == contractResp || CollectionUtils.isEmpty(contractResp.getContrList())) {
            return new TNQContractRespFeign();
        }
        return contractResp;
    }


    /**
     * 查询合同详情获得合同号
     */
    private String queryContractNo4DCPByUid(String uid) {
        TNQContractReqFeign req = new TNQContractReqFeign();
        req.setUid(uid);
        req.setProductGroupCd(Lists.newArrayList(DCP_GROUP));
        req.setRange(RANG_C);

        TNQContractRespFeign contractResp = null;
        try {
            contractResp = contractClient.tnqContract(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/TNQContract HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/TNQContract Exception by req %s", req.toString()), ex);
        }
        if (null != contractResp && CollectionUtils.isNotEmpty(contractResp.getContrList())) {
            return contractResp.getContrList().get(0).getContrNo();
        }
        return null;
    }

    /**
     * 查询账单
     */
    private TNTStmtQueryRespFeign queryStmtDetail(String contrNo, List<String> stmtNoList) {
        //无合同号的处理方案
        if (StringUtil.isNullOrEmpty(contrNo)) {
            return new TNTStmtQueryRespFeign();
        }
        TNTStmtQueryReqFeign req = new TNTStmtQueryReqFeign();
        req.setContrNo(contrNo);
        req.setStmtNoList(stmtNoList);
        try {
            return stmtQueryClient.tntStmtQueryGroup(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/tntStmtQuery HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/TNTStmtQuery Exception by req %s", req.toString()), ex);
        }
        return new TNTStmtQueryRespFeign();
    }


    public List<StageOrderBo> queryStageOrderBoList(String uid, List<String> stageOrderNoList,
                                                    List<String> stagePlanNoList, String range, List<String> productGroupCd,
                                                    List<BusinessTypeEnum> businessTypeList, List<StageOrderStatus> stageStatusList) {
        TNQContractReqFeign tnqContractReq =
                convert2TnqContractReq(uid, range, productGroupCd, stageOrderNoList, businessTypeList, stageStatusList);
        TNQContractRespFeign tnqContractResp = contractClient.tnqContract(tnqContractReq);
        if (ObjectUtils.isEmpty(tnqContractResp) || CollectionUtils.isEmpty(tnqContractResp.getContrList())) {
            log.warn("订单不存在,uid={} ,订单号={}}", uid, JSONObject.toJSONString(stageOrderNoList));
            return Lists.newArrayList();
        }
        // 通过新核心的合同、订单、借据生成老核心的订单和分期信息
        List<StageOrderBo> stageOrderBoList = Lists.newArrayList();
        tnqContractResp.getContrList().stream().forEach(contractInfo -> {
            stageOrderBoList.addAll(convert2StageOrderBo(contractInfo, stagePlanNoList));
        });
        return stageOrderBoList;
    }

    private List<StageOrderBo> convert2StageOrderBo(ContractInfoFeign contractInfo, List<String> stagePlanNoList) {
        List<StageOrderBo> stageOrderBoList = Lists.newArrayList();
        contractInfo.getLoanList().stream().forEach(loanInfoItem -> {
            StageOrderBo stageOrderBo =  buildStageOrdeBo(contractInfo, loanInfoItem);
            stageOrderBo.setStagePlanBoList(buildStagePlanBo(contractInfo, stagePlanNoList, loanInfoItem));
            stageOrderBoList.add(stageOrderBo);
        });
        return stageOrderBoList;
    }

    private List<StageOrderBo.StagePlanBo> buildStagePlanBo(ContractInfoFeign contractInfo, List<String> stagePlanNoList, LoanInfoItemFeign loanInfoItem) {
        List<StageOrderBo.StagePlanBo> stagePlanBoList = Lists.newArrayList();
        loanInfoItem.getTermList().forEach(loanTermItem ->{
            stagePlanBoList.add(StageOrderBo.StagePlanBo.builder()
                    .billCycle(loanTermItem.getStmtNo())
                    .contractNo(contractInfo.getContrNo())
                    .stagePlanNo(loanTermItem.getTermId())
                    .stageOrderNo(loanInfoItem.getBillNo())
                    .stageNo(new Integer(ObjectUtils.defaultIfNull(loanTermItem.getTermNo(), "0")))
                    .lendStatus(EnumConverter.termStatus2StagePlanStatus(loanTermItem.getTermStatus().name()))
                    .exceedStatus(Optional.ofNullable(loanTermItem.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                    .firstInterestDate(loanInfoItem.getWithdrawDate())
                    .repaymentDate(loanTermItem.getPmtDueDate())
                    .repaidAt(loanTermItem.getPaidOutDate())
                    .amount(getTermAmt(loanTermItem))
                    .leftAmount(getTermLeftAmt(loanTermItem))
                    .exceedStatus(Optional.ofNullable(loanTermItem.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                    .build());
        });
        if (CollectionUtils.isNotEmpty(stagePlanNoList)) {
            return stagePlanBoList.stream().filter(stagePlan -> stagePlanNoList.contains(stagePlan.getStagePlanNo()))
                    .collect(Collectors.toList());
        }
        return stagePlanBoList;

    }

    private StageOrderBo buildStageOrdeBo(ContractInfoFeign contractInfo, LoanInfoItemFeign loanInfoItem) {
        return StageOrderBo.builder()
                .contractNo(contractInfo.getContrNo())
                .uid(contractInfo.getUid())
                .stageOrderNo(loanInfoItem.getBillNo())
                .totalStage(loanInfoItem.getLoanTerm())
                .assetId(loanInfoItem.getAssetId())
                .channel(contractInfo.getChannel())
                .bank(ObjectUtils.isEmpty(loanInfoItem.getBank()) ? null : BankEnum.valueOf(loanInfoItem.getBank()))
                .businessType(ObjectUtils.isEmpty(loanInfoItem.getBusinessType()) ? null
                        : BusinessTypeEnum.valueOf(loanInfoItem.getBusinessType()))
                .productCd(loanInfoItem.getProductCd())
                .orderExceedStatus(Optional.ofNullable(loanInfoItem.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                .firstInterestDate(loanInfoItem.getWithdrawDate())
                .totalStage(loanInfoItem.getLoanTerm())
                .orderStatus(EnumConverter.loanCoreLoanStatus2orderStatus(loanInfoItem.getLoanStatus().name()))
                .principal(loanInfoItem.getLoanPrin() != null ? loanInfoItem.getLoanPrin() : null)
                .payOffDate(loanInfoItem.getPaidOutDate())
                .leftOrderAmount(loanInfoItem.getUnpaidAmt() != null ? loanInfoItem.getUnpaidAmt() : null)
                .compensateRefundedAmount(loanInfoItem.getTotCompensateRefund())
                .couponId(loanInfoItem.getCouponId())
                .build();
    }

    /**
     * 获取分期总余额
     *
     * @return Integer
     */
    private Integer getTermAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0
                : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }


    /**
     * 获取分期应还金额：（原始）应还金额=已还金额+（当前）剩余应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpSchdAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return getBnpPaidAmt(bnpType, loanTermItem) + getBnpLeftAmt(bnpType, loanTermItem);
    }

    /**
     * 获取分期已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpPaidAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getPaidAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期剩余余额
     *
     * @return Integer
     */
    private Integer getTermLeftAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0
                : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }
    /**
     * 获取分期剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getUnpaidAmt)
                .orElse(new Integer(0));
    }
    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private LoanBnpItemFeign getBnp(String bnpType, LoanTermItemFeign term) {
        List<LoanBnpItemFeign> bnpList = Optional.ofNullable(term).map(LoanTermItemFeign::getBnpList).orElse(null);
        return CollectionUtils.isEmpty(bnpList) ? null
                : bnpList.stream().filter(bnp -> bnp.getBnpType().equals(bnpType)).findFirst().orElse(null);
    }

    private TNQContractReqFeign convert2TnqContractReq(String uid, String range, List<String> productGroupCd,
                                                       List<String> stageOrderNoList, List<BusinessTypeEnum> businessTypeList,
                                                       List<StageOrderStatus> stageStatusList) {
        TNQContractReqFeign tnqContractReq = new TNQContractReqFeign();
        tnqContractReq.setUid(uid);
        tnqContractReq.setRange(range);
        tnqContractReq.setBillNos(stageOrderNoList);
        tnqContractReq.setProductGroupCd(productGroupCd);
        tnqContractReq.setBusinessTypes(ObjectUtils.isNotEmpty(businessTypeList)
                ? businessTypeList.stream().map(BusinessTypeEnum::name).collect(Collectors.toList()) : null);
        tnqContractReq.setStatuses(convert2LoanStatus(stageStatusList));
        return tnqContractReq;
    }

    /**
     * 新核心的订单状态转换为函数
     *
     * @return
     */
    public List<LoanStatus> convert2LoanStatus(List<StageOrderStatus> stageStatusList) {
        if (ObjectUtils.isEmpty(stageStatusList)) {
            return null;
        }
        List<String> loanStatusList = EnumConverter.orderStatus2LoanCoreLoanStatus(
                stageStatusList.stream().map(StageOrderStatus::name).collect(Collectors.toList()));
        return loanStatusList.stream().map(item -> LoanStatus.valueOf(item)).collect(Collectors.toList());
    }


}
