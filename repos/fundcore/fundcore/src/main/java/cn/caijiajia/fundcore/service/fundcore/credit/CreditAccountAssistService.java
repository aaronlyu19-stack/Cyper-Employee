package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditResp;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.bo.account.AccountInfoBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CreditAccountRespExtend;
import cn.caijiajia.fundcore.bo.credit.CreditCacheBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

import static cn.caijiajia.loanutil.enums.CreditStatusEnum.PROCESSING;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.UNCREATED;

@Slf4j
@Service
public class CreditAccountAssistService implements ICreditAccountService {

    @Resource
    protected DistributedLock distributedLock;

    @Autowired
    protected RedisSerivce redisSerivce;

    @Autowired
    protected CreditInfoService creditInfoService;

    @Autowired
    protected BizFlowFactory bizFlowFactory;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    @Autowired
    protected Configs configs;
    @Autowired
    private FundCoreService fundCoreService;
    @Autowired
    protected BankInfoConfigs bankInfoConfigs;

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 授信信息 缓存中key的前缀
     */
    public static String CREDIT_INFO_REDIS_KEY_PREFIX = "CREDIT_INFO_CACHE_UID:%s_BANK:%s";

    @Override
    public ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq) {
        return null;
    }

    /**
     * CD2-1049
     *
     * @param req
     * @return
     */
    @Override
    public CreditAccountRespExtend getCreditAccountInfoCommon(CreditAccountReq req) {
        // 用户的额度、账户状态信息，先查询缓存中是否有，没有再调资方的接口查询最新额度、账户状态
        CreditCacheBo creditCacheBo;
        String redisKey = String.format(CREDIT_INFO_REDIS_KEY_PREFIX, req.getUid(), req.getBank());
        String creditCacheInfo = redisSerivce.cacheContain(redisKey) ? redisSerivce.get(redisKey) : null;
        if (StringUtils.isNotBlank(creditCacheInfo)) {
            creditCacheBo = JSONObject.parseObject(creditCacheInfo, CreditCacheBo.class);
            if (StringUtils.isNotBlank(creditCacheBo.getAccountStatus())) {
                return buildCreditAccountRespExtend(req.getUid(), creditCacheBo.getCreditLimitAmt(),
                        creditCacheBo.getCreditAvailableAmt(), creditCacheBo.getCreditAvailableAmt(),
                        DateUtils.stringToDate(creditCacheBo.getCreditEndDate(), DateStyle.YYYYMMDD),
                        creditCacheBo.getAccountStatus());
            }
        }
        // 缓存中账户状态为空，查询数据库 根据授信状态，决定是否去资方接口查询
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(req.getUid()).bank(req.getBank())
                .assetId(req.getAssetId()).build());
        if (creditInfo == null || !CreditStatusEnum.SUCCESS.toString().equals(creditInfo.getCreditStatus())) {
            return buildCreditAccountRespExtend(req.getUid(), 0, 0, 0, null, "");
        } else {
            if (StringUtils.isNotBlank(creditInfo.getAccountStatus())) {
                return buildCreditAccountRespExtend(req.getUid(), creditInfo.getCreditLimit(), creditInfo.getCreditAvailableLimit(),
                        creditInfo.getCreditAvailableLimit(), creditInfo.getCreditAt(), creditInfo.getAccountStatus());
            } else {
                try {
                    creditCacheBo = setCreditCacheBo(creditInfo, new Date());
                    Date creditEndDate = StringUtils.isNotBlank(creditCacheBo.getCreditEndDate()) ? DateUtils.stringToDate(creditCacheBo.getCreditEndDate(), DateStyle.YYYYMMDD) : null;
                    return buildCreditAccountRespExtend(req.getUid(), creditCacheBo.getCreditLimitAmt(), creditCacheBo.getCreditAvailableAmt(),
                            creditCacheBo.getCreditAvailableAmt(), creditEndDate, creditCacheBo.getAccountStatus());
                } catch (CjjClientException e) {
                    log.warn("error getCreditAccountInfoCommon has CjjClientException e={}" + e.getMessage());
                    return buildCreditAccountRespExtend(req.getUid(), creditInfo.getCreditLimit(), creditInfo.getCreditAvailableLimit(),
                            creditInfo.getCreditAvailableLimit(), creditInfo.getCreditAt(), "0");
                }
            }
        }
    }

    /**
     * build 查询授信账户信息 扩展 返回
     *
     * @param uid
     * @param creditLimit
     * @param availLimit
     * @param canLendAmount
     * @param creditEndDate
     * @return
     */
    private CreditAccountRespExtend buildCreditAccountRespExtend(String uid, Integer creditLimit, Integer availLimit, Integer canLendAmount, Date creditEndDate, String accountStatus) {
        return CreditAccountRespExtend.builder()
                .uid(uid)
                .creditLimit(creditLimit)
                .availableLimit(availLimit)
                .canLendMaxAmount(canLendAmount)
                .creditEndDate(creditEndDate)
                .accountStatus(fundCoreService.changeAccountStatus(accountStatus))
                .build();
    }

    @Override
    public CreditAccountResp getCreditAccountInfo(@NotNull CreditAccountReq req) {
        // 用户的额度信息，先查询缓存中是否有，没有再调资方的接口查询最新额度
        String redisKey = String.format(CREDIT_INFO_REDIS_KEY_PREFIX, req.getUid(), req.getBank());
        String creditCacheInfo = redisSerivce.cacheContain(redisKey) ? redisSerivce.get(redisKey) : null;
        if (StringUtils.isNotBlank(creditCacheInfo)) {
            return buildCreditAccountResp(req.getUid(), req.getBank(), req.getAssetId());
        } else {
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            if (creditInfo == null) {
                return buildCreditAccountResp(req.getUid(), req.getBank(), req.getAssetId());
            }
            // 调用资方查询最新额度、账户状态，并保存到表
            setCreditCacheBo(creditInfo, new Date());
        }
        return buildCreditAccountResp(req.getUid(), req.getBank(), req.getAssetId());
    }

    /**
     * build 查询授信账户信息 返回
     */
    public CreditAccountResp buildCreditAccountResp(String uid, String bank, String assetId) {
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(uid).bank(bank).assetId(assetId).build());

        return CreditAccountResp.builder()
                .uid(uid)
                .creditLimit(Optional.ofNullable(creditInfo).map(CreditInfo::getCreditLimit).orElse(0))
                .availableLimit(Optional.ofNullable(creditInfo).map(CreditInfo::getCreditAvailableLimit).orElse(0))
                .canLendMaxAmount(Optional.ofNullable(creditInfo).map(CreditInfo::getCreditAvailableLimit).orElse(0))
                .creditEndDate(Optional.ofNullable(creditInfo).map(info -> DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD)).orElse(null))
                .accountActivityStatus(convertAccountStatus(creditInfo))
                .fundAccountStatus(creditInfo.getAccountStatus())
                .creditStatus(creditInfo.getCreditStatus())
