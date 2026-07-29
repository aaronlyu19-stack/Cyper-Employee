package cn.caijiajia.lendengine.lendcommonservice.service.configcommon;

import cn.caijiajia.lendengine.common.bo.LendFuseConfigBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.common.constant.LendHoldTypeEnum;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;
import cn.caijiajia.lendengine.lendcommonservice.domain.TLendReserveConfig;
import cn.caijiajia.lendengine.lendcommonservice.domain.TLendReserveConfigExample;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendReserveConfigMapper;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.constants.HoldActionTypeEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.LendFuseConfigImplService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.TLendHoldConfigService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.tradecommon.tradeutil.Args;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Name: cn.caijiajia.lendengine.lendcommonservice.service.configcommon<br>
 * Date: 2020-07-24<br>
 * Time: 13:51<br>
 *
 * @author zhangzhiwei
 */
@Service
@Slf4j
public class LendConfigCommonImplService implements ILendConfigCommonService {

    @Autowired
    private TLendHoldConfigService tLendHoldConfigService;

    @Autowired
    private LendFuseConfigImplService lendFuseConfigImplService;

    @Autowired
    private TLendReserveConfigMapper tLendReserveConfigMapper;

    @Autowired
    private FundConfigUtilService fundConfigUtilService;

    private static final String SYSTEM = "系统自动";


    @Override
    public Boolean isInHoldReservePeriod(String assetId) {
        LendHoldConfigBo lendHoldConfigBo = tLendHoldConfigService.queryHoldConfigByAssetId(assetId, LendHoldTypeEnum.PUSH_ORDER.name());
        if (lendHoldConfigBo != null && lendHoldConfigBo.getHoldStatus().equals(LEConstants.LEND_HOLD_STATUS)) {
            return true;
        }
        if (lendHoldConfigBo == null) {
            return false;
        }

        return inReservePeriod(assetId, "HOLD");
    }

    @Override
    public Boolean isInFuseReservePeriod(String assetId) {
        LendFuseConfigBo lendFuseConfigBo = lendFuseConfigImplService.queryFuseConfigByAssetId(assetId);
        if (lendFuseConfigBo != null && lendFuseConfigBo.getFuseStatus().equals(LEConstants.LEND_HOLD_STATUS)) {
            return true;
        }
        if (lendFuseConfigBo == null) {
            return false;
        }
        return inReservePeriod(assetId, "FUSE");
    }

