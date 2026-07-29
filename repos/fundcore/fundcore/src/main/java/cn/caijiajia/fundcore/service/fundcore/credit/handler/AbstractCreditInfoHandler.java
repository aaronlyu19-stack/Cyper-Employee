package cn.caijiajia.fundcore.service.fundcore.credit.handler;

import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshotWithBLOBs;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by huangshimin on 2024/1/31.
 */
@Component
public abstract class AbstractCreditInfoHandler implements ICreditHandlerType {

    @Autowired
    protected StandardGrayChecker standardGrayChecker;
    @Autowired
    protected CreditInfoSnapshotService creditInfoSnapshotService;
    @Autowired
    protected CreditInfoService creditInfoService;
    @Autowired
    protected CommonService commonService;
    @Autowired
    protected OperationLogService operationLogService;
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    protected LightAssetCreditService lightAssetCreditService;
    @Autowired
    protected Configs configs;
    @Autowired
    protected CommonConfigs commonConfigs;
    @Autowired
    protected CreditLimitService creditLimitService;

    public static final String CREDIT_INFO_HANDLER_LOCK_PREFIX = "creditInfoHandler:%s:%s";


    /**
     * 判断当前场景是否在支持
     *
     * @param bizType
     * @param bank
     * @param uid
     * @return
     */
    protected boolean support(String bizType, String bank, String uid, String assetId) {
        return standardGrayChecker.support(bizType, bank, uid, assetId);
    }

    /**
     * 处理类
     *
     * @param context
     */
    public abstract void handler(CreditContext context);

    /**
     * 分布式锁
     *
     * @param bank
     * @param bizSerial
     * @return
     */
    public String lockKey(String bank, String bizSerial) {
        return String.format(CREDIT_INFO_HANDLER_LOCK_PREFIX, bank, bizSerial);
    }

    /**
     * 插入授信快照
     *
     * @param creditInfo
     * @param assetId
     */
    public void insertCreditInfoSnapshot(CreditInfo creditInfo, String assetId) {
        CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByBizSerialAndGroup(creditInfo.getRsv3(), creditInfo.getShareGroup());
        if (creditInfoSnapshot == null) {
            // 重新获取最新的授信信息
            CreditInfoWithBLOBs creditInfoWithBLOBs = creditInfoService.queryCreditInfoByIdWithBLOBs(creditInfo.getId());
            creditInfoSnapshotService.insertCreditInfoSnapshot(buildCreditInfoItem(creditInfoWithBLOBs));
        }

    }

    /**
     * 授信快照数据构造
     *
     * @param creditInfo
     * @return
     */
    public CreditInfoSnapshotWithBLOBs buildCreditInfoItem(CreditInfoWithBLOBs creditInfo) {
        CreditInfoSnapshotWithBLOBs creditInfoSnapshot = new CreditInfoSnapshotWithBLOBs();
        BeanUtils.copyProperties(creditInfo, creditInfoSnapshot);
        creditInfoSnapshot.setCreditApplyNo(creditInfo.getRsv1());
        creditInfoSnapshot.setCreditEndDate(DateUtils.stringToDate(creditInfo.getRsv2()));
        creditInfoSnapshot.setBizSerial(creditInfo.getRsv3());
        creditInfoSnapshot.setCreditBeginDate(creditInfo.getCreditAt());
        creditInfoSnapshot.setCreatedAt(new Date());
        creditInfoSnapshot.setUpdatedAt(new Date());

        return creditInfoSnapshot;
    }

    /**
     * 保存授信记录变更operationLog
     *
     * @param dto
     */
    public void saveCreditChangeLog(NotifyCreditChangeDto dto) {
        if (OperationLogBizTypeEnum.CREDIT_APPLY.equals(dto.getOperationLogBizTypeEnum())) {
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                    .uid(dto.getUid())
                    .bizSerial(dto.getBizSerial())
                    .beforeValue(dto.getOldCreditInfo().getCreditStatus())
                    .value(dto.getCreditStatus())
                    .fund(dto.getBank())
                    .requestInfo(JSONObject.toJSONString(dto.getOldCreditInfo()))
                    .rsv3(dto.getBizSerial())
                    .build();
            operationLogService.saveLog(unifyOperationLogDto);
        } else {
            lightAssetCreditService.saveLogAndNotify(dto);
        }
    }


}
