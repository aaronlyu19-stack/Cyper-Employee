package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.credit.LightAssetLimitVo;
import cn.caijiajia.fundcore.bo.credit.LightAssetRateVo;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * @author MJC
 * @create 2021/8/12
 * @desc 轻资产授信信息
 **/
@Slf4j
@Component
public class LightAssetCreditService {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private RiskAccountEngineService riskAccountEngineService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    @Lazy
    private CreditInfoService creditInfoService;

    private static final String LIGHT_ASSET_CREDIT_SYNC_PREFIX = "fundcore:lightasset:credit:sync:%s";

    /**
     * 记录授信信息变更日志，并通知riskAccountEngine
     *
     * @param dto 授信信息变更对象
     */
    public void saveLogAndNotify(NotifyCreditChangeDto dto) {
        String lockKey = String.format(LIGHT_ASSET_CREDIT_SYNC_PREFIX, dto.getUid());

        try {
            distributedLock.lock(lockKey);

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            if (!ifSave(bank)) {
                return;
            }
            log.info("轻资产记录授信信息变更日志：{}", JSON.toJSONString(dto));
            dto.setBank(bank);
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(dto.getUid()).bank(dto.getBank())
                    .assetId(dto.getAssetId()).build());

            String bizSerial = UUID.randomUUID().toString();
            dto.setBizSerial(bizSerial);
            dto.setCreditStatus(creditInfo.getCreditStatus());

            // 通知授信变更
            NotifyCreditChangeDto notifyCreditChangeDto = NotifyCreditChangeDto.builder()
                    .bizSerial(bizSerial)
                    .bank(dto.getBank())
                    .uid(dto.getUid())
                    .limit(creditInfo.getCreditLimit())
                    .availableLimit(creditInfo.getCreditAvailableLimit())
                    .expireDate(dto.getExpireDate())
                    .creditEffectiveDate(Optional.ofNullable(dto.getCreditEffectiveDate()).orElse(creditInfo.getRsv2()))
                    // 如果当前无授信状态变更或者无账户状态变更，则设置creditInfo中的值，便于之后的判断
                    .creditStatus(Optional.ofNullable(dto.getCreditStatus()).orElse(creditInfo.getCreditStatus()))
                    .accountStatus(Optional.ofNullable(dto.getAccountStatus()).orElse(AccountStatusEnum.accountStatus2Enum(creditInfo.getAccountStatus())))
                    .fundInterestRate(dto.getFundInterestRate())
                    .temporaryTotalLimit(dto.getTemporaryTotalLimit())
                    .temporaryAvailableLimit(dto.getTemporaryAvailableLimit())
                    .temporaryDueDate(dto.getTemporaryDueDate())
                    .build();

            // 校验数据是否有变更
            if (!ifChange(dto)) {
                return;
            }

            // 记录授信额度日志信息
            int limitRow = saveLimitLog(dto);

            // 记录账户状态日志信息
            int accountStatusRow = saveAccountStatusLog(notifyCreditChangeDto);

            // 记录对客户利率
            int rateStatusRow = saveRateLog(notifyCreditChangeDto);

            // 记录授信有效期
            int effectiveDateRow = saveEffectiveDateLog(notifyCreditChangeDto);

            // 可用额度记录变更
            int availableLimitRow = saveAvailableLimitLog(dto);

            // 保存临时额度信息
//            int temporaryLimitRow = saveTemporaryLimitLog(notifyCreditChangeDto);

            riskAccountEngineService.notifyCreditChange(notifyCreditChangeDto);
        } catch (Exception e) {
            log.warn("记录授信日志信息异常,{}", JSON.toJSONString(dto), e);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 判断当前授信信息是否发生变更
     *
     * @param dto
     * @return 返回true 就继续后面流程，记录变更日志，发消息同步额度
     */
    private boolean ifChange(NotifyCreditChangeDto dto) {

        OperationLogDto limitOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.CREDIT_LIMIT.name());
        OperationLogDto accountStatusOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.ACCOUNT_STATUS.name());
        OperationLogDto rateOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.INTEREST_RATE.name());
        OperationLogDto creditEffectiveDateOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.CREDIT_VALID_DATE.name());
        OperationLogDto availableLimitOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.AVAILABLE_LIMIT.name());

