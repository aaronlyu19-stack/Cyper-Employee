package cn.caijiajia.fundcore.service.fundcore.common;


import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.CreditCheckService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 授信申请表操作类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 10:21
 * @Version 1.0
 **/
@Slf4j
@Service
public class CreditInfoService extends BaseDbService {

    @Autowired
    private CreditInfoMapper creditInfoMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private CommonService commonService;
    @Autowired
    @Lazy
    private LightAssetCreditService lightAssetCreditService;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    protected BankInfoConfigs bankInfoConfigs;
    @Autowired
    protected CreditCheckService creditCheckService;
    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;

    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;
    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;

    // 授信失败
    public static final List<String> CREDIT_FAIL_STATUS = Lists.newArrayList(CreditStatusEnum.FAILURE.name(),
            CreditStatusEnum.DENIED.name());
    // 授信成功
    public static final List<String> CREDIT_SUCCESS_STATUS = Lists.newArrayList(CreditStatusEnum.SUCCESS.name(),
            CreditStatusEnum.AUTHORIZED.name());
    // 授信不存在
    public static final List<String> CREDIT_UNCREATED_STATUS = Lists.newArrayList(CreditStatusEnum.UNCREATED.name());
    /**
     * 处理中状态
     */
    public static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());
    }

    public static final String RESPONSE_INFO_CREDIT_LIMIT_BEFORE_CAP_KEY = "creditLimitBeforeCap";
    public static final String RESPONSE_INFO_CREDIT_AVAILABLE_LIMIT_BEFORE_CAP_KEY = "creditAvailableLimitBeforeCap";

    /**
     * 根据具体参数查询CreditInfo
     *
     * @param uid
     * @param bank
     * @param assetId
     * @param shareGroup
     * @return
     */
    public CreditInfo queryCreditInfo(String uid, String bank, String assetId, String shareGroup) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteriaByParam(uid, bank, assetId, shareGroup)
                .apply(creditInfoExample)
                .andUidEqualTo(uid);
        creditInfoExample.setOrderByClause("id desc limit 1");
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    /**
     * 所有查询用户授信信息的都使用这个
     *
     * @param creditInfoCondition
     * @return
     */
    public CreditInfo queryCreditInfo(CreditInfoCondition creditInfoCondition) {
        if (creditInfoCondition == null || StringUtils.isBlank(creditInfoCondition.getUid())) {
            throw new RuntimeException("传入的condition为空");
        }
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria(creditInfoCondition)
                .apply(creditInfoExample)
                .andUidEqualTo(creditInfoCondition.getUid());
        creditInfoExample.setOrderByClause("id desc limit 1");
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    /**
     * 所有查询用户授信信息的都使用这个(返回带扩展字段)
     *
     * @param creditInfoCondition
     * @return
     */
    public CreditInfoWithBLOBs queryCreditInfoWithBLOBs(CreditInfoCondition creditInfoCondition) {
        if (creditInfoCondition == null || StringUtils.isBlank(creditInfoCondition.getUid())) {
            throw new RuntimeException("传入的condition为空");
        }
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria(creditInfoCondition)
                .apply(creditInfoExample)
                .andUidEqualTo(creditInfoCondition.getUid());
        creditInfoExample.setOrderByClause("id desc limit 1");
        List<CreditInfoWithBLOBs> creditInfos = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    /**
     * 获取授信信息，并封装不存在的情况
     *
     * @param uid
     * @param bankAware
     * @return
     */
    @Deprecated
    public CreditInfo getCreditInfoByUid(String uid, IBankAware bankAware) {
        // TODO 保留可能会有个性化取数用到
        CreditInfo creditInfo = queryCreditInfoByUid(uid);
        // 当前数据库中不存在授信申请
        if (creditInfo == null) {
            creditInfo = new CreditInfo();
            creditInfo.setCreditStatus(CreditStatusEnum.UNCREATED.name());
            creditInfo.setChannel(bankAware.getBank());
        }
        return creditInfo;
    }

    /**
     * 插入或修改授信记录
     *
     * @param applyCreditReq
     */
    public int insertOrUpdateCreditInfo(ApplyCreditInfo applyCreditReq) {
        int updateNum;
        CreditInfo creditInfo = queryCreditInfo(CreditInfoCondition.builder()
                .uid(applyCreditReq.getUid())
                .bank(applyCreditReq.getBank())
                .assetId(applyCreditReq.getAssetId())
                .shareGroup(applyCreditReq.getShareGroup()).build());
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        // 存储业务序号
        updateInfo.setRsv3(applyCreditReq.getBizSerial());


        // 命中断直连才更新扩展字段
        if (creditCheckService.getCutLineModeFlag(JSON.toJSONString(applyCreditReq.getParams()), null) || MapUtils.isNotEmpty(applyCreditReq.getParams())) {
            updateInfo.setRequestInfo(JSON.toJSONString(applyCreditReq.getParams()));
        }

        if (creditInfo != null) {
            updateInfo.setId(creditInfo.getId());
            updateInfo.setCreditStatus(CreditStatusEnum.PROCESSING.toString());
            updateInfo.setUpdatedAt(new Date());
            updateInfo.setShareGroup(applyCreditReq.getShareGroup());
            updateNum = creditInfoMapper.updateByPrimaryKeySelective(updateInfo);
            afterUpdateCreditInfo(applyCreditReq, creditInfo, creditInfo.getCreditStatus(), CreditStatusEnum.PROCESSING.name());
        } else {
            updateInfo.setUid(applyCreditReq.getUid());
            updateInfo.setChannel(applyCreditReq.getBank());
            updateInfo.setCreditStatus(CreditStatusEnum.CREATED.toString());
            updateInfo.setShareGroup(applyCreditReq.getShareGroup());

            updateNum = creditInfoMapper.insertSelective(updateInfo);
            afterUpdateCreditInfo(applyCreditReq, updateInfo, CreditStatusEnum.UNCREATED.name(), CreditStatusEnum.CREATED.name());
        }
        return updateNum;
    }

    private void afterUpdateCreditInfo(ApplyCreditInfo applyCreditReq, CreditInfo creditInfo, String beforeValue, String value) {
        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                .uid(creditInfo.getUid())
                .bizSerial(applyCreditReq.getBizSerial())
                .beforeValue(beforeValue)
                .value(value)
                .fund(creditInfo.getChannel())
                .requestInfo(JSONObject.toJSONString(creditInfo))
                .rsv3(applyCreditReq.getBizSerial())
                .build();
        operationLogService.saveLog(unifyOperationLogDto);
    }


    /**
     * 根据用户ID查询授信信息
     *
     * @param uid
     * @return
     */
    public CreditInfo queryCreditInfoByUid(String uid) {
        // TODO 保留可能会有个性化取数用到
        CreditInfoExample example = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(example).andUidEqualTo(uid);
        example.setOrderByClause("id desc limit 1");
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(example);
        return CollectionUtils.isEmpty(creditInfos) ? null : creditInfos.get(0);
    }

    /**
     * 根据用户ID查询授信信息多个
     *
     * @param uid
     * @return
     */
    public List<CreditInfo> queryCreditInfoMultipleByUid(String uid) {
        // TODO 保留可能会有个性化取数用到
        CreditInfoExample example = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(example).andUidEqualTo(uid);
        return creditInfoMapper.selectByExample(example);
    }

    /**
     * 根据用户ID查询授信信息集合
     *
     * @param uidList
     * @return
     */
    public List<CreditInfo> queryCreditInfoListByUid(List<String> uidList) {
        CreditInfoExample example = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(example).andUidIn(uidList);
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(example);
        return CollectionUtils.isEmpty(creditInfos) ? null : creditInfos;
    }

    /**
     * 根据用户ID查询授信信息集合
     *
     * @param uidList
     * @return
     */
    public List<CreditInfo> querySuccessCreditInfoListByUid(List<String> uidList) {
        CreditInfoExample example = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(example).andUidIn(uidList).andCreditStatusEqualTo(StatusEnum.SUCCESS.name());
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(example);
        return CollectionUtils.isEmpty(creditInfos) ? null : creditInfos;
    }


    /**
     * 查询用户在渠道下的授信情况
     *
     * @param uid     用户
     * @param channel 授信渠道
     * @return 授信信息
     */
    @Deprecated
    public CreditInfoWithBLOBs queryCreditInfo(String uid, String channel) {
        // TODO 保留可能会有个性化取数用到
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andUidEqualTo(uid).andChannelEqualTo(channel);
        creditInfoExample.setOrderByClause("id limit 1");
        List<CreditInfoWithBLOBs> creditInfos = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        if (CollectionUtils.isEmpty(creditInfos)) {
            return null;
        } else {
            return creditInfos.get(0);
        }
    }

    /**
     * 查询用户在渠道下的授信情况(包含扩展字段)，保留可能会有个性化取数用到
     *
     * @param uid     用户
     * @param channel 授信渠道
     * @return 授信信息
     */
    @Deprecated
    public CreditInfoWithBLOBs queryCreditInfoWithBLOBs(String uid, String channel) {
        // TODO 保留可能会有个性化取数用到
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andUidEqualTo(uid);
        creditInfoExample.setOrderByClause("id limit 1");
        List<CreditInfoWithBLOBs> creditInfos = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        if (CollectionUtils.isEmpty(creditInfos)) {
            return null;
        } else {
            return creditInfos.get(0);
        }
    }

    /**
     * 根据id查询授信表
     *
     * @param id
     * @return
     */
    public CreditInfoWithBLOBs queryCreditInfoByIdWithBLOBs(Integer id) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andIdEqualTo(id);
        creditInfoExample.setOrderByClause("id limit 1");
        List<CreditInfoWithBLOBs> creditInfos = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    /**
     * 授信申请存储申请流水号
     *
     * @param creditInfoCondition
     * @param applyNo
     */
    public void saveCreditApplyNoToCreditInfo(CreditInfoCondition creditInfoCondition, String applyNo) {
        CreditInfo creditInfo = queryCreditInfo(creditInfoCondition);

        if (creditInfo != null) {
            CreditInfoWithBLOBs updateCredit = new CreditInfoWithBLOBs();
            updateCredit.setId(creditInfo.getId());
            // 备用字段1存储授信申请号
            updateCredit.setRsv1(applyNo);
            creditInfoMapper.updateByPrimaryKeySelective(updateCredit);
        } else {
            throw new CjjServerException(ErrorResponse.CREDIT_NOT_FOUND_CODE,
                    ErrorResponse.CREDIT_NOT_FOUND_MSG);
        }
    }

    /**
     * 更新授信额度信息
     *
     * @param creditResultInfo
     */
    public void updateSpdbCreditLimitInfo(CreditApplyResult creditResultInfo, LendTransBo lendTransBo) {
        CreditInfo creditInfo = queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo != null && CreditStatusEnum.SUCCESS.toString().equals(creditInfo.getCreditStatus())) {
            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            //updateInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            updateInfo.setCreditNo(creditResultInfo.getCreditNo());
            updateInfo.setCreditLimit(creditResultInfo.getLimitAmt());
            updateInfo.setCreditAvailableLimit(creditResultInfo.getAvailLimitAmt());
            updateInfo.setResponseInfo(JSON.toJSONString(creditResultInfo));
//            updateInfo.setRsv1(creditResultInfo.getApplyNo());
            updateInfo.setRsv2(creditResultInfo.getCreditEndDt() == null ? (configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()) != null ?
                    DateUtils.dateToString(DateUtils.addDay(creditInfo.getCreditAt(), configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                    : null) :
                    DateUtils.dateToString(creditResultInfo.getCreditEndDt(), DateStyle.YYYY_MM_DD));
            updateInfo.setCreditAt(creditResultInfo.getCreditDate() == null ? creditInfo.getCreditAt() : creditResultInfo.getCreditDate());
//                if (StringUtils.isNotBlank(creditResultInfo.getCertNo())) {
//                    updateInfo.setCertNo(creditResultInfo.getCertNo());
//                }
            if (Objects.nonNull(creditResultInfo.getInterestRate())) {
                updateInfo.setFundInterestRate(creditResultInfo.getInterestRate());
            }
            creditInfoMapper.updateByPrimaryKeySelective(updateInfo);
            creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_INFO_SNAPSHOT).handler(CreditContext.builder()
                    .fund(creditInfo.getChannel())
                    .uid(creditInfo.getUid())
                    .lendTransBo(lendTransBo)
                    .needUpdateCreditInfoSnapshot(true).build());
        }
    }

    /**
     * 更新授信申请为成功
     *
     * @param creditResultInfo
     */
    public void updateCreditInfoSuccess(CreditApplyResult creditResultInfo, LendTransBo lendTransBo) {
        CreditInfoWithBLOBs creditInfo = queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null) {
            return;
        }

        // 设置授信申请时间
        setCreditRequestDate(creditResultInfo, creditInfo);

        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                .uid(creditInfo.getUid())
                .bizSerial(creditInfo.getRsv3())
                .beforeValue(creditInfo.getCreditStatus())
                .value(CreditStatusEnum.SUCCESS.name())
                .fund(creditInfo.getChannel())
                .requestInfo(JSONObject.toJSONString(creditInfo))
                .rsv3(creditInfo.getRsv3())
                .build();
        operationLogService.saveLog(unifyOperationLogDto);

        if (!CreditStatusEnum.SUCCESS.toString().equals(creditInfo.getCreditStatus())) {
            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            updateInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            updateInfo.setCreditNo(creditResultInfo.getCreditNo());
            if (BankEnum.FENQILEFUND.name().equals(creditInfo.getChannel())) {
                updateInfo.setCreditAt(new Date());
            }

            if (!StringUtils.isEmpty(creditResultInfo.getAgent())) {
                updateInfo.setUserType(creditResultInfo.getAgent());
            }

            if (creditResultInfo.getApplyNo() != null) {
                updateInfo.setCreditLimit(creditResultInfo.getLimitAmt() != null ? creditResultInfo.getLimitAmt() : null);
                updateInfo.setCreditAvailableLimit(creditResultInfo.getLimitAmt() != null ? creditResultInfo.getLimitAmt() : null);
                //厦门国际会返
                if (creditResultInfo.getAvailLimitAmt() != null && creditResultInfo.getAvailLimitAmt() > 0) {
                    updateInfo.setCreditAvailableLimit(creditResultInfo.getAvailLimitAmt());
                }
                updateInfo.setResponseInfo(JSONObject.toJSONString(creditResultInfo));
                updateInfo.setRsv1(creditResultInfo.getApplyNo());
                updateInfo.setRsv2(creditResultInfo.getCreditEndDt() == null ? configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()) != null ?
                        DateUtils.dateToString(DateUtils.addDay(new Date(), configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                        : null :
                        DateUtils.dateToString(creditResultInfo.getCreditEndDt(), DateStyle.YYYY_MM_DD));
                updateInfo.setCreditAt(creditResultInfo.getCreditDate() == null ? new Date() : creditResultInfo.getCreditDate());
                if (StringUtils.isNotBlank(creditResultInfo.getCertNo())) {
                    updateInfo.setCertNo(creditResultInfo.getCertNo());
                }
                if (Objects.nonNull(creditResultInfo.getInterestRate())) {
                    updateInfo.setFundInterestRate(creditResultInfo.getInterestRate());
                }

                updateInfo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
                // 保存资方账户编号
                Optional.ofNullable(creditResultInfo.getBankAccountNo()).ifPresent(updateInfo::setBankAccountNo);
                // 保存临时额度
//                Optional.ofNullable(creditResultInfo.getTemporaryTotalLimit()).ifPresent(updateInfo::setTemporaryTotalLimit);
//                Optional.ofNullable(creditResultInfo.getTemporaryAvailableLimit()).ifPresent(updateInfo::setTemporaryAvailableLimit);
//                Optional.ofNullable(creditResultInfo.getTemporaryDueDate()).ifPresent(dueDate -> updateInfo.setTemporaryDueDate(DateUtils.stringToDate(dueDate, DateStyle.YYYY_MM_DD)));

            }
            if (!StringUtils.isEmpty(creditInfo.getRequestInfo())) {
                updateInfo.setRequestInfo(creditInfo.getRequestInfo());
            }

            creditInfoMapper.updateByPrimaryKeySelective(updateInfo);

            saveCreditChangeLogByUid(creditInfo.getUid(), updateInfo.getCreditLimit(), updateInfo.getCreditStatus(), updateInfo.getCreditAvailableLimit());
        }
    }

    private static void setCreditRequestDate(CreditApplyResult creditResultInfo, CreditInfoWithBLOBs creditInfo) {
        try {
            Date creditApplyDate = Optional.ofNullable(creditResultInfo.getApplyDate()).orElse(new Date());
            JSONObject creditParams = Optional.ofNullable(creditInfo.getRequestInfo()).map(JSONObject::parseObject).orElseGet(JSONObject::new);
            creditParams.put("applyDate", DateUtils.dateToString(creditApplyDate, DateStyle.YYYY_MM_DD_HH_MM_SS));
            creditParams.put("creditContractNo", creditResultInfo.getCreditContractNo());
            creditInfo.setRequestInfo(JSONObject.toJSONString(creditParams));
        } catch (Exception e) {
            log.warn("set applyDate error", e);
        }
    }

    /**
     * 更新授信表为失败
     *
     * @param uid uid
     */
    public void updateCreditInfoFailForce(String uid) {
        try {
            CreditInfoWithBLOBs creditInfo = queryCreditInfoWithBLOBs(CreditInfoCondition.builder().uid(uid).build());
            if (creditInfo != null) {
                creditInfo.setCreditStatus(CreditStatusEnum.DENIED.toString());
                updateByPrimaryKey(creditInfo);
            }
        } catch (Exception e) {
            log.warn("update creditInfo fail! {}", e.getMessage());
        }
    }

    /**
     * 更新授信信息为失败
     *
     * @param creditInfo
     * @param result
     * @param lendTransBo
     */
    public int updateCreditInfoToFail(CreditInfo creditInfo, CreditApplyResult result, LendTransBo lendTransBo) {
        creditInfo = creditInfo == null ? queryCreditInfo(lendTransBo.getCreditInfoCondition()) : creditInfo;
        if (creditInfo != null && !CreditStatusEnum.DENIED.toString().equals(creditInfo.getCreditStatus())) {
            return updateCreditToFail(creditInfo, result, lendTransBo.getInsideReject(), lendTransBo.getRejectPhase());
        }
        return 0;
    }


    private int updateCreditToFail(CreditInfo creditInfo, CreditApplyResult result, boolean insideReject, String rejectPhase) {
        String failReason = StringUtils.isNotEmpty(result.getReason()) ? result.getReason() : result.getRetMsg();
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        updateInfo.setId(creditInfo.getId());
        // isInsideReject为true为撞库拒绝，否则是资方拒绝
        updateInfo.setResponseInfo(commonService.buildReason(failReason, insideReject ? null : creditInfo.getChannel()));
        updateInfo.setCreditStatus(CreditStatusEnum.DENIED.toString());
        updateInfo.setCreditAt(new Date());
        updateInfo.setRejectPhase(rejectPhase);
        Optional.ofNullable(result.getAgent()).ifPresent(updateInfo::setUserType);
        Optional.ofNullable(result.getCreditNo()).ifPresent(updateInfo::setCreditNo);

        if (creditInfo instanceof CreditInfoWithBLOBs) {
            setCreditRequestDate(result, (CreditInfoWithBLOBs) creditInfo);
            updateInfo.setRequestInfo(((CreditInfoWithBLOBs) creditInfo).getRequestInfo());
        }

        int num = creditInfoMapper.updateByPrimaryKeySelective(updateInfo);

        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                .uid(creditInfo.getUid())
                .bizSerial(creditInfo.getRsv3())
                .beforeValue(creditInfo.getCreditStatus())
                .value(CreditStatusEnum.DENIED.name())
                .fund(creditInfo.getChannel())
                .requestInfo(JSONObject.toJSONString(creditInfo))
                .rsv3(creditInfo.getRsv3())
                .build();
        operationLogService.saveLog(unifyOperationLogDto);

        return num;
    }

    /**
     * 根据applyNo查询授信信息
     *
     * @param applyNo
     * @return
     */
    public CreditInfo getCreditInfoByCreditNo(String applyNo) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andCreditNoEqualTo(applyNo);
        List<CreditInfoWithBLOBs> creditInfoWithBLOBs = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfoWithBLOBs);
    }

    /**
     * 根据applyNo查询授信信息
     *
     * @param applyNo
     * @return
     */
    public CreditInfo getCreditInfoByRsv1(String applyNo) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andRsv1EqualTo(applyNo);
        List<CreditInfoWithBLOBs> creditInfoWithBLOBs = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfoWithBLOBs);
    }

    /**
     * 提额成功，更新creditInfo表中的额度和授信结束日期等字段
     *
     * @param creditResultInfo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCreditLimitSuccess(CreditApplyResult creditResultInfo, LendTransBo lendTransBo) {
        CreditInfo creditInfo = queryCreditInfo(lendTransBo.getCreditInfoCondition());
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        updateInfo.setId(creditInfo.getId());
        updateInfo.setCreditLimit(creditResultInfo.getLimitAmt() != null ? creditResultInfo.getLimitAmt() : null);
        updateInfo.setCreditAvailableLimit(creditResultInfo.getLimitAmt() != null ? creditResultInfo.getLimitAmt() : null);
        if (!BankEnum.XIANBANK.name().equals(creditResultInfo.getBank())) {
            updateInfo.setRsv2(creditResultInfo.getCreditEndDt() == null ? configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()) != null ?
                    DateUtils.dateToString(DateUtils.addDay(creditResultInfo.getCreditDate(), configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                    : null :
                    DateUtils.dateToString(creditResultInfo.getCreditEndDt(), DateStyle.YYYY_MM_DD));
        }
        creditInfoMapper.updateByPrimaryKeySelective(updateInfo);
    }

    /**
     * 对于将资方openId与还呗uid绑定的资方，在调用fundgw时需要获取这个openId
     *
     * @param creditInfoCondition
     * @return
     */
    public String obtainFundOpenId(CreditInfoCondition creditInfoCondition) {
        CreditInfo creditInfo = queryCreditInfo(creditInfoCondition);
        if (creditInfo == null) {
            log.warn("授信用户uid=[{}]未在bankAccountNo字段绑定资方openId", creditInfoCondition.getUid());
            return null;
        }
        return StringUtils.isBlank(creditInfo.getBankAccountNo())
                ? creditInfo.getCertNo() : creditInfo.getBankAccountNo();
    }

    public void updateCreditInfo(Integer id, String userFlag) {
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        updateInfo.setId(id);
        updateInfo.setUserType(userFlag);
        creditInfoMapper.updateByPrimaryKeySelective(updateInfo);
    }


    /**
     * 资方回调通知额度变更
     *
     * @param accountChangeBo
     * @param creditInfo
     */
    public void updateCreditLimitByCallBack(AccountChangeBo accountChangeBo, CreditInfo creditInfo) {
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        updateInfo.setId(creditInfo.getId());
        updateInfo.setCreditLimit(accountChangeBo.getCurrentLimit());
        int availableLimit = IntegerMathUtil.add(IntegerMathUtil.minus(updateInfo.getCreditLimit(), creditInfo.getCreditLimit()), creditInfo.getCreditAvailableLimit());
        updateInfo.setCreditAvailableLimit(availableLimit < 0 ? 0 : (availableLimit > accountChangeBo.getCurrentLimit() ? accountChangeBo.getCurrentLimit() : availableLimit));
        updateInfo.setRsv2(accountChangeBo.getValidityEndDate() == null ? configs.getSingleCreditEffectiveDay().get(accountChangeBo.getBank()) != null ?
                DateUtils.dateToString(DateUtils.addDay(accountChangeBo.getValidityEndDate(), configs.getSingleCreditEffectiveDay().get(accountChangeBo.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                : null :
                DateUtils.dateToString(accountChangeBo.getValidityEndDate(), DateStyle.YYYY_MM_DD));
        // 钱小乐授信额度超上限时盖帽处理
        if (BankEnum.BRQXL.name().equals(creditInfo.getChannel()) || BankEnum.BRFUND.name().equals(creditInfo.getChannel())) {
            // 更新到 response_info 字段
            CreditInfoWithBLOBs originCreditInfo = this.queryCreditInfoByIdWithBLOBs(creditInfo.getId());
            int occupiedCreditLimit = IntegerMathUtil.minus(creditInfo.getCreditLimit(), creditInfo.getCreditAvailableLimit());
            int creditAvailableLimitBeforeCap = IntegerMathUtil.minus(accountChangeBo.getCreditLimitBeforeCap(), occupiedCreditLimit);
            creditAvailableLimitBeforeCap = Math.max(creditAvailableLimitBeforeCap, 0);
            String updatedResponseInfo = this.updateCreditLimitBeforeCapToResponseInfo(
                    creditInfo.getUid(),
                    creditInfo.getChannel(),
                    originCreditInfo.getResponseInfo(),
                    accountChangeBo.getCreditLimitBeforeCap(),
                    creditAvailableLimitBeforeCap
            );
            updateInfo.setResponseInfo(updatedResponseInfo);
        }
        creditInfoMapper.updateByPrimaryKeySelective(updateInfo);

    }

    public void updateCreditAvailableAmount(CreditInfo creditInfo, BigDecimal availvableAmount) {
        CreditInfoWithBLOBs req = new CreditInfoWithBLOBs();
        req.setId(creditInfo.getId());
        req.setCreditAvailableLimit(availvableAmount.intValue());
        this.creditInfoMapper.updateByPrimaryKeySelective(req);
    }

    public void updateCreditAmount(Integer id, BigDecimal availableAmount, BigDecimal creditAmount) {
        CreditInfoWithBLOBs req = new CreditInfoWithBLOBs();
        req.setId(id);
        req.setCreditAvailableLimit(availableAmount.intValue());
        Optional.ofNullable(creditAmount).ifPresent(amount -> req.setCreditLimit(amount.intValue()));
        this.creditInfoMapper.updateByPrimaryKeySelective(req);
    }

    public List<CreditInfo> batchQueryCreditInfo(Long minId, Integer limit) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample)
                .andIdGreaterThan(minId.intValue())
                .andBankAccountNoIsNull();
        creditInfoExample.setOrderByClause(" id limit " + limit);
        return this.creditInfoMapper.selectByExample(creditInfoExample);

    }

    public void updateCreditInfoById(CreditInfoWithBLOBs creditInfo) {
        this.creditInfoMapper.updateByPrimaryKeySelective(creditInfo);
    }

    public CreditInfo querySuccessCreditInfo(CreditInfoCondition creditInfoCondition) {
        creditInfoCondition.setCreditStatus(StatusEnum.SUCCESS.name());
        CreditInfoExample creditInfoExample = createCreditInfoExample(creditInfoCondition);
        creditInfoExample.setOrderByClause("id desc limit 1");
        List<CreditInfo> creditInfos = this.creditInfoMapper.selectByExample(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    /**
     * 创建查询条件
     *
     * @param creditInfoCondition
     * @return
     */
    private CreditInfoExample createCreditInfoExample(CreditInfoCondition creditInfoCondition) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        CreditInfoExample.Criteria criteria = initCreditInfoExampleCriteria(creditInfoCondition).apply(creditInfoExample);
        Optional.ofNullable(creditInfoCondition.getUid()).ifPresent(criteria::andUidEqualTo);
        Optional.ofNullable(creditInfoCondition.getCreditStatus()).ifPresent(criteria::andCreditStatusEqualTo);
        Optional.ofNullable(creditInfoCondition.getCertNo()).ifPresent(criteria::andCertNoEqualTo);
        Optional.ofNullable(creditInfoCondition.getRsv1()).ifPresent(criteria::andRsv1EqualTo);
        Optional.ofNullable(creditInfoCondition.getRsv2()).ifPresent(criteria::andRsv2EqualTo);
        Optional.ofNullable(creditInfoCondition.getRsv3()).ifPresent(criteria::andRsv3EqualTo);
        Optional.ofNullable(creditInfoCondition.getCreditNo()).ifPresent(criteria::andCreditNoEqualTo);

        return creditInfoExample;
    }

    public void updateAccountStatusAndFundInterestRateById(Integer id, String accountStatus, BigDecimal fundInterestRate) {
        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setId(id);
        Optional.ofNullable(accountStatus).ifPresent(creditInfo::setAccountStatus);
        Optional.ofNullable(fundInterestRate).ifPresent(creditInfo::setFundInterestRate);
        this.creditInfoMapper.updateByPrimaryKeySelective(creditInfo);
    }

    /**
     * 记录授信信息变更操作日志
     *
     * @param uid
     * @param creditLimit
     */
    public void saveCreditChangeLogByUid(String uid, Integer creditLimit, String creditStatus, Integer availableLimit) {
        if (creditLimit == null && StringUtils.isEmpty(creditStatus)) {
            return;
        }
        lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(uid).limit(creditLimit).availableLimit(availableLimit).creditStatus(creditStatus).build());
    }

    /**
     * 插入授信信息并且发送变更通知
     *
     * @param lendTransBo
     * @param result
     */
    public void insertOrUpdateCreditInfoRecordAndNotifyChange(LendTransBo lendTransBo, CreditRealAccountResult result) {
        CreditInfo queryCreditInfo = queryCreditInfo(lendTransBo.getCreditInfoCondition());
        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        if (queryCreditInfo == null) {
            creditInfo.setUid(lendTransBo.getUid());
            creditInfo.setChannel(lendTransBo.getBank());
            creditInfo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
            creditInfo.setCreditAt(DateUtils.stringToDate(result.getLimitEffectiveDate()));
            creditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            creditInfo.setCreditLimit(new BigDecimal(result.getCreditLimit()).multiply(BigDecimal.valueOf(100)).intValue());
            creditInfo.setCreditAvailableLimit(new BigDecimal(result.getAvailableLimit()).multiply(BigDecimal.valueOf(100)).intValue());
            Optional<ProductRatesInfo> optional = result.getProductInfo().stream().filter(e -> "等额本金".equals(e.getRepayMethod())).findFirst();
            if (optional.isPresent()) {
                creditInfo.setFundInterestRate(new BigDecimal(optional.get().getYearRate()));
            }
            creditInfo.setRsv2(DateUtils.stringToString(result.getLimitExpireDate(), "yyyy-MM-dd"));
            creditInfo.setRsv3(lendTransBo.getBizSerial());
            creditInfoMapper.insertSelective(creditInfo);
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                    .uid(lendTransBo.getUid())
                    .bizSerial(lendTransBo.getBizSerial())
                    .beforeValue(CreditStatusEnum.UNCREATED.name())
                    .value(CreditStatusEnum.SUCCESS.name())
                    .fund(lendTransBo.getBank())
                    .requestInfo(JSONObject.toJSONString(queryCreditInfo))
                    .rsv3(lendTransBo.getBizSerial())
                    .build();
            operationLogService.saveLog(unifyOperationLogDto);
        } else {
            creditInfo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
            creditInfo.setCreditAt(DateUtils.stringToDate(result.getLimitEffectiveDate()));
            creditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            creditInfo.setCreditLimit(new BigDecimal(result.getCreditLimit()).multiply(BigDecimal.valueOf(100)).intValue());
            creditInfo.setCreditAvailableLimit(new BigDecimal(result.getAvailableLimit()).multiply(BigDecimal.valueOf(100)).intValue());
            Optional<ProductRatesInfo> optional = result.getProductInfo().stream().filter(e -> "等额本金".equals(e.getRepayMethod())).findFirst();
            if (optional.isPresent()) {
                creditInfo.setFundInterestRate(new BigDecimal(optional.get().getYearRate()));
            }
            creditInfo.setRsv2(DateUtils.stringToString(result.getLimitExpireDate(), "yyyy-MM-dd"));
            creditInfo.setId(queryCreditInfo.getId());
            creditInfoMapper.updateByPrimaryKeySelective(creditInfo);
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                    .uid(lendTransBo.getUid())
                    .bizSerial(lendTransBo.getBizSerial() != null ? lendTransBo.getBizSerial() : queryCreditInfo.getRsv3())
                    .beforeValue(creditInfo.getCreditStatus())
                    .value(CreditStatusEnum.SUCCESS.name())
                    .fund(lendTransBo.getBank())
                    .requestInfo(JSONObject.toJSONString(queryCreditInfo))
                    .rsv3(queryCreditInfo.getRsv3())
                    .build();
            operationLogService.saveLog(unifyOperationLogDto);
        }
        saveCreditChangeLogByUid(lendTransBo.getUid(),
                new BigDecimal(result.getCreditLimit()).multiply(BigDecimal.valueOf(100)).intValue(),
                result.getRealAccountStatus(),
                new BigDecimal(result.getAvailableLimit()).multiply(BigDecimal.valueOf(100)).intValue());

    }

    /**
     * 更新授信信息
     *
     * @param creditInfoWithBLOBs
     */
    public void updateCreditInfoByBo(CreditInfoWithBLOBs creditInfoWithBLOBs) {
        creditInfoMapper.updateByPrimaryKeySelective(creditInfoWithBLOBs);
    }

    public void updateByPrimaryKey(CreditInfo creditInfo) {
        creditInfoMapper.updateByPrimaryKey(creditInfo);
    }

    public List<CreditInfo> getCreditInfosByCreditAtAndCreditStatus(Date creditAt, List<String> creditStatus) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andCreditAtEqualTo(creditAt).andCreditStatusIn(creditStatus);
        return creditInfoMapper.selectByExample(creditInfoExample);
    }

    public void updateByPrimaryKeySelective(CreditInfoWithBLOBs updateInfo) {
        creditInfoMapper.updateByPrimaryKeySelective(updateInfo);
    }

    /**
     * 更新memberId查询
     *
     * @param memberId
     * @return
     */
    public CreditInfo queryCreditInfoByCertNo(String memberId) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andCertNoEqualTo(memberId);
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    public void insertDeniedInfo(ApplyCreditReq applyCreditReq, String msg, boolean isInsideReject) {
        CreditInfoWithBLOBs newCreditInfo = new CreditInfoWithBLOBs();
        newCreditInfo.setUid(applyCreditReq.getUid());
        newCreditInfo.setChannel(applyCreditReq.getBankEnum().name());
        newCreditInfo.setCreditStatus(CreditStatusEnum.DENIED.toString());
        newCreditInfo.setResponseInfo(msg);
        newCreditInfo.setRejectPhase(isInsideReject ? RejectPhaseEnum.CREDIT_FAILED_IN.name() : RejectPhaseEnum.CREDIT_FAILED_OUT.name());
        creditInfoMapper.insertSelective(newCreditInfo);

        if (isInsideReject) {
            return;//内部撞库拒绝 不插操作流水，未重新授信
        }

        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                .uid(applyCreditReq.getUid())
                .beforeValue(CreditStatusEnum.UNCREATED.name())
                .value(CreditStatusEnum.DENIED.name())
                .fund(applyCreditReq.getBankEnum().name())
                .requestInfo(JSONObject.toJSONString(applyCreditReq))
                .build();
        operationLogService.saveLog(unifyOperationLogDto);
    }

    /**
     * 轻重资产禁申期的检查
     *
     * @param bank
     * @param creditInfo
     * @return
     */
    public boolean checkFundForBidden(String bank, CreditInfo creditInfo) {
        boolean creditCheckForbiddenResult = false;
        //优先取资金配置中心
        Integer fundForbidden = configurationService.getCreditForbiddenDay(bank, bank);
        if (bankInfoConfigs.getFundForbiddenConf().containsKey(bank) && fundForbidden == null) {
            fundForbidden = Optional.ofNullable(bankInfoConfigs.getFundForbiddenConf().get(bank)).orElse(0);
        }
        if (fundForbidden != null) {
            Date lastForbiddenDay = DateUtils.addDay(creditInfo.getCreditAt() != null ? creditInfo.getCreditAt() : creditInfo.getCreatedAt(), fundForbidden);
            creditCheckForbiddenResult = DateUtils.compareDate(lastForbiddenDay, new Date()) <= 0;
        }
        return creditCheckForbiddenResult;
    }

    public boolean checkFundForBiddenToSingle(String bank, CreditInfo creditInfo) {
        boolean creditCheckForbiddenResult = true;
        String forbiddenCreditDayKey = "forbiddenCreditDay";
        Map bankProperties = configs.getBankProperties().get(bank);
        if (MapUtils.isNotEmpty(bankProperties) && !Objects.isNull(bankProperties.get(forbiddenCreditDayKey))) {
            int forbiddenCreditDay = (int) Optional.ofNullable(bankProperties.get(forbiddenCreditDayKey)).orElse(0);
            Date lastForbiddenDay = DateUtils.addDay(creditInfo.getCreditAt() != null ? creditInfo.getCreditAt() : creditInfo.getCreatedAt(), forbiddenCreditDay);
            creditCheckForbiddenResult = DateUtils.compareDate(lastForbiddenDay, new Date()) <= 0;
        }
        return creditCheckForbiddenResult;
    }

    public List<CreditInfo> queryCreditTimeOutData(Date beginDate, Date endDate, List<String> creditFinallyStatus) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andUpdatedAtBetween(beginDate, endDate).andCreditStatusNotIn(creditFinallyStatus);
        return creditInfoMapper.selectByExample(creditInfoExample);
    }

    /**
     * 对应业务日期的授信信息
     *
     * @param bizDate
     * @return
     */
    public List<CreditInfoWithBLOBs> queryBlobsByCreditAt(Date bizDate) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample)
                .andCreditAtBetween(new DateTime(bizDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(bizDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andCreditStatusEqualTo(CreditStatusEnum.SUCCESS.name());
        return creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
    }

    public List<CreditInfo> queryByCreditAt(Date bizDate) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample)
                .andCreditAtBetween(new DateTime(bizDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(bizDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andCreditStatusEqualTo(CreditStatusEnum.SUCCESS.name());
        return creditInfoMapper.selectByExample(creditInfoExample);
    }

    /**
     * 根据更新时间查询授信记录
     */
    public List<CreditInfo> queryCreditInfoByDate(Date beginDate, Date endDate) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andUpdatedAtBetween(beginDate, endDate);
        return creditInfoMapper.selectByExample(creditInfoExample);
    }

    /**
     * 按日期分段查询再拼接
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @param creditStatusEnum 信用状态枚举
     * @param segmentDays 分段天数
     * @return {@link List }<{@link CreditInfo }>
     */
    public List<CreditInfo> queryCreditInfoByCreatedDateSegmentDays(Date beginDate, Date endDate,
                                                        CreditStatusEnum creditStatusEnum, int segmentDays) {
        List<CreditInfo> result = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(beginDate);
        while (calendar.getTime().before(endDate)) {
            Date segmentStart = calendar.getTime();
            calendar.add(Calendar.DAY_OF_MONTH, segmentDays);
            Date segmentEnd = calendar.getTime().after(endDate) ? endDate : calendar.getTime();
            // 执行分段查询
            List<CreditInfo> segment = queryCreditInfoByCreatedDate(segmentStart, segmentEnd, creditStatusEnum);
            result.addAll(segment);
        }
        return result;
    }

    /**
     * 根据创建时间查询授信记录，筛选授信未过期的
     *
     * @param beginDate 开始日期
     * @param endDate 结束日期
     * @param creditStatusEnum 信用状态枚举
     * @return {@link List }<{@link CreditInfo }>
     */
    public List<CreditInfo> queryCreditInfoByCreatedDate(Date beginDate, Date endDate,CreditStatusEnum creditStatusEnum) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria().apply(creditInfoExample).andCreatedAtBetween(beginDate, endDate)
                .andCreditStatusEqualTo(creditStatusEnum.name())
                .andRsv2GreaterThanOrEqualTo(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        return creditInfoMapper.selectByExample(creditInfoExample);
    }

    /**
     * 更新条件为id+授信总额+授信有效额度
     *
     * @param creditInfo
     * @param creditLimit       授信总额
     * @param creditAvailAmount 实际有效额度
     */
    public void updateLimitByAccountant(CreditInfo creditInfo, Integer creditLimit, Integer creditAvailAmount) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        CreditInfoExample.Criteria criteria = initCreditInfoExampleCriteria()
                .apply(creditInfoExample)
                .andIdEqualTo(creditInfo.getId());

        Optional.ofNullable(creditInfo.getCreditLimit()).ifPresent(criteria::andCreditLimitEqualTo);
        Optional.ofNullable(creditInfo.getCreditAvailableLimit()).ifPresent(criteria::andCreditAvailableLimitEqualTo);

        CreditInfoWithBLOBs updateCredit = new CreditInfoWithBLOBs();
        updateCredit.setCreditAvailableLimit(creditAvailAmount);
        if (creditLimit != null) {
            updateCredit.setCreditLimit(creditLimit);
        }
        int updNm = creditInfoMapper.updateByExampleSelective(updateCredit, creditInfoExample);
        if (updNm != 1) {
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, "更新授信额度失败，原数据可能已变更");
        }
    }

    /**
     * 根据uid + 流水号获取授信数据
     *
     * @param uid       用户uid
     * @param bizSerial 流水号
     * @return 返回授信数据
     */
    public CreditInfo queryCreditInfoByUidAndBizSerial(String uid, String bizSerial) {
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        initCreditInfoExampleCriteria()
                .apply(creditInfoExample)
                .andUidEqualTo(uid).andRsv3EqualTo(bizSerial);
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(creditInfoExample);
        return MoreCollectionUtils.getFirst(creditInfos);
    }

    /**
     * 保存授信记录
     *
     * @param creditInfo
     */
    public void insertSelective(CreditInfoWithBLOBs creditInfo) {
        creditInfoMapper.insertSelective(creditInfo);
    }

    /**
     * 清除授信账户状态缓存
     *
     * @param uid
     * @param bank
     */
    public void deleteCreditAccountStatusCache(String uid, String bank, String assetId) {
        // 输入校验
        if (uid == null || bank == null || uid.trim().isEmpty() || bank.trim().isEmpty()) {
            return;
        }

        try {
            String redisKey1 = inputItemReqResolverService.covertRedisKey(InputItemSupportEnum.CREDIT_ACCOUNT_STATUS.getInputName(), bank, uid, assetId);
            String redisKey2 = inputItemReqResolverService.covertRedisKey(InputItemSupportEnum.ALL_CREDIT_INFO.getInputName(), bank, uid, assetId);
            String redisKey3 = inputItemReqResolverService.covertRedisKey(InputItemSupportEnum.CREDIT_AVAIL_AMOUNT.getInputName(), bank, uid, assetId);
            String redisKey4 = String.format("CREDIT_INFO_CACHE_UID:%s_BANK:%s", uid, bank);
            String redisKey5 = String.format("fundcore:%s:%s:%s", "availableStages", assetId, uid);
            if (redisSerivce.hasKey(redisKey1)) {
                log.info("清除授信用户账户信息缓存{}", redisKey1);
                redisSerivce.delete(new String[]{redisKey1});
            }
            if (redisSerivce.hasKey(redisKey2)) {
                log.info("清除授信用户账户信息缓存{}", redisKey2);
                redisSerivce.delete(new String[]{redisKey2});
            }
            if (redisSerivce.hasKey(redisKey3)) {
                log.info("清除授信用户可用额度信息缓存{}", redisKey3);
                redisSerivce.delete(new String[]{redisKey3});
            }
            if (redisSerivce.hasKey(redisKey4)) {
                log.info("清除授信信息缓存{}", redisKey4);
                redisSerivce.delete(new String[]{redisKey4});
            }
            if (redisSerivce.hasKey(redisKey5)) {
                log.info("清除可用分期期数信息缓存{}", redisKey5);
                redisSerivce.delete(new String[]{redisKey5});
            }
        } catch (Exception e) {
            log.warn("清除授信账户状态缓存失败", e);
        }
    }

    /**
     * 直接保存授信需要的所有信息
     *
     * @param creditInfo 授信表完整信息
     */
    public void insertCreditInfoAllData(CreditInfoWithBLOBs creditInfo) {
        // 保存本次授信记录
        insertSelective(creditInfo);
        creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_INFO_SNAPSHOT).handler(CreditContext.builder()
                .fund(creditInfo.getChannel()).uid(creditInfo.getUid()).creditInfo(creditInfo).build());
    }

    /**
     * 使用beanCopy将新的数据copy到本地的数据，进行数据覆盖
     *
     * @param localCreditInfo 本地数据
     * @param newCreditInfo   新数据
     */
    public void updateLocalCreditInfoByInfo(CreditInfoWithBLOBs localCreditInfo, CreditInfoWithBLOBs newCreditInfo) {
        newCreditInfo.setId(localCreditInfo.getId());
        updateByPrimaryKeySelective(newCreditInfo);
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        creditInfoExample.createCriteria().andIdEqualTo(localCreditInfo.getId());
        List<CreditInfoWithBLOBs> creditInfoWithBLOBs = creditInfoMapper.selectByExampleWithBLOBs(creditInfoExample);
        if (CollectionUtils.isEmpty(creditInfoWithBLOBs)) {
            return;
        }
        creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_INFO_SNAPSHOT).handler(CreditContext.builder()
                .fund(localCreditInfo.getChannel()).uid(localCreditInfo.getUid()).creditInfo(creditInfoWithBLOBs.get(0))
                .needUpdateCreditInfoSnapshot(true).build());

    }


    /**
     * 根据订单获取授信信息，并判断是否存在相关快照信息，如果有优先取快照信息
     *
     * @param stageOrder 查询条件
     * @return 返回授信信息
     */
    public CreditInfoWithBLOBs getCreditInfoUnionSnapshot(StageOrder stageOrder) {
        try {
            CreditInfoWithBLOBs creditInfo = queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());

            if (stageOrder.getCreditApplyNo() != null && creditInfo != null && !stageOrder.getCreditApplyNo().equals(creditInfo.getRsv1())) {
                CreditInfoSnapshotWithBLOBs snapshotWithBLOBs = creditInfoSnapshotService.queryCreditInfoSnapshotBlobsByApplyNo(stageOrder.getCreditApplyNo());
                if (snapshotWithBLOBs != null && snapshotWithBLOBs.getCertNo() != null) {
                    CreditInfoWithBLOBs result = new CreditInfoWithBLOBs();
                    BeanUtils.copyProperties(snapshotWithBLOBs, result);
                    result.setRsv1(snapshotWithBLOBs.getCreditApplyNo());
                    result.setRsv3(snapshotWithBLOBs.getBizSerial() != null ? snapshotWithBLOBs.getBizSerial() : creditInfo.getRsv3());
                    result.setCreditAt(snapshotWithBLOBs.getCreditBeginDate());
                    result.setCertNo(snapshotWithBLOBs.getCertNo() != null ? snapshotWithBLOBs.getCertNo() : creditInfo.getCertNo());
                    result.setCreditNo(snapshotWithBLOBs.getCreditNo() != null ? snapshotWithBLOBs.getCreditNo() : creditInfo.getCreditNo());
                    result.setBankAccountNo(snapshotWithBLOBs.getBankAccountNo() != null ? snapshotWithBLOBs.getBankAccountNo() : creditInfo.getBankAccountNo());
                    result.setResponseInfo(snapshotWithBLOBs.getResponseInfo() != null ? snapshotWithBLOBs.getResponseInfo() : creditInfo.getResponseInfo());
                    return result;
                }
            }
            return creditInfo;
        } catch (Exception e) {
            log.warn("getCreditInfoUnionSnapshot,exception,{}", JSONObject.toJSONString(stageOrder), e);
            return null;
        }

    }

    /**
     * 将盖帽前资方返回的授信额度信息写入到response_info
     * @param uid 用户id
     * @param bank 资方code
     * @param originResponseInfo 原response_info字段值
     * @param creditLimitBeforeCap 盖帽前授信额度
     * @param creditAvailableLimitBeforeCap 盖帽前可用额度
     * @return String 写入盖帽前额度信息后，response_info字段的json字符串
     */
    public String updateCreditLimitBeforeCapToResponseInfo(String uid, String bank, String originResponseInfo, Integer creditLimitBeforeCap, Integer creditAvailableLimitBeforeCap) {
        try {
            JSONObject responseInfo;
            if (StringUtils.isBlank(originResponseInfo)) {
                responseInfo = new JSONObject();
            } else {
                responseInfo = JSON.parseObject(originResponseInfo);
            }
            responseInfo.put(RESPONSE_INFO_CREDIT_LIMIT_BEFORE_CAP_KEY, creditLimitBeforeCap);
            responseInfo.put(RESPONSE_INFO_CREDIT_AVAILABLE_LIMIT_BEFORE_CAP_KEY, creditAvailableLimitBeforeCap);
            return responseInfo.toJSONString();
        } catch (Exception e) {
            log.warn("更新盖帽前授信额度信息到response_info中失败，用户id={}，bank={}，原始response_info={}，creditLimitBeforeCap={}，creditAvailableLimitBeforeCap={}",
                    uid,
                    bank,
                    originResponseInfo,
                    creditLimitBeforeCap,
                    creditAvailableLimitBeforeCap,
                    e);
            return originResponseInfo;
        }
    }
}