    private Boolean inReservePeriod(String assetId, String type) {
        DateTime now = new DateTime(new Date());
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        example.createCriteria().andAssetProductIdEqualTo(assetId)
                .andTypeEqualTo(type)
                .andStatusEqualTo(LEConstants.CONFIG_DATE_PERIOD_STATUS);
        List<TLendReserveConfig> tLendReserveConfigs = tLendReserveConfigMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(tLendReserveConfigs)) {
            for (TLendReserveConfig tLendReserveConfig : tLendReserveConfigs) {
                if (tLendReserveConfig.getBeginDate() == null || tLendReserveConfig.getEndDate() == null) {
                    continue;
                }
                if (now.isAfter(DateTime.parse(tLendReserveConfig.getBeginDate(), DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")))
                        && now.isBefore(DateTime.parse(tLendReserveConfig.getEndDate(), DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void handleAction(StrategyBankInfoBo bo) {
        Args.notNull(bo.getAssetid(), "assetId");
        Args.notNull(bo.getHoldAction(), "holdAction");
        String holdAction = bo.getHoldAction().intern();
        if (HoldActionTypeEnum.HOLD.name().equals(holdAction) || HoldActionTypeEnum.POLLING.name().equals(holdAction)) {
            LendHoldConfigReq req = new LendHoldConfigReq();
            req.setAssetProductId(bo.getAssetid());
            req.setUpdatedBy(SYSTEM);
            req.setHoldStatus(LEConstants.LEND_HOLD_STATUS);
            if (HoldActionTypeEnum.POLLING.name().equals(holdAction)) {
                req.setHoldType(LendHoldTypeEnum.POLLING.name());
            } else {
                req.setHoldType(LendHoldTypeEnum.PUSH_ORDER.name());
            }
            LendHoldConfigBo lendHoldConfigBo = tLendHoldConfigService.queryHoldConfigByAssetId(req.getAssetProductId(), req.getHoldType());
            if (Objects.isNull(lendHoldConfigBo)) {
                req.setCreatedBy(SYSTEM);
                tLendHoldConfigService.createHoldConfig(req);
            } else {
                if (!isBetween(lendHoldConfigBo.getObserveStartTime(), lendHoldConfigBo.getObserveEndTime())) {
                    tLendHoldConfigService.updateHoldConfig(req);
                } else {
                    LELog.info(log, () -> "处于观察期内，忽略处理" + holdAction + ":" + bo.getAssetid());
                }
            }
        } else if (HoldActionTypeEnum.FUSE.name().equals(holdAction)) {
            LendFuseConfigReq req = new LendFuseConfigReq();
            req.setAssetProductId(bo.getAssetid());
            req.setUpdatedBy(SYSTEM);
            req.setFuseStatus(LEConstants.LEND_HOLD_STATUS);
            req.setFuseType("reserve");
            LendFuseConfigBo lendFuseConfigBo = lendFuseConfigImplService.queryFuseConfigByAssetId(req.getAssetProductId());
            if (Objects.isNull(lendFuseConfigBo)) {
                req.setCreatedBy(SYSTEM);
                lendFuseConfigImplService.createFuseConfig(req);
            } else {
                if (!isBetween(lendFuseConfigBo.getObserveStartTime(), lendFuseConfigBo.getObserveEndTime())) {
                    lendFuseConfigImplService.updateFuseConfig(req);
                } else {
                    LELog.info(log, () -> "处于观察期内，忽略处理" + holdAction + ":" + bo.getAssetid());
                }
            }
        }
    }

    private boolean isBetween(Date startDate, Date endEndDate) {
        if (Objects.isNull(startDate)) {
            return Boolean.FALSE;
        }
        if (Objects.isNull(endEndDate)) {
            return Boolean.FALSE;
        }
        Date now = new Date();
        return now.after(startDate) && now.before(endEndDate);
    }

    /**
     * 获取处于预留期的银行列表
     * <p>
     * 本方法通过查询预留配置信息，筛选出当前日期时间处于预留期的银行
     * 主要步骤包括：
     * 1. 获取当前的日期时间
     * 2. 根据类型和状态筛选预留配置
     * 3. 遍历配置列表，检查当前时间是否在预留期内
     *
     * @return 处于预留期的银行资产ID列表
     */
    @Override
    public List<String> inReservePeriodBanks() {
        // 获取当前的日期时间
        DateTime now = new DateTime(new Date());

        // 创建预留配置信息查询示例，用于查询条件的设定
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        // 设定查询条件：类型为"HOLD"且状态为特定预留状态
        example.createCriteria()
                .andTypeEqualTo("HOLD")
                .andStatusEqualTo(LEConstants.CONFIG_DATE_PERIOD_STATUS);

        // 根据示例查询符合条件的预留配置列表
        List<TLendReserveConfig> tLendReserveConfigs = tLendReserveConfigMapper.selectByExample(example);

        // 初始化资产ID列表，用于存放处于预留期的资产ID
        List<String> assetIdList = Lists.newArrayList();

        // 如果查询到的预留配置列表非空，则遍历检查每个配置是否处于预留期
        if (CollectionUtils.isNotEmpty(tLendReserveConfigs)) {
            for (TLendReserveConfig tLendReserveConfig : tLendReserveConfigs) {
                // 检查当前时间是否在预留期开始和结束时间内，如果是则添加到资产ID列表
                if (now.isAfter(DateTime.parse(tLendReserveConfig.getBeginDate(), DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")))
                        && now.isBefore(DateTime.parse(tLendReserveConfig.getEndDate(), DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")))) {
                    assetIdList.add(tLendReserveConfig.getAssetProductId());
                }
            }
        }

        // 返回处于预留期的资产ID列表
        return assetIdList;
    }

}