//        OperationLogDto tempLimitOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.TEMP_LIMIT.name());
//        OperationLogDto tempTotalLimitOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.TEMP_TOTAL_LIMIT.name());
//        OperationLogDto tempDueDateOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.TEMP_LIMIT_DUE_DATE.name());

        if (limitOperationLog == null && accountStatusOperationLog == null && rateOperationLog == null && creditEffectiveDateOperationLog == null && availableLimitOperationLog == null) {
            return true;
        }

        boolean ifLimitChange = false;
        if (limitOperationLog != null) {
            ifLimitChange = dto.getLimit() == null || Integer.parseInt(limitOperationLog.getValue()) == dto.getLimit().intValue();
        }

        boolean rateChange = false;
        if (rateOperationLog != null) {
            rateChange = dto.getFundInterestRate() == null || dto.getFundInterestRate().compareTo(new BigDecimal(rateOperationLog.getValue())) == 0;
        }

        boolean ifAccountStatusChange = accountStatusOperationLog != null && riskAccountEngineService.convertAccountStatus(dto).name().equals(accountStatusOperationLog.getValue());

        // 授信有效期是否发生变更
        boolean ifCreditEffectiveDateChange = false;
        if (creditEffectiveDateOperationLog != null) {
            ifCreditEffectiveDateChange = StringUtils.equals(dto.getCreditEffectiveDate(), creditEffectiveDateOperationLog.getValue());
        }

        boolean ifAvailableLimitChange = availableLimitOperationLog != null && Integer.parseInt(availableLimitOperationLog.getValue()) == Optional.ofNullable(dto.getAvailableLimit()).orElse(0);

