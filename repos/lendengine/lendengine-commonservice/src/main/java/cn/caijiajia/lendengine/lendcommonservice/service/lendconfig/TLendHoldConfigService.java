package cn.caijiajia.lendengine.lendcommonservice.service.lendconfig;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.DarkPeriod;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigLogBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingFundScheduleBasicConfigBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingNoticeBaseBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.LendFuseConfigNoticeBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.req.HoldAndFuseBaseReq;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.domain.*;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendCommandcenterLogMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendHoldConfigMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendHoldLogMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendReserveConfigMapper;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.ILendConfigCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.dingnotice.AbstractDingNoticeBaseService;
import cn.caijiajia.lendengine.lendcommonservice.service.dingnotice.DingNoticeHandleFactory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.ISelect;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.joda.time.DateTime;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class TLendHoldConfigService implements ILendHoldConfigService {


    public static final String COMMA = ",";

    @Autowired
    private TLendHoldConfigMapper lendHoldConfigMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TLendHoldLogMapper tLendHoldLogMapper;

    @Autowired
    private LcConfigs LCConfigs;

    @Autowired
    private TLendReserveConfigMapper tLendReserveConfigMapper;

    @Autowired
    private TLendCommandcenterLogMapper tLendCommandcenterLogMapper;

    @Autowired
    private NewCacheService newCacheService;

    @Autowired
    private ILendConfigCommonService iLendConfigCommonService;

    @Autowired
    private DingNoticeHandleFactory dingNoticeHandleFactory;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Autowired
    private LcConfigs configs;


    private static final String ALL_ORDER_HOLD_ASSET_PRODUCT = "ALL_FUND";

    private static final String GET_LEND_HOLD_AMOUNT = "r_lendengine_r_lendHoldAmount";

    private static final String COMMAND_CNETER_HOLD_MSG = "指令中心打开hold账";

    private static final String COMMAND_CNETER_HOLD_COVER_MSG = "指令中心关闭hold账";

    private static final String HOLD_ASSETS_KEY = "LE:holdAssets";

    /**
     * 模糊处理
     *
     * @param origin
     * @return
     */
    private String getLike(String origin) {
        if (StringUtils.isBlank(origin)) {
            return origin;
        }
        return StringUtils.join(origin, "%");
    }

    /**
     * 重资产lendhold：资方为POLLING，
     * 轻资产lendhold资方为： XXXXPOLLING
     * holdType设为POLLING
     *
     * @param lendHoldConfigReq
     * @param tLendHoldConfig
     */
    private void handleHoldType(LendHoldConfigReq lendHoldConfigReq, TLendHoldConfig tLendHoldConfig) {
        if (StringUtils.isNotBlank(lendHoldConfigReq.getAssetProductId()) &&
                lendHoldConfigReq.getAssetProductId().endsWith(LendHoldTypeEnum.POLLING.name())) {
            tLendHoldConfig.setHoldType(LendHoldTypeEnum.POLLING.name());
        }
    }


    @Override
    public PagingResult<LendHoldConfigBo> queryHoldConfigs(LendHoldConfigBaseReq lendHoldConfigBaseReq) {
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        TLendHoldConfigExample.Criteria criteria = tLendHoldConfigExample.createCriteria();
        if (StringUtils.isNotBlank(lendHoldConfigBaseReq.getAssetProductId())) {
            if (lendHoldConfigBaseReq.getAssetProductId().contains(COMMA)) {
                criteria.andAssetProductIdIn(Arrays.asList(lendHoldConfigBaseReq.getAssetProductId().split(COMMA)));
            } else {
                criteria.andAssetProductIdLike(getLike(lendHoldConfigBaseReq.getAssetProductId()));
            }
        }
        if (StringUtils.isNotBlank(lendHoldConfigBaseReq.getHoldStatus())) {
            criteria.andHoldStatusEqualTo(lendHoldConfigBaseReq.getHoldStatus());
        }

        if (LendHoldTypeEnum.ALL_ORDER.name().equals(lendHoldConfigBaseReq.getHoleType())) {
            criteria.andHoldTypeEqualTo(LendHoldTypeEnum.ALL_ORDER.name());
        } else {
            criteria.andHoldTypeNotEqualTo(LendHoldTypeEnum.ALL_ORDER.name());
        }

        PageInfo<TLendHoldConfig> pageInfo = PageHelper.startPage(lendHoldConfigBaseReq.getPage(),
                lendHoldConfigBaseReq.getPageSize(), lendHoldConfigBaseReq.getPageSize() != 0, null, true).doSelectPageInfo(new ISelect() {
            @Override
            public void doSelect() {
                lendHoldConfigMapper.selectByExample(tLendHoldConfigExample);
            }
        });

        PagingResult<LendHoldConfigBo> pagingResult = new PagingResult<>();
        pagingResult.setRecords(covertLendHoldConfigBo(pageInfo.getList()));
        pagingResult.setRecordCount(lendHoldConfigBaseReq.getPageSize() != 0 ? pageInfo.getTotal() : pageInfo.getSize());
        pagingResult.setPageCount(pageInfo.getPages());
        pagingResult.setPage(lendHoldConfigBaseReq.getPage());
        pagingResult.setPageSize(lendHoldConfigBaseReq.getPageSize());
        if (lendHoldConfigBaseReq.getPage() < pageInfo.getPages()) {
            pagingResult.setHasMore(true);
        }
        return pagingResult;
    }

    private void appendLendConfigBo(LendHoldConfigBo lendHoldConfigBo) {
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        example.createCriteria().andAssetProductIdEqualTo(lendHoldConfigBo.getAssetProductId())
                .andTypeEqualTo(LEConstants.LEND_HOLD_CONFIG_NAME)
                .andStatusEqualTo(LEConstants.CONFIG_DATE_PERIOD_STATUS);
        List<TLendReserveConfig> tLendReserveConfigs = tLendReserveConfigMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(tLendReserveConfigs)) {
            List<Map<String, LendFuseConfigReq.DatePeriod>> reserveTimes = Lists.newArrayList();
            for (TLendReserveConfig tLendReserveConfig : tLendReserveConfigs) {
                Map<String, LendFuseConfigReq.DatePeriod> map = Maps.newHashMap();
                LendFuseConfigReq.DatePeriod datePeriod = new LendFuseConfigReq.DatePeriod();
                datePeriod.setId(tLendReserveConfig.getId());
                datePeriod.setBeginDate(tLendReserveConfig.getBeginDate());
                datePeriod.setEndDate(tLendReserveConfig.getEndDate());
                datePeriod.setStatus(tLendReserveConfig.getStatus());
                map.put("预约时间段", datePeriod);
                reserveTimes.add(map);
            }
            lendHoldConfigBo.setReserveTimes(reserveTimes);
        }
    }

    @Override
    public int createHoldConfig(LendHoldConfigReq lendHoldConfigReq) {
        //页面逻辑控制
        TLendHoldConfig tLendHoldConfig = new TLendHoldConfig();
        if (lendHoldConfigReq.getReleaseLimitTotal() != null && lendHoldConfigReq.getReleaseOrderTotal() != null) {
            throw new CjjClientException(ErrorRspCode.PRE_LOAN_AUDIT_EXPIRE_JOB_PARAM_ERROR.getCode(),
                    "releaseLimitTotal、releaseOrderTotal 不能同时赋值");
        }
        modelMapper.map(lendHoldConfigReq, tLendHoldConfig);
        handleHoldType(lendHoldConfigReq, tLendHoldConfig);
        int res;
        try {
            res = lendHoldConfigMapper.insertSelective(tLendHoldConfig);
            if (CollectionUtils.isNotEmpty(lendHoldConfigReq.getReserveTimes())) {
                insertReserveInfo(lendHoldConfigReq);
            }
        } catch (DuplicateKeyException e) {
            throw new CjjClientException(ErrorRspCode.BANK_EXIST.getCode(), ErrorRspCode.BANK_EXIST.getMsg());
        }

        // 发送资金延迟放款管理新增钉钉通知
        sendFundConfigAddDingNotice(lendHoldConfigReq);
        return res;
    }

    /**
     * 发送资金延迟放款管理新增钉钉通知
     *
     * @param lendHoldConfigReq
     */
    private void sendFundConfigAddDingNotice(LendHoldConfigReq lendHoldConfigReq) {

        try {
            AbstractDingNoticeBaseService<DingNoticeBaseBo> processService = dingNoticeHandleFactory.getProcessService(DingNoticeItemEnum.LEND_FUSE_CONFIG.name());
            DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo = new DingFundScheduleBasicConfigBo();
            LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = new LendFuseConfigNoticeBo();
            // 组装变更后的熔断配置
            buildLendHoldOperationAfterChangeInfo(afterLendFuseConfigNoticeBo, lendHoldConfigReq, dingFundScheduleBasicConfigBo, DataOperationType.INSERT);
            processService.markDownDingNotice(dingFundScheduleBasicConfigBo);
        } catch (Exception e) {
            log.info("资金管理平台->放款管理→资金延迟放款管理 新增 发送钉钉通知异常：", e);
        }
    }


    private void sendFundConfigUpdateDingNotice(LendHoldConfigReq lendHoldConfigReq, TLendHoldConfig beforeChangeTLendHold, List<LendFuseConfigReq.DatePeriod> beforeChangeReserveTimes) {
        try {
            if (Objects.isNull(beforeChangeTLendHold)) {
                // 如果id为空，则不为修改，不用通知
                return;
            }
            AbstractDingNoticeBaseService<DingNoticeBaseBo> processService = dingNoticeHandleFactory.getProcessService(DingNoticeItemEnum.LEND_HOLD_CONFIG.name());
            DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo = new DingFundScheduleBasicConfigBo();
            LendFuseConfigNoticeBo beforeLendFuseConfigNoticeBo = new LendFuseConfigNoticeBo();
            LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = new LendFuseConfigNoticeBo();
            beforeLendFuseConfigNoticeBo.setAssetId(beforeChangeTLendHold.getAssetProductId());
            beforeLendFuseConfigNoticeBo.setFreezeTime(beforeChangeTLendHold.getFreezeTime());
            beforeLendFuseConfigNoticeBo.setHoldStatus(beforeChangeTLendHold.getHoldStatus());
            beforeLendFuseConfigNoticeBo.setReleaseLimitTotal(beforeChangeTLendHold.getReleaseLimitTotal());
            beforeLendFuseConfigNoticeBo.setReleaseOrderTotal(beforeChangeTLendHold.getReleaseOrderTotal());
            beforeLendFuseConfigNoticeBo.setReserveTimes(beforeChangeReserveTimes);
            dingFundScheduleBasicConfigBo.setBeforeLendFuseConfigNoticeBo(beforeLendFuseConfigNoticeBo);

            // 组装变更后的熔断配置
            buildLendHoldOperationAfterChangeInfo(afterLendFuseConfigNoticeBo, lendHoldConfigReq, dingFundScheduleBasicConfigBo, DataOperationType.UPDATE);

            processService.markDownDingNotice(dingFundScheduleBasicConfigBo);
        } catch (Exception e) {
            log.info("资金管理平台->放款管理→资金熔断管理 修改 发送钉钉通知异常：", e);
        }
    }

    /**
     * 组建预约时间段信息
     *
     * @param assetId
     * @param type
     * @return
     */
    public List<LendFuseConfigReq.DatePeriod> getDatePeriods(String assetId, String type) {
        List<LendFuseConfigReq.DatePeriod> reserveTimes = Lists.newArrayList();
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        example.createCriteria().andAssetProductIdEqualTo(assetId)
                .andTypeEqualTo(type)
                .andStatusEqualTo(LEConstants.CONFIG_DATE_PERIOD_STATUS);
        List<TLendReserveConfig> tLendReserveConfigs = tLendReserveConfigMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(tLendReserveConfigs)) {
            for (TLendReserveConfig tLendReserveConfig : tLendReserveConfigs) {
                LendFuseConfigReq.DatePeriod datePeriod = new LendFuseConfigReq.DatePeriod();
                datePeriod.setEndDate(tLendReserveConfig.getEndDate());
                datePeriod.setBeginDate(tLendReserveConfig.getBeginDate());
                reserveTimes.add(datePeriod);
            }
        }
        return reserveTimes;
    }

    /**
     * @param afterLendFuseConfigNoticeBo
     * @param lendHoldConfigReq
     * @param dingFundScheduleBasicConfigBo
     * @param dataOperationType
     */
    private void buildLendHoldOperationAfterChangeInfo(LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo, LendHoldConfigReq lendHoldConfigReq, DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo, DataOperationType dataOperationType) {
        afterLendFuseConfigNoticeBo.setAssetId(lendHoldConfigReq.getAssetProductId());
        afterLendFuseConfigNoticeBo.setFreezeTime(lendHoldConfigReq.getFreezeTime());
        afterLendFuseConfigNoticeBo.setReserveTimes(lendHoldConfigReq.getReserveTimes());
        afterLendFuseConfigNoticeBo.setHoldStatus(lendHoldConfigReq.getHoldStatus());
        afterLendFuseConfigNoticeBo.setReleaseLimitTotal(Objects.nonNull(lendHoldConfigReq.getReleaseLimitTotal()) ? String.valueOf(lendHoldConfigReq.getReleaseLimitTotal()) : null);
        afterLendFuseConfigNoticeBo.setReleaseOrderTotal(lendHoldConfigReq.getReleaseOrderTotal());
        dingFundScheduleBasicConfigBo.setAfterLendFuseConfigNoticeBo(afterLendFuseConfigNoticeBo);
        dingFundScheduleBasicConfigBo.setOperationItem(DingNoticeItemEnum.LEND_HOLD_CONFIG.getDesc());
        dingFundScheduleBasicConfigBo.setOperationTime(DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL));
        dingFundScheduleBasicConfigBo.setOperationType(dataOperationType);
        dingFundScheduleBasicConfigBo.setOperator(ParameterThreadLocal.getName());
        dingFundScheduleBasicConfigBo.setOperationTitle("资金延迟放款管理");
    }


    private void insertReserveInfo(LendHoldConfigReq lendHoldConfigReq) {
        for (LendFuseConfigReq.DatePeriod datePeriod : lendHoldConfigReq.getReserveTimes()) {
            tLendReserveConfigMapper.insertSelective(buildLendReserveConfig(lendHoldConfigReq, datePeriod));
        }

    }

    private TLendReserveConfig buildLendReserveConfig(LendHoldConfigReq lendHoldConfigReq, LendFuseConfigReq.DatePeriod datePeriod) {
        TLendReserveConfig tLendReserveConfig = new TLendReserveConfig();
        tLendReserveConfig.setAssetProductId(lendHoldConfigReq.getAssetProductId());
        tLendReserveConfig.setSource(lendHoldConfigReq.getSource());
        tLendReserveConfig.setType(LEConstants.LEND_HOLD_CONFIG_NAME);
        tLendReserveConfig.setStatus(LEConstants.CONFIG_DATE_PERIOD_STATUS);
        tLendReserveConfig.setBeginDate(datePeriod.getBeginDate());
        tLendReserveConfig.setEndDate(datePeriod.getEndDate());
        tLendReserveConfig.setCreatedBy(lendHoldConfigReq.getCreatedBy());
        return tLendReserveConfig;
    }

    private StringBuffer updateReserveInfo(LendHoldConfigReq lendHoldConfigReq) {

        StringBuffer reserveIds = new StringBuffer();
        for (LendFuseConfigReq.DatePeriod datePeriod : lendHoldConfigReq.getReserveTimes()) {
            if (reserveIds.length() > 0) {
                reserveIds.append(",");
            }
            TLendReserveConfig tLendReserveConfig = new TLendReserveConfig();
            if (datePeriod.getId() == null) {
                tLendReserveConfig = buildLendReserveConfig(lendHoldConfigReq, datePeriod);
                tLendReserveConfigMapper.insertSelective(tLendReserveConfig);
                reserveIds.append(tLendReserveConfig.getId());
                continue;
            }
            tLendReserveConfig.setId(datePeriod.getId());
            tLendReserveConfig.setSource(lendHoldConfigReq.getSource());
            tLendReserveConfig.setStatus(datePeriod.getStatus());
            if (StringUtils.isNotEmpty(datePeriod.getBeginDate())) {
                tLendReserveConfig.setBeginDate(datePeriod.getBeginDate());
            }
            if (StringUtils.isNotEmpty(datePeriod.getBeginDate())) {
                tLendReserveConfig.setEndDate(datePeriod.getEndDate());
            }
            tLendReserveConfig.setUpdatedBy(lendHoldConfigReq.getUpdatedBy());
            tLendReserveConfigMapper.updateByPrimaryKeySelective(tLendReserveConfig);
            reserveIds.append(tLendReserveConfig.getId());
        }
        return reserveIds;
    }

    @Override
    public int updateHoldConfig(LendHoldConfigReq lendHoldConfigReq) {
        TLendHoldConfig tLendHoldConfig = new TLendHoldConfig();
        StringBuffer reserveIds = new StringBuffer();
        modelMapper.map(lendHoldConfigReq, tLendHoldConfig);
        handleHoldType(lendHoldConfigReq, tLendHoldConfig);
        boolean observer = Objects.nonNull(lendHoldConfigReq.getObserveTime()) && lendHoldConfigReq.getObserveTime() > 0;
        if (observer) {
            tLendHoldConfig.setObserveStartTime(new Date());
            tLendHoldConfig.setObserveEndTime(DateUtil.addMinutes(tLendHoldConfig.getObserveStartTime(), lendHoldConfigReq.getObserveTime()));
        }
        // 组装变更前的熔断配置
        TLendHoldConfig beforeChangeTLendHold = lendHoldConfigMapper.selectByPrimaryKey(lendHoldConfigReq.getId());
        List<LendFuseConfigReq.DatePeriod> beforeChangeReserveTimes = getDatePeriods(beforeChangeTLendHold.getAssetProductId(), LEConstants.LEND_HOLD_CONFIG_NAME);

        TLendHoldConfig tLendHold;
        if (Objects.nonNull(lendHoldConfigReq.getId())) {
            tLendHold = lendHoldConfigMapper.selectByPrimaryKey(lendHoldConfigReq.getId());
        } else {
            tLendHold = modelMapper.map(queryHoldConfigByAssetId(tLendHoldConfig.getAssetProductId(), tLendHoldConfig.getHoldType()), TLendHoldConfig.class);
        }

        StringBuilder log = new StringBuilder();
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        tLendHoldConfigExample.createCriteria()
                .andIdEqualTo(tLendHold.getId())
                .andVersionEqualTo(tLendHold.getVersion());

        if (StringUtils.equals(lendHoldConfigReq.getUpdateType(), "PART_LEND")) {
//            if(StringUtils.equals(tLendHold.getHoldType(),LendHoldTypeEnum.POLLING.name())) {
//                tLendHoldConfig.setHoldStatus("0");
//            }
            tLendHoldConfig.setBatchNumber(UUID.randomUUID().toString());
            int releaseOrderTotal = lendHoldConfigReq.getReleaseOrderTotal() == null ? 0 : lendHoldConfigReq.getReleaseOrderTotal();
            log.append("发起一次")
                    .append(tLendHold.getHoldType())
                    .append("小批量放款，金额(元):")
                    .append(lendHoldConfigReq.getReleaseLimitTotal() == null ? 0L : (lendHoldConfigReq.getReleaseLimitTotal() * 1000000L) / 100)
                    .append("，小批量放款，订单(单):").append(releaseOrderTotal);
            newCacheService.set(tLendHoldConfig.getBatchNumber(), String.valueOf(wanToFen(lendHoldConfigReq.getReleaseLimitTotal())), 5, TimeUnit.DAYS);
            newCacheService.set(tLendHoldConfig.getBatchNumber() + "orders", String.valueOf(releaseOrderTotal), 5, TimeUnit.DAYS);
        } else if (StringUtils.equals(lendHoldConfigReq.getUpdateType(), "PART_FAIL_LEND")) {
            // 小批量置失败功能
            tLendHoldConfig.setBatchNumber(UUID.randomUUID().toString());
            int failTotalOrders = lendHoldConfigReq.getFailOrderTotal() == null ? 0 : lendHoldConfigReq.getFailOrderTotal();
            log.append("小批量放款置为失败，置为笔数:").append(failTotalOrders);
            newCacheService.set(tLendHoldConfig.getBatchNumber() + "failOrders", String.valueOf(failTotalOrders), 5, TimeUnit.DAYS);
        } else {
            log.append("hold帐开关")
                    .append(StringUtils.equals(lendHoldConfigReq.getHoldStatus(), LEConstants.LEND_HOLD_STATUS) ? "打开了" : "关闭了");
            if (CollectionUtils.isNotEmpty(lendHoldConfigReq.getReserveTimes())) {
                reserveIds = updateReserveInfo(lendHoldConfigReq);
            }
            if (observer) {
                log.append(",观察期:").append(lendHoldConfigReq.getObserveTime()).append("min");
            }
            // 开、关操作，小批量放款金额失效
            log.append(",小批量放款金额已失效");
            tLendHoldConfig.setBatchNumber(IDUtils.genUUID());
            tLendHoldConfig.setReleaseLimitTotal("0");
            if (StringUtils.isBlank(tLendHoldConfig.getUpdatedBy())) {
                tLendHoldConfig.setUpdatedBy(ParameterThreadLocal.getName());
            }
        }
        int res = lendHoldConfigMapper.updateByExampleSelective(tLendHoldConfig, tLendHoldConfigExample);
        //操作日志记录
        if (res == 1 && !tLendHold.getHoldStatus().equals(lendHoldConfigReq.getHoldStatus())) {
            TLendHoldLog tLendHoldLog = new TLendHoldLog();
            tLendHoldLog.setAssetProductId(tLendHold.getAssetProductId());
            tLendHoldLog.setMessage(log.toString());
            tLendHoldLog.setBatchNumber(tLendHoldConfig.getBatchNumber());
            tLendHoldLog.setOperateBy(lendHoldConfigReq.getUpdatedBy());
            tLendHoldLog.setType(LEConstants.LEND_CONFIG_BY_MOKA);
            tLendHoldLog.setReserveId(reserveIds.toString());
            tLendHoldLogMapper.insertSelective(tLendHoldLog);
        }
        // 发送资金延迟放款管理编辑钉钉通知
        sendFundConfigUpdateDingNotice(lendHoldConfigReq, beforeChangeTLendHold, beforeChangeReserveTimes);

        return res;
    }


    private Long wanToFen(Integer value) {
        if (value == null) {
            return 0L;
        }
        return value * 1000000L;
    }

    @Override
    public LendHoldConfigBo queryHoldConfigByAssetId(String assetProductId, String holdType) {
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        tLendHoldConfigExample.createCriteria()
                .andAssetProductIdEqualTo(assetProductId)
                .andHoldTypeEqualTo(holdType);

        List<TLendHoldConfig> lendHoldConfigs = lendHoldConfigMapper.selectByExample(tLendHoldConfigExample);
        LendHoldConfigBo lendHoldConfigBo = null;
        if (CollectionUtils.isNotEmpty(lendHoldConfigs)) {
            lendHoldConfigBo = new LendHoldConfigBo();
            TLendHoldConfig tLendHoldConfig = lendHoldConfigs.get(0);
            modelMapper.map(tLendHoldConfig, lendHoldConfigBo);
            appendLendConfigBo(lendHoldConfigBo);
        }
        return lendHoldConfigBo;
    }

    @Override
    public List<LendHoldConfigLogBo> queryHoldConfigLog(LendHoldConfigBaseReq lendHoldConfigBaseReq) {
        TLendHoldLogExample tLendHoldLogExample = new TLendHoldLogExample();
        tLendHoldLogExample.createCriteria()
                .andAssetProductIdEqualTo(lendHoldConfigBaseReq.getAssetProductId());
        List<TLendHoldLog> tLendHoldLogs = tLendHoldLogMapper.selectByAssetProductId(lendHoldConfigBaseReq.getAssetProductId(), 10);
        List<LendHoldConfigLogBo> logResults = Lists.newArrayList();
        for (TLendHoldLog tLendHoldLog : tLendHoldLogs) {
            LendHoldConfigLogBo lendHoldConfigLogBo = new LendHoldConfigLogBo();
            lendHoldConfigLogBo.setMessage(tLendHoldLog.getMessage());
            lendHoldConfigLogBo.setRecordTime(tLendHoldLog.getCreatedAt());
            lendHoldConfigLogBo.setOperateSource(tLendHoldLog.getOperateBy());
            logResults.add(lendHoldConfigLogBo);
        }
        return logResults;
    }

    private List<LendHoldConfigBo> covertLendHoldConfigBo(List<TLendHoldConfig> lendHoldConfigs) {
        List<LendHoldConfigBo> lendHoldConfigBos = lendHoldConfigs.stream()
                .map(tLendHoldConfig -> {
                    LendHoldConfigBo lendHoldConfigBo = new LendHoldConfigBo();
                    modelMapper.map(tLendHoldConfig, lendHoldConfigBo);
                    appendLendConfigBo(lendHoldConfigBo);
                    return lendHoldConfigBo;
                })
                .collect(Collectors.toList());

        for (LendHoldConfigBo lendHoldConfigBo : lendHoldConfigBos) {
            String amountStr = newCacheService.get(lendHoldConfigBo.getAssetProductId() + "HOLD_AMOUNT");
            Long amount = StringUtils.isNotBlank(amountStr) ? Long.parseLong(amountStr) : null;
            lendHoldConfigBo.setTotalAmount(String.valueOf(fenToWan(amount)));
            lendHoldConfigBo.setTotalOrders(newCacheService.get(lendHoldConfigBo.getAssetProductId() + "HOLD_ORDERS"));

            // 是否显示批量置失败按钮: 仅重资产展示
            if (parseIntNotNull(lendHoldConfigBo.getTotalOrders()) > 0 &&
                    isHeavyAsset(lendHoldConfigBo.getAssetBankName(), lendHoldConfigBo.getAssetProductId())) {
                lendHoldConfigBo.setShowFailButton(true);
            }
        }
        return lendHoldConfigBos;
    }


    private Double fenToWan(Long value) {
        if (value == null) {
            return 0d;
        }
        return BigDecimal.valueOf(value).divide(BigDecimal.valueOf(1000000), 2, BigDecimal.ROUND_DOWN).doubleValue();
    }

    private String getMagicIdentifier(String assetProductId, String batchNumber) {
        String identifier = assetProductId;
        if (StringUtils.isNotBlank(batchNumber)) {
            identifier = identifier + "&" + batchNumber;
        }
        return identifier;
    }

    /**
     * 是否在冷静期判断
     *
     * @param assetId
     * @return
     */
    public boolean isFreezePeriod(String assetId, String status) {
        TLendHoldLogExample example = new TLendHoldLogExample();
        example.createCriteria().andAssetProductIdEqualTo(assetId).andTypeEqualTo(LEConstants.LEND_CONFIG_BY_MOKA);
        example.setOrderByClause(" id desc");
        List<TLendHoldLog> lendHoldLogs = tLendHoldLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(lendHoldLogs)) {
            return false;
        }
        TLendHoldLog lendHoldLog = lendHoldLogs.get(0);
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        tLendHoldConfigExample.createCriteria()
                .andAssetProductIdEqualTo(assetId)
                .andHoldTypeEqualTo(LendHoldTypeEnum.PUSH_ORDER.name())
                .andHoldStatusNotEqualTo(status);
        List<TLendHoldConfig> lendHoldConfigs = lendHoldConfigMapper.selectByExample(tLendHoldConfigExample);
        if (CollectionUtils.isEmpty(lendHoldConfigs)) {
            return false;
        }
        //hold账关闭的指令不判断冷静期
        //if(!LEConstants.LEND_HOLD_STATUS.equals(status)){
        //    return false;
        //}
        TLendHoldConfig tLendHoldConfig = lendHoldConfigs.get(0);

        return new DateTime(lendHoldLog.getCreatedAt()).plusMinutes(tLendHoldConfig.getFreezeTime()).isAfter(new DateTime());
    }

    /**
     * 是否hold所有订单
     *
     * @return
     */
    @Override
    public boolean isAllOrderHold() {
        LendHoldConfigBo lendHoldConfigBo = this.queryHoldConfigByAssetId(ALL_ORDER_HOLD_ASSET_PRODUCT, LendHoldTypeEnum.ALL_ORDER.name());
        if (lendHoldConfigBo == null) {
            return false;
        }

        return LEConstants.LEND_HOLD_STATUS.equals(lendHoldConfigBo.getHoldStatus());
    }

    /**
     * 是否在黑暗期
     *
     * @return
     */
    @Override
    public boolean isDarkPeriod(String bank, String assetId) {
        String key = new StringBuilder(bank).append("-").append(assetId).toString();
        if (LCConfigs.getFundsLendRule() != null && LCConfigs.getFundsLendRule().containsKey(key) && LCConfigs.getFundsLendRule().get(key) != null) {
            LendRule lendRule = LCConfigs.getFundsLendRule().get(key);
            LendRule.FundDarkPeriod fundDarkPeriod = lendRule.getFundDarkPeriod();
            if (fundDarkPeriod == null) {
                return false;
            }

            if (Boolean.FALSE.equals(fundDarkPeriod.getDarkPeriod())) {
                return false;
            }

            if (isInHour(new Date(), fundDarkPeriod.getDarkStartTime(), fundDarkPeriod.getDarkEndTime())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否在黑暗期
     *
     * @return
     */
    @Override
    public boolean isDarkPeriod(String bank, String assetId, FundConfigLendConfig lendRule) {
        if (lendRule != null) {
            DarkPeriod fundDarkPeriod = lendRule.getDarkPeriodModule().getFundDarkPeriod();
            if (fundDarkPeriod == null) {
                return false;
            }
            if (Boolean.FALSE.equals(fundDarkPeriod.getDarkPeriod())) {
                return false;
            }
            if (isInHour(new Date(), fundDarkPeriod.getDarkStartTime(), fundDarkPeriod.getDarkEndTime())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前时间是否在时间范围内，只比较时分秒
     *
     * @param startTime 时分秒格式 HH:mm:ss
     * @param endTime   时分秒格式 HH:mm:ss
     * @return
     */
    public static boolean isInHour(Date date, String startTime, String endTime) {
        String oneDayStartTime = "00:00";
        String oneDayEndTime = "23:59";
        // 先判断开始时间 和 结束时间是否是同一天
        if (startTime.indexOf(":") < 0 || endTime.indexOf(":") < 0) {
            return true;
        } else {
            String currentTime = new DateTime(date).toString("HH:mm");
            // 如果结束时间 小于 开始时间，说明跨日
            if (compareTime(endTime, startTime) < 0) {
                // 跨日需要拆分两个时间段，判断当前时间大于等于开始时间 且 小于等于23：59
                if (compareTime(currentTime, startTime) > -1 && compareTime(currentTime, oneDayEndTime) < 1) {
                    return true;
                } else {
                    if (compareTime(currentTime, oneDayStartTime) > -1 && compareTime(currentTime, endTime) < 1) {
                        return true;
                    }
                }
            }

            return compareTime(currentTime, startTime) > -1 && compareTime(currentTime, endTime) < 1;
        }
    }

    /**
     * 结束时间 是否 早于开始时间
     *
     * @param startTime
     * @param endTime
     * @return
     */
    private static int compareTime(String startTime, String endTime) {
        String[] startTimeArr = startTime.split(":");
        int startSeconds = Integer.valueOf(startTimeArr[0]) * 3600 + Integer.valueOf(startTimeArr[1]) * 60;
        String[] endTimeArr = endTime.split(":");
        int endSeconds = Integer.valueOf(endTimeArr[0]) * 3600 + Integer.valueOf(endTimeArr[1]) * 60;

        return (startSeconds < endSeconds) ? -1 : ((startSeconds == endSeconds) ? 0 : 1);
    }

    @Override
    public void holdByAssetId(HoldAndFuseBaseReq baseReq) {
        Args.notNull(baseReq.getAssetId(), "assetId");
        Args.notNull(baseReq.getStatus(), "status");
        String assetId = baseReq.getAssetId();
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        tLendHoldConfigExample.createCriteria()
                .andAssetProductIdEqualTo(assetId);
        if (isFreezePeriod(assetId, baseReq.getStatus())) {
            log.info("处于hold账冷静期_{}", assetId);
            return;
        }
        List<TLendHoldConfig> lendHoldConfigs = lendHoldConfigMapper.selectByExample(tLendHoldConfigExample);
        if (CollectionUtils.isNotEmpty(lendHoldConfigs)) {
            TLendHoldConfig lendHoldConfig = lendHoldConfigs.get(0);

            if (!baseReq.getStatus().equals(lendHoldConfig.getHoldStatus())) {
                String msg = LEConstants.LEND_HOLD_STATUS.equals(baseReq.getStatus()) ? COMMAND_CNETER_HOLD_MSG : COMMAND_CNETER_HOLD_COVER_MSG;
                lendHoldConfig.setHoldStatus(baseReq.getStatus());
                lendHoldConfig.setUpdatedBy("指令中心hold账");
                int res = lendHoldConfigMapper.updateByExampleSelective(lendHoldConfig, tLendHoldConfigExample);
                if (res == 1) {
                    TLendHoldLog tLendHoldLog = new TLendHoldLog();
                    tLendHoldLog.setAssetProductId(assetId);
                    tLendHoldLog.setMessage(msg);
                    tLendHoldLog.setBatchNumber(lendHoldConfig.getBatchNumber());
                    tLendHoldLog.setOperateBy("指令中心hold账");
                    tLendHoldLog.setType(LEConstants.LEND_CONFIG_BY_COMMAND);
                    tLendHoldLogMapper.insertSelective(tLendHoldLog);
                    insertCommandCenterLog(LEConstants.LEND_HOLD_STATUS + assetId);
                }

            }

        } else if (LEConstants.LEND_HOLD_STATUS.equals(baseReq.getStatus())) {
            LendHoldConfigReq lendHoldConfigReq = new LendHoldConfigReq();
            lendHoldConfigReq.setAssetProductId(assetId);
            lendHoldConfigReq.setAssetBankName(assetId);
            lendHoldConfigReq.setHoldStatus(LEConstants.LEND_HOLD_STATUS);
            lendHoldConfigReq.setHoldType(LendHoldTypeEnum.PUSH_ORDER.toString());
            lendHoldConfigReq.setCreatedBy(LEConstants.LEND_CONFIG_BY_COMMAND);
            lendHoldConfigReq.setSource(LEConstants.LEND_CONFIG_BY_COMMAND);
            createHoldConfig(lendHoldConfigReq);
            insertCommandCenterLog("指令中心触发新增hold账" + assetId);
        }
    }

    @Override
    public List<TLendHoldConfig> queryHoldConfigByAssetIds(List<String> assetProductId) {
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        final TLendHoldConfigExample.Criteria criteria = tLendHoldConfigExample.createCriteria();
        criteria.andHoldStatusEqualTo(LEConstants.LEND_HOLD_STATUS);
        if (CollectionUtils.isNotEmpty(assetProductId)) {
            criteria.andAssetProductIdIn(assetProductId);
        }
        List<TLendHoldConfig> lendHoldConfigs = lendHoldConfigMapper.selectByExample(tLendHoldConfigExample);
        return lendHoldConfigs;
    }

    @Override
    public List<String> queryAllHoldConfigByCache() {
        String json = newCacheService.get(HOLD_ASSETS_KEY);
        if (StringUtils.isNotBlank(json)) {
            return JSON.parseArray(json, String.class);
        }
        List<String> result;
        synchronized (this) {
            if (StringUtils.isNotBlank(json = newCacheService.get(HOLD_ASSETS_KEY))) {
                return JSON.parseArray(json, String.class);
            }
            // hold账内
            List<String> holdConfigBanks = inHoldConfigBanks();
            // 预约期内
            List<String> inReservePeriodBanks = iLendConfigCommonService.inReservePeriodBanks();
            // 合并去重
            result = Stream.concat(holdConfigBanks.stream(), inReservePeriodBanks.stream())
                    .distinct().collect(Collectors.toList());
            newCacheService.set(HOLD_ASSETS_KEY, JSON.toJSONString(result), 60, TimeUnit.SECONDS);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    @Override
    public void deleteHoldConfig(Integer id) {
        if (Objects.isNull(id)) {
            throw new CjjClientException(ErrorRspCode.PARAMS_LACK.getCode(), ErrorRspCode.PARAMS_LACK.getMsg());
        }
        // 查询熔断信息
        TLendHoldConfig tLendHoldConfig = lendHoldConfigMapper.selectByPrimaryKey(id);
        if (Objects.isNull(tLendHoldConfig)) {
            return;
        }

        // 删除熔断信息
        lendHoldConfigMapper.deleteByPrimaryKey(id);


        // 删除时间段信息
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        example.createCriteria().andAssetProductIdEqualTo(tLendHoldConfig.getAssetProductId())
                .andTypeEqualTo(LEConstants.LEND_HOLD_CONFIG_NAME);
        tLendReserveConfigMapper.deleteByExample(example);

        // 记录操作记录
        TLendHoldLog tLendHoldLog = new TLendHoldLog();
        tLendHoldLog.setAssetProductId(tLendHoldConfig.getAssetProductId());
        tLendHoldLog.setMessage("删除hold账");
        tLendHoldLog.setOperateBy(ParameterThreadLocal.getName());
        tLendHoldLog.setCreatedAt(new Date());
        tLendHoldLogMapper.insertSelective(tLendHoldLog);
    }

    private void insertCommandCenterLog(String assetId) {
        TLendCommandcenterLog tLendCommandcenterLog = new TLendCommandcenterLog();
        tLendCommandcenterLog.setAssetProductId(assetId);
        tLendCommandcenterLog.setType(LEConstants.LEND_HOLD_CONFIG_NAME);
        tLendCommandcenterLog.setRequestParam(assetId);
        tLendCommandcenterLogMapper.insertSelective(tLendCommandcenterLog);
    }

    /**
     * 查询处于hold账中的资方列表
     * <p>
     * 本方法旨在通过查询数据库中符合条件的配置信息，来获取与这些配置关联的银行列表
     * 主要用于处理需要了解哪些银行的配置目前处于冻结状态的业务逻辑
     *
     * @return 包含所有处于冻结状态的配置所关联的银行的列表
     */
    private List<String> inHoldConfigBanks() {
        TLendHoldConfigExample tLendHoldConfigExample = new TLendHoldConfigExample();
        final TLendHoldConfigExample.Criteria criteria = tLendHoldConfigExample.createCriteria();
        criteria.andHoldStatusEqualTo(LEConstants.LEND_HOLD_STATUS);
        List<TLendHoldConfig> lendHoldConfigs = lendHoldConfigMapper.selectByExample(tLendHoldConfigExample);
        // 创建一个空的字符串列表，用于存储查询结果中的银行信息
        List<String> holdConfigBanks = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(lendHoldConfigs)) {
            // 通过流式处理，将查询结果中的每个配置的assetProductId字段值提取出来，收集到一个新列表中
            holdConfigBanks = lendHoldConfigs.stream()
                    .map(TLendHoldConfig::getAssetProductId)
                    .collect(Collectors.toList());
        }
        // 返回最终整理好的银行列表
        return holdConfigBanks;
    }


    /**
     * 将字符串转换为整数如果字符串为空或空白，则返回0
     *
     * @param value 待转换的字符串
     * @return 转换后的整数值，如果输入字符串为空或空白，则返回0
     */
    private int parseIntNotNull(String value) {
        // 检查字符串是否为空或空白，如果是，则返回0
        if (StringUtils.isBlank(value)) {
            return 0;
        }
        // 将字符串成功转换为整数并返回
        return Integer.parseInt(value);
    }

    /**
     * 判断是否为重资产
     *
     * @param assetBankName 资产银行名称
     * @param assetId       资产ID
     * @return 如果是轻资产返回true，否则返回false
     */
    private boolean isHeavyAsset(String assetBankName, String assetId) {
        // 当资产银行名称不为空或不为blank时，尝试通过资产银行名称判断是否为轻资产
        if (StringUtils.isNotBlank(assetBankName)) {
            // 通过资产银行名称获取资产属性，并判断是否为轻资产
            return AssetAttributeEnum.HEAVY_ASSET.equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(assetBankName));
        }
        // 获取配置中的资产合作伙伴配置
        Map<String, FundsPartner> assetMap = configs.getFundsPartnerConfig();

        // 在配置中查找包含资产ID的资产项
        Optional<Map.Entry<String, FundsPartner>> first = assetMap.entrySet().stream()
                .filter(entry -> entry.getKey().contains(assetId)).findFirst();
        // 如果找到了匹配的资产项
        if (first.isPresent()) {
            // 获取资产项的值
            FundsPartner value = first.get().getValue();
            // 判断资产属性是否为轻资产
            return AssetAttributeEnum.HEAVY_ASSET.getCode().equals(value.getAssetsAttribute());
        }
        // 如果无法通过资产银行名称或资产ID判断是否为重资产，返回false
        return false;
    }
}