//                .temporaryAvailableLimit(Optional.ofNullable(creditInfo).map(CreditInfo::getTemporaryAvailableLimit).orElse(0))
//                .temporaryTotalLimit(Optional.ofNullable(creditInfo).map(CreditInfo::getTemporaryTotalLimit).orElse(0))
//                .temporaryDueDate(Optional.ofNullable(creditInfo).map(info -> creditInfo.getTemporaryDueDate()).orElse(null))

                .build();
    }

    /**
     * 账户状态转换
     */
    private String convertAccountStatus(CreditInfo creditInfo) {

        return Optional.ofNullable(creditInfo)
                .filter(info -> info.getCreditStatus() != null && CreditStatusEnum.SUCCESS.toString().equals(info.getCreditStatus()))
                .filter(info -> info.getAccountStatus() != null && AccountStatusEnum.NORMAL.getCode().equals(info.getAccountStatus()))
                .filter(info -> info.getRsv2() != null && DateUtils.compareDate(DateUtils.stringToDate(info.getRsv2(), DateStyle.YYYY_MM_DD.getValue()), new Date()) >= 0)
                .map(info -> "ACTIVE")
                .orElse("INACTIVE");
    }

    /**
     * 设置授信信息缓存，如果授信成功会调用外部资方接口，获取授信信息
     * @param creditInfo   授信信息
     * @param setCacheTime 设置缓存时间
     * @return 授信缓存信息
     */
    public CreditCacheBo setCreditCacheBo(CreditInfoWithBLOBs creditInfo, Date setCacheTime) {
        CreditCacheBo creditCacheBo;
        if (CreditStatusEnum.SUCCESS.toString().equals(creditInfo.getCreditStatus())) {
            AccountInfoResp accountInfo = getAccountInfo(creditInfo);
            creditCacheBo = buildCreditCacheBo(creditInfo.getUid(), accountInfo.getApproveAmount(), accountInfo.getAvailAmount(),
                    accountInfo.getCreditStartDate(), accountInfo.getCreditEndDate(), creditInfo.getCreditStatus(), accountInfo.getAccountStatus(), creditInfo);
        } else {
            creditCacheBo = buildCreditCacheBo(creditInfo.getUid(), 0, 0, null, null, creditInfo.getCreditStatus(), "", creditInfo);
        }

        // 如果授信状态是成功或者是拒绝，则会保存在缓存中
        if (CreditStatusEnum.SUCCESS.toString().equals(creditInfo.getCreditStatus()) ||
                CreditStatusEnum.DENIED.toString().equals(creditInfo.getCreditStatus())) {
            // 构建redis key
            String redisKey = String.format(CREDIT_INFO_REDIS_KEY_PREFIX, creditInfo.getUid(), DbKeyThreadlocalStore.getBankThreadLocal());
            // 再次判断缓存中是否已存中，并判断上一次缓存设置时间，如果缓存中的设置时间 晚于 本次设置时间，则不设置缓存， 避免缓存覆盖
            String creditCacheResult = redisSerivce.cacheContain(redisKey) ? redisSerivce.get(redisKey) : null;
            if (StringUtils.isEmpty(creditCacheResult)
                    || JSONObject.parseObject(creditCacheResult, CreditCacheBo.class).getSetCacheTime() == null
                    || setCacheTime.after(JSONObject.parseObject(creditCacheResult, CreditCacheBo.class).getSetCacheTime())) {
                creditCacheBo.setSetCacheTime(setCacheTime);
                // 只有当缓存中没有值 或者 缓存中无设置过期时间 或者 本次设置缓存时间 【晚于】 缓存中设置时间，才设置缓存
                redisSerivce.setCache(redisKey, creditCacheBo);
                // 方便测试，日志打印
                log.info("授信信息查询设置缓存成功,key:{},result:{}", redisKey, creditCacheBo);
            } else {
                // 方便测试，日志打印
                log.info("授信信息查询未设置缓存成功,key:{},result:{}", redisKey, creditCacheBo);
            }
        }
        return creditCacheBo;
    }

    // 调用网关查询授信数据
    protected AccountInfoResp getAccountInfo(CreditInfo creditInfo) {
        try {
            return accountLimitQueryService.getAccountInfo(creditInfo);
        } catch (Exception e) {
            // 如果是轻资产，都降级取本地
            FundsPartner fundsPartner = fundConfigService.getFundsPartner(creditInfo.getChannel());
            if (fundsPartner != null && "lightAsset".equals(fundsPartner.getAssetsAttribute())) {
                // 如果调用网关异常，查询本地授信数据
                return AccountInfoResp.builder()
                        .approveAmount(creditInfo.getCreditLimit())
                        .availAmount(creditInfo.getCreditAvailableLimit())
                        .creditStartDate(DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYY_MM_DD))
                        .creditEndDate(creditInfo.getRsv2())
                        .accountStatus(null)
                        .build();
            }
            throw e;
        }
    }

    public CreditCacheBo buildCreditCacheBo(String uid, Integer creditLimitAmt, Integer creditAvailableAmt,
                                            String creditStartDate, String creditEndDate, String creditStatus, String accountStatus, CreditInfoWithBLOBs creditInfo) {
        return CreditCacheBo.builder()
                .uid(uid)
                .creditLimitAmt(creditLimitAmt)
                .creditAvailableAmt(creditAvailableAmt)
                .creditStartDate(Optional.ofNullable(creditStartDate).orElse(""))
                .creditEndDate(Optional.ofNullable(creditEndDate).orElse(""))
                .creditStatus(creditStatus)
                .accountStatus(accountStatus)
                .creditAt(creditInfo.getCreditAt())
                .creditEndAt(creditEndDate)
                .fundInterestRate(creditInfo.getFundInterestRate())
                .userType(creditInfo.getUserType())
                .bankAccountNo(creditInfo.getBankAccountNo())
                .creditFailMsg(CreditStatusEnum.DENIED.toString().equals(creditInfo.getCreditStatus()) && StringUtils.isNotBlank(creditInfo.getResponseInfo()) ? creditInfo.getResponseInfo() : null)
                .build();
    }

    @Override
    public CreditInfoMsg queryCreditInfo(CreditInfoDto creditInfoDto) {
        Integer creditLimit = 0; // 授信额度
        Integer creditAvailableLimit = 0; // 可用额度
        CreditCacheBo creditCacheBo = null;
        CreditInfoMsg creditInfoMsg = null;
        JSONObject extParam = new JSONObject();

        String redisKey = String.format(CREDIT_INFO_REDIS_KEY_PREFIX, creditInfoDto.getUid(), creditInfoDto.getChannel());
        String creditCacheInfo = redisSerivce.get(redisKey);
        if (StringUtils.isNotBlank(creditCacheInfo)) {
            creditCacheBo = JSONObject.parseObject(creditCacheInfo, CreditCacheBo.class);
            if (CreditStatusEnum.CREATED.toString().equals(creditCacheBo.getCreditStatus())) {
                creditInfoMsg = buildCreditInfoMsg(creditLimit, creditAvailableLimit, PROCESSING,
                        creditInfoDto.getUid(),creditInfoDto.getChannel(), null, null, null, null, null, null);
            } else {
                creditInfoMsg =
                        buildCreditInfoMsg(creditCacheBo.getCreditLimitAmt(), creditCacheBo.getCreditAvailableAmt(),
                                CreditStatusEnum.valueOf(creditCacheBo.getCreditStatus()), creditInfoDto.getUid(),creditInfoDto.getChannel(),
                                creditCacheBo.getBankAccountNo(), creditCacheBo.getAccountStatus(), creditCacheBo.getCreditAt(), creditCacheBo.getCreditEndAt(), creditCacheBo.getFundInterestRate(), creditCacheBo.getUserType());
            }
        } else {
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(creditInfoDto.getUid()).bank(creditInfoDto.getChannel())
                    .assetId(creditInfoDto.getAssetId()).build());
            if (creditInfo != null) {
                creditCacheBo = setCreditCacheBo(creditInfo, new Date());
                if (CreditStatusEnum.CREATED.toString().equals(creditInfo.getCreditStatus())) {
                    creditInfoMsg = buildCreditInfoMsg(creditLimit, creditAvailableLimit, PROCESSING,
                            creditInfoDto.getUid(),creditInfoDto.getChannel(), null, null, null, null, null, null);
                } else {
                    creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                            .uid(creditInfoDto.getUid()).bank(creditInfoDto.getChannel())
                            .assetId(creditInfoDto.getAssetId()).build());
                    creditInfoMsg = buildCreditInfoMsg(creditCacheBo.getCreditLimitAmt(), creditCacheBo.getCreditAvailableAmt(),
                            CreditStatusEnum.valueOf(creditInfo.getCreditStatus()), creditInfo.getUid(),creditInfo.getChannel(),
                            creditInfo.getBankAccountNo(), creditInfo.getAccountStatus(),
                            creditInfo.getCreditAt(), creditInfo.getRsv2(), creditInfo.getFundInterestRate(), creditInfo.getUserType());
                }
            }
        }

        if (creditInfoMsg == null) {
            creditInfoMsg = buildCreditInfoMsg(creditLimit, creditAvailableLimit, UNCREATED, creditInfoDto.getUid(),creditInfoDto.getChannel(),
                    null, null, null, null, null, null);
        }

        extParam.put("failMsg", creditCacheBo != null && StringUtils.isNotBlank(creditCacheBo.getCreditFailMsg()) ? creditCacheBo.getCreditFailMsg() : null);

        creditInfoMsg.setExtParam(extParam);

        return creditInfoMsg;
    }

    public CreditInfoMsg buildCreditInfoMsg(Integer creditLimit, Integer availLimit, CreditStatusEnum creditStatusEnum, String uid,String channel,
                                            String bankAccountNo, String accountStatus, Date creditAt, String creditEndAt, BigDecimal fundInterestRate, String userType) {
//        CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, channel, null, null);
        return CreditInfoMsg.builder()
                .creditAvailableLimit(availLimit)
                .creditLimit(creditLimit)
                .creditStatus(creditStatusEnum.toString())
                .uncleared(getUncleared(uid, creditStatusEnum))
                .bankAccountNo(bankAccountNo)
                .accountStatus(accountStatus)
                .creditAt(creditAt)
                .creditEndAt(DateUtils.stringToDate(creditEndAt))
                .uid(uid)
                .channel(channel)
                .fundInterestRate(fundInterestRate)
                .userType(userType)
                // 临时总额度
//                .temporaryTotalLimit(Optional.ofNullable(creditInfo)
//                        .map(CreditInfo::getTemporaryTotalLimit)
//                        .orElse(0))
//                // 临时可用额度
//                .temporaryAvailableLimit(Optional.ofNullable(creditInfo)
//                        .map(CreditInfo::getTemporaryAvailableLimit)
//                        .orElse(0))
//                // 临时额度到期日
//                .temporaryDueDate(Optional.ofNullable(creditInfo)
//                        .map(CreditInfo::getTemporaryDueDate)
//                        .orElse(null))

                .build();
    }

    public CreditInfoMsg buildCreditInfoMsg(Integer creditLimit, Integer availLimit, CreditStatusEnum creditStatusEnum, String uid,String channel,
                                            String bankAccountNo, String accountStatus, Date creditAt, String creditEndAt, BigDecimal fundInterestRate, String userType, JSONObject extraData) {
        return CreditInfoMsg.builder()
                .creditAvailableLimit(availLimit)
                .creditLimit(creditLimit)
                .creditStatus(creditStatusEnum.toString())
                .uncleared(getUncleared(uid, creditStatusEnum))
                .bankAccountNo(bankAccountNo)
                .accountStatus(accountStatus)
                .creditAt(creditAt)
                .creditEndAt(DateUtils.stringToDate(creditEndAt))
                .uid(uid)
                .channel(channel)
                .fundInterestRate(fundInterestRate)
                .userType(userType)
                .extParam(extraData)
                .build();
    }

    public Boolean getUncleared(String uid, CreditStatusEnum creditStatusEnum) {
        if (creditStatusEnum.toString().equals(CreditStatusEnum.SUCCESS.toString())) {
            return stageOrderService.existNotFailOrderByUid(uid);
        }
        return false;
    }
}