//        boolean ifTempLimitChange = tempLimitOperationLog != null && Integer.parseInt(tempLimitOperationLog.getValue()) == Optional.ofNullable(dto.getTemporaryAvailableLimit()).orElse(0);
//        boolean ifTempTotalLimitChange = tempTotalLimitOperationLog != null && Integer.parseInt(tempTotalLimitOperationLog.getValue()) == Optional.ofNullable(dto.getTemporaryTotalLimit()).orElse(0);
//        boolean ifTempDueDateChange = tempDueDateOperationLog != null && tempDueDateOperationLog.getValue()
//                .equals(Optional.ofNullable(dto.getTemporaryDueDate()).map(date -> DateUtils.dateToString(date, DateStyle.YYYY_MM_DD)).orElse(null));

        // 判断当前授信信息是否发生变更，如果都没有变更，则不发消息
        if (ifLimitChange && ifAccountStatusChange && rateChange && ifCreditEffectiveDateChange && ifAvailableLimitChange) {
            return false;
        }

        return true;
    }

    /**
     * 根据业务类型记录日志
     *
     * @param dto 授信信息变更对象
     */
    public void saveChangeRateLog(CreditChangeDto dto) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        dto.setBank(bank);
        if (!ifSave(bank)) {
            return;
        }
        log.info("轻资产 记录授信信息变更日志：{}", JSON.toJSONString(dto));

        if (dto.getValue() == null || StringUtils.isEmpty(dto.getUid())) {
            return;
        }

        String bizSerial = UUID.randomUUID().toString();
        // 记录日志信息
        NotifyCreditChangeDto creditChangeDto = NotifyCreditChangeDto.builder().uid(dto.getUid()).bank(dto.getBank()).fundInterestRate(new BigDecimal(dto.getValue().toString())).bizSerial(bizSerial).build();
        saveRateLog(creditChangeDto);
        // 利率变更消息通知
        riskAccountEngineService.notifyCreditChange(creditChangeDto);

    }

    /**
     * 记录授信日志信息
     *
     * @param dto
     */
    private int saveAvailableLimitLog(NotifyCreditChangeDto dto) {

        if (dto.getAvailableLimit() == null) {
            return 0;
        }
        OperationLogDto availableLimitOperationLog = operationLogService.getOperationLog(dto.getUid(), OperationLogBizTypeEnum.AVAILABLE_LIMIT.name());
        if (availableLimitOperationLog != null
                && Integer.parseInt(availableLimitOperationLog.getValue()) == dto.getAvailableLimit().intValue()) {
            return 0;
        }
        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.AVAILABLE_LIMIT)
                .uid(dto.getUid())
                .bizSerial(dto.getBizSerial())
                .value(dto.getAvailableLimit().toString())
                .fund(dto.getBank())
                .build();

        return saveLog(unifyOperationLogDto);

    }

    /**
     * 记录授信日志信息
     *
     * @param dto
     */
    private int saveLimitLog(NotifyCreditChangeDto dto) {

        if (dto.getLimit() == null) {
            return 0;
        }
        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.CREDIT_LIMIT)
                .uid(dto.getUid())
                .bizSerial(dto.getBizSerial())
                .value(dto.getLimit().toString())
                .fund(dto.getBank())
                .build();

        return saveLog(unifyOperationLogDto);

    }

    /**
     * 记录账户状态信息
     *
     * @param dto
     */
    private int saveAccountStatusLog(NotifyCreditChangeDto dto) {
        if (dto.getAccountStatus() == null) {
            return 0;
        }
        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.ACCOUNT_STATUS)
                .uid(dto.getUid())
                .bizSerial(dto.getBizSerial())
                .value(riskAccountEngineService.convertAccountStatus(dto).name())
                .fund(dto.getBank())
                .build();

        return saveLog(unifyOperationLogDto);
    }

    /**
     * 记录利率日志日志信息
     *
     * @param dto
     */
    private int saveRateLog(NotifyCreditChangeDto dto) {
        if (dto.getFundInterestRate() == null) {
            return 0;
        }
        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.INTEREST_RATE)
                .uid(dto.getUid())
                .bizSerial(dto.getBizSerial())
                .fund(dto.getBank())
                .value(dto.getFundInterestRate().toString())
                .build();

        return saveLog(unifyOperationLogDto);
    }

    /**
     * 记录有效期日志信息
     *
     * @param dto
     */
    private int saveEffectiveDateLog(NotifyCreditChangeDto dto) {
        if (dto.getCreditEffectiveDate() == null) {
            return 0;
        }
        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(OperationLogBizTypeEnum.CREDIT_VALID_DATE)
                .uid(dto.getUid())
                .bizSerial(dto.getBizSerial())
                .fund(dto.getBank())
                .value(dto.getCreditEffectiveDate())
                .build();

        return saveLog(unifyOperationLogDto);
    }

    /**
     * 保存日志
     *
     * @param dto
     */
    private int saveLog(OperationLogDto dto) {
        if (StringUtils.isEmpty(dto.getValue())) {
            return 0;
        }

        OperationLogDto precedentLog = operationLogService.getOperationLog(dto.getUid(), dto.getBizType().name());
        if (precedentLog != null && precedentLog.getValue().equals(dto.getValue())) {
            return 0;
        }

        OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                .bizType(dto.getBizType())
                .uid(dto.getUid())
                .bizSerial(dto.getBizSerial())
                .beforeValue(precedentLog == null ? null : precedentLog.getValue())
                .value(dto.getValue())
                .fund(dto.getFund())
                .build();

        return operationLogService.saveLog(unifyOperationLogDto);
    }

    /**
     * 记录临时额度变更
     *
     * @param dto
     */
    private int saveTemporaryLimitLog(NotifyCreditChangeDto dto) {
        if (dto.getTemporaryTotalLimit() == null && dto.getTemporaryAvailableLimit() == null && dto.getCreditEffectiveDate() == null) {
            return 0;
        }

        int effectiveRows = 0;
        if (dto.getTemporaryTotalLimit() != null && dto.getTemporaryTotalLimit() > 0) {
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.TEMP_TOTAL_LIMIT)
                    .uid(dto.getUid())
                    .bizSerial(dto.getBizSerial())
                    .fund(dto.getBank())
                    .value(dto.getTemporaryTotalLimit().toString())
                    .build();

            effectiveRows += saveLog(unifyOperationLogDto);
        }

        if (dto.getTemporaryAvailableLimit() != null && dto.getTemporaryAvailableLimit() > 0) {
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.TEMP_LIMIT)
                    .uid(dto.getUid())
                    .bizSerial(dto.getBizSerial())
                    .fund(dto.getBank())
                    .value(dto.getTemporaryAvailableLimit().toString())
                    .build();

            effectiveRows += saveLog(unifyOperationLogDto);
        }

        if (dto.getTemporaryDueDate() != null) {
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.TEMP_LIMIT_DUE_DATE)
                    .uid(dto.getUid())
                    .bizSerial(dto.getBizSerial())
                    .fund(dto.getBank())
                    .value(DateUtils.dateToString(dto.getTemporaryDueDate(), DateStyle.YYYY_MM_DD))
                    .build();

            effectiveRows += saveLog(unifyOperationLogDto);
        }

        return effectiveRows;
    }

    /**
     * 获取用户id 利率信息
     *
     * @param uid
     * @param bank
     * @return
     */
    public LightAssetRateVo getLightAssetRate(String uid, String bank) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            LightAssetRateVo result = new LightAssetRateVo();
            OperationLogDto currentRateDto = operationLogService.getOperationLog(uid, OperationLogBizTypeEnum.INTEREST_RATE.name());
            if (currentRateDto == null) {
                currentRateDto = initAndGetAssetRate(uid, bank);
            }
            OperationLogDto previousRateDto = operationLogService.getOperationLog(uid, OperationLogBizTypeEnum.INTEREST_RATE.name(),
                    LocalDateUtils.localDate2Date(LocalDate.now().minusDays(commonConfigs.getLightAssetRateIntervalDay())));

            result.setCurrentRate(currentRateDto == null ? commonConfigs.getLightAssetLastRate() : currentRateDto.getValue());
            result.setPreviousRate(previousRateDto == null ? commonConfigs.getLightAssetLastRate() : previousRateDto.getValue());
            return result;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 根据UID获取用户当前额度和上一个时间段的额度
     *
     * @param uid
     * @param bank
     * @return
     */
    public LightAssetLimitVo getLightAssetLimit(String uid, String bank) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            LightAssetLimitVo result = new LightAssetLimitVo();
            OperationLogDto currDto = operationLogService.getOperationLog(uid, OperationLogBizTypeEnum.CREDIT_LIMIT.name());
            if (currDto == null) {
                currDto = initAndGetAssetLimit(uid, bank);
            }
            OperationLogDto previousDto = operationLogService.getOperationLog(uid, OperationLogBizTypeEnum.CREDIT_LIMIT.name(),
                    LocalDateUtils.localDate2Date(LocalDate.now().minusDays(commonConfigs.getLightAssetLimitIntervalDay())));

            Optional.ofNullable(currDto).ifPresent(dto -> result.setCurrentLimit(dto.getValue()));
            Optional.ofNullable(previousDto).ifPresent(dto -> result.setPreviousLimit(dto.getValue()));
            return result;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 初始化轻资产利率流水
     *
     * @param uid
     * @param bank
     * @return
     */
    private OperationLogDto initAndGetAssetRate(String uid, String bank) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(bank).build());
        if (creditInfo == null || creditInfo.getFundInterestRate() == null) {
            return null;
        }
        int count = saveRateLog(NotifyCreditChangeDto.builder().uid(uid).bank(bank).fundInterestRate(creditInfo.getFundInterestRate()).bizSerial(UUID.randomUUID().toString()).build());
        if (count == 0) {
            return null;
        }
        return operationLogService.getOperationLog(uid, OperationLogBizTypeEnum.INTEREST_RATE.name());
    }

    /**
     * 初始化轻资产额度流水
     *
     * @param uid
     * @return
     */
    private OperationLogDto initAndGetAssetLimit(String uid, String bank) {

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(bank).build());
        if (creditInfo == null) {
            return null;
        }
        NotifyCreditChangeDto dto = NotifyCreditChangeDto.builder()
                .uid(uid)
                .bank(bank)
                .limit(creditInfo.getCreditLimit())
                .assetId(bank)
                .build();
        int count = saveLimitLog(dto);
        if (count == 0) {
            return null;
        }
        return operationLogService.getOperationLog(uid, OperationLogBizTypeEnum.CREDIT_LIMIT.name());
    }

    private boolean ifSave(String bank) {
        return fundConfigService.ifLightAsset(bank);
    }
}
