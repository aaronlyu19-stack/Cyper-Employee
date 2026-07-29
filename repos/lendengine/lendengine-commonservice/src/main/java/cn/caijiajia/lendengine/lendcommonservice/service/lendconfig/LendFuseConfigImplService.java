package cn.caijiajia.lendengine.lendcommonservice.service.lendconfig;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.client.delegator.FundConfigFeign;
import cn.caijiajia.lendengine.common.bo.LendFuseConfigBo;
import cn.caijiajia.lendengine.common.bo.LendFuseConfigLogBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingFundScheduleBasicConfigBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingNoticeBaseBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.LendFuseConfigNoticeBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.constant.DataOperationType;
import cn.caijiajia.lendengine.common.constant.DingNoticeItemEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.common.req.HoldAndFuseBaseReq;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.lendcommonservice.domain.*;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendCommandcenterLogMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendFuseConfigMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendFuseLogMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendReserveConfigMapper;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.ILendConfigCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.dingnotice.AbstractDingNoticeBaseService;
import cn.caijiajia.lendengine.lendcommonservice.service.dingnotice.DingNoticeHandleFactory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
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

import java.util.*;
import java.util.stream.Collectors;

/**
 * Name: cn.caijiajia.lendengine.lendcommonservice.service.lendconfig<br>
 * Date: 2020-07-22<br>
 * Time: 10:08<br>
 *
 * @author zhangzhiwei
 */
@Service
@Slf4j
public class LendFuseConfigImplService implements ILendFuseConfigService {

    public static final String COMMA = ",";
    @Autowired
    private TLendFuseConfigMapper lendFuseConfigMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TLendReserveConfigMapper tLendReserveConfigMapper;

    @Autowired
    private TLendFuseLogMapper lendFuseLogMapper;

    @Autowired
    private TLendCommandcenterLogMapper tLendCommandcenterLogMapper;

    @Autowired
    private ILendConfigCommonService iLendConfigCommonService;

    @Autowired
    private FundConfigFeign fundConfigFeign;

    @Autowired
    private TLendHoldConfigService tLendHoldConfigService;

    @Autowired
    private DingNoticeHandleFactory dingNoticeHandleFactory;

    private static final String COMMAND_CENTER_FUSE_MSG = "指令中心打开熔断";

    private static final String COMMAND_CENTER_FUSE_RESET_MSG = "指令中心关闭熔断";

    @Override
    public PagingResult<LendFuseConfigBo> queryFuseConfigs(LendFuseConfigReq lendFuseConfigReq) {
        TLendFuseConfigExample tLendFuseConfigExample = new TLendFuseConfigExample();
        TLendFuseConfigExample.Criteria criteria = tLendFuseConfigExample.createCriteria();
        if (StringUtils.isNotBlank(lendFuseConfigReq.getAssetProductId())) {
            if (lendFuseConfigReq.getAssetProductId().contains(COMMA)) {
                criteria.andAssetProductIdIn(Arrays.asList(lendFuseConfigReq.getAssetProductId().split(COMMA)));
            } else {
                criteria.andAssetProductIdEqualTo(lendFuseConfigReq.getAssetProductId());
            }
        }

        if (StringUtils.isNotBlank(lendFuseConfigReq.getFuseStatus())) {
            criteria.andFuseStatusEqualTo(lendFuseConfigReq.getFuseStatus());
        }

        if (StringUtils.isNotBlank(lendFuseConfigReq.getFuseType())) {
            criteria.andFuseTypeEqualTo(lendFuseConfigReq.getFuseType());
        }
        PagingResult<LendFuseConfigBo> pagingResult = new PagingResult<>();
        PageInfo<TLendFuseConfig> pageInfo = PageHelper.startPage(lendFuseConfigReq.getPage(),
                lendFuseConfigReq.getPageSize()).doSelectPageInfo(new ISelect() {
            @Override
            public void doSelect() {
                lendFuseConfigMapper.selectByExample(tLendFuseConfigExample);
            }
        });

        pagingResult.setPageSize(lendFuseConfigReq.getPageSize());
        pagingResult.setPageCount(pageInfo.getPages());
        pagingResult.setPage(lendFuseConfigReq.getPage());
        pagingResult.setRecords(covertLendFuseConfigBo(pageInfo.getList()));
        pagingResult.setRecordCount(pageInfo.getTotal());


        if (lendFuseConfigReq.getPage() < pageInfo.getPages()) {
            pagingResult.setHasMore(true);
        }
        return pagingResult;
    }

    private List<LendFuseConfigBo> covertLendFuseConfigBo(List<TLendFuseConfig> lendFuseConfigs) {
        List<LendFuseConfigBo> lendFuseConfigBos = lendFuseConfigs.stream()
                .map(tLendFuseConfig -> {
                    LendFuseConfigBo lendFuseConfigBo = new LendFuseConfigBo();
                    modelMapper.map(tLendFuseConfig, lendFuseConfigBo);
                    appendLendConfigBo(lendFuseConfigBo);
                    return lendFuseConfigBo;
                })
                .collect(Collectors.toList());

        return lendFuseConfigBos;
    }

    private void appendLendConfigBo(LendFuseConfigBo lendFuseConfigBo) {
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        example.createCriteria().andAssetProductIdEqualTo(lendFuseConfigBo.getAssetProductId())
                .andTypeEqualTo(LEConstants.LEND_FUSE_CONFIG_NAME)
                .andStatusEqualTo(LEConstants.CONFIG_DATE_PERIOD_STATUS);
        List<TLendReserveConfig> tLendReserveConfigs = tLendReserveConfigMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(tLendReserveConfigs)) {
            List<Map<String, LendFuseConfigReq.DatePeriod>> reserveTimes = Lists.newArrayList();
            for (TLendReserveConfig tLendReserveConfig : tLendReserveConfigs) {
                Map<String, LendFuseConfigReq.DatePeriod> map = Maps.newHashMap();
                LendFuseConfigReq.DatePeriod datePeriod = new LendFuseConfigReq.DatePeriod();
                datePeriod.setEndDate(tLendReserveConfig.getEndDate());
                datePeriod.setStatus(tLendReserveConfig.getStatus());
                datePeriod.setId(tLendReserveConfig.getId());
                datePeriod.setBeginDate(tLendReserveConfig.getBeginDate());
                map.put("预约时间段", datePeriod);
                reserveTimes.add(map);
            }
            lendFuseConfigBo.setReserveTimes(reserveTimes);
        }
    }

    @Override
    public int createFuseConfig(LendFuseConfigReq lendFuseConfigReq) {
        TLendFuseConfig tLendFuseConfig = new TLendFuseConfig();
        modelMapper.map(lendFuseConfigReq, tLendFuseConfig);
        int res;
        try {
            res = lendFuseConfigMapper.insertSelective(tLendFuseConfig);
            if (CollectionUtils.isEmpty(lendFuseConfigReq.getReserveTimes())) {
                fundConfigFeign.sendToFundConfig();
                // 发送资金熔断管理新增钉钉通知
                sendFundConfigAddDingNotice(lendFuseConfigReq);
                return res;
            }
            insertReserveInfo(lendFuseConfigReq);
            fundConfigFeign.sendToFundConfig();
        } catch (DuplicateKeyException e) {
            throw new CjjClientException(ErrorRspCode.BANK_EXIST.getCode(), ErrorRspCode.BANK_EXIST.getMsg());
        }
        // 发送资金熔断管理新增钉钉通知
        sendFundConfigAddDingNotice(lendFuseConfigReq);
        return res;
    }


    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    @Override
    public void deleteFuseConfig(Integer id) {
        if (Objects.isNull(id)) {
            return;
        }

        // 查询熔断信息
        TLendFuseConfig tLendFuseConfig = lendFuseConfigMapper.selectByPrimaryKey(id);
        if (Objects.isNull(tLendFuseConfig)) {
            return;
        }

        // 删除熔断信息
        lendFuseConfigMapper.deleteByPrimaryKey(id);

        // 删除预约时段信息
        TLendReserveConfigExample example = new TLendReserveConfigExample();
        example.createCriteria().andAssetProductIdEqualTo(tLendFuseConfig.getAssetProductId())
                .andTypeEqualTo(LEConstants.LEND_FUSE_CONFIG_NAME);
        tLendReserveConfigMapper.deleteByExample(example);

        // 插入操作记录
        TLendFuseLog lendFuseLog = new TLendFuseLog();
        lendFuseLog.setAssetProductId(tLendFuseConfig.getAssetProductId());
        lendFuseLog.setCreatedAt(new Date());
        lendFuseLog.setMessage("删除Fuse信息");
        lendFuseLog.setOperateBy(ParameterThreadLocal.getName());
        lendFuseLogMapper.insertSelective(lendFuseLog);
    }


    private void insertReserveInfo(LendFuseConfigReq lendFuseConfigReq) {
        for (LendFuseConfigReq.DatePeriod datePeriod : lendFuseConfigReq.getReserveTimes()) {

            tLendReserveConfigMapper.insertSelective(buildReserveConfig(lendFuseConfigReq, datePeriod));
        }

    }

    private TLendReserveConfig buildReserveConfig(LendFuseConfigReq lendFuseConfigReq,
                                                  LendFuseConfigReq.DatePeriod datePeriod) {
        TLendReserveConfig tLendReserveConfig = new TLendReserveConfig();
        tLendReserveConfig.setStatus(LEConstants.CONFIG_DATE_PERIOD_STATUS);
        tLendReserveConfig.setBeginDate(datePeriod.getBeginDate());
        tLendReserveConfig.setAssetProductId(lendFuseConfigReq.getAssetProductId());
        tLendReserveConfig.setSource(lendFuseConfigReq.getSource());
        tLendReserveConfig.setType(LEConstants.LEND_FUSE_CONFIG_NAME);
        tLendReserveConfig.setEndDate(datePeriod.getEndDate());
        tLendReserveConfig.setCreatedBy(lendFuseConfigReq.getCreatedBy());
        return tLendReserveConfig;
    }

    @Override
    public int updateFuseConfig(LendFuseConfigReq lendFuseConfigReq) {
        TLendFuseConfig tLendFuseConfig = new TLendFuseConfig();
        modelMapper.map(lendFuseConfigReq, tLendFuseConfig);
        // 查询变更前的配置信息
        TLendFuseConfig beforeChangeLendFuseConfig = lendFuseConfigMapper.selectByPrimaryKey(lendFuseConfigReq.getId());
        List<LendFuseConfigReq.DatePeriod> beforeChangeReserveTimes =
                tLendHoldConfigService.getDatePeriods(lendFuseConfigReq.getAssetProductId(),
                        LEConstants.LEND_FUSE_CONFIG_NAME);

        boolean observe = Objects.nonNull(lendFuseConfigReq.getObserveTime()) && lendFuseConfigReq.getObserveTime() > 0;
        if (observe) {
            tLendFuseConfig.setObserveStartTime(new Date());
            tLendFuseConfig.setObserveEndTime(DateUtil.addMinutes(tLendFuseConfig.getObserveStartTime(),
                    lendFuseConfigReq.getObserveTime()));
        }
        StringBuilder log = new StringBuilder();
        TLendFuseConfig lendFuseConfig;
        if (Objects.nonNull(lendFuseConfigReq.getId())) {
            lendFuseConfig = lendFuseConfigMapper.selectByPrimaryKey(lendFuseConfigReq.getId());
        } else {
            lendFuseConfig = modelMapper.map(queryFuseConfigByAssetId(lendFuseConfigReq.getAssetProductId()),
                    TLendFuseConfig.class);
        }
        TLendFuseConfigExample tLendFuseConfigExample = new TLendFuseConfigExample();
        tLendFuseConfigExample.createCriteria()
                .andIdEqualTo(lendFuseConfig.getId());
        log.append("fuse开关")
                .append(StringUtils.equals(lendFuseConfigReq.getFuseStatus(), LEConstants.LEND_HOLD_STATUS) ? "打开了" :
                        "关闭了");
        if (observe) {
            log.append(",观察期:").append(lendFuseConfigReq.getObserveTime()).append("min");
        }
        StringBuffer reserveIds = new StringBuffer();
        if (CollectionUtils.isNotEmpty(lendFuseConfigReq.getReserveTimes())) {
            reserveIds = updateReserveInfo(lendFuseConfigReq);
        }
        int res = lendFuseConfigMapper.updateByExampleSelective(tLendFuseConfig, tLendFuseConfigExample);
        //操作日志记录
        if (res == 1 && !lendFuseConfig.getFuseStatus().equals(lendFuseConfigReq.getFuseStatus())) {
            TLendFuseLog tLendFuseLog = new TLendFuseLog();
            tLendFuseLog.setAssetProductId(lendFuseConfigReq.getAssetProductId());
            tLendFuseLog.setMessage(log.toString());
            tLendFuseLog.setOperateBy(lendFuseConfigReq.getUpdatedBy());
            tLendFuseLog.setType(LEConstants.LEND_CONFIG_BY_MOKA);
            tLendFuseLog.setReserveId(reserveIds.toString());
            lendFuseLogMapper.insertSelective(tLendFuseLog);
        }
        fundConfigFeign.sendToFundConfig();

        // 发送资金熔断管理钉钉通知
        sendFundConfigUpdateDingNotice(lendFuseConfigReq, beforeChangeLendFuseConfig, beforeChangeReserveTimes);
        return res;
    }


    /**
     * 发送资金熔断管理新增钉钉通知
     *
     * @param lendFuseConfigReq
     */
    private void sendFundConfigAddDingNotice(LendFuseConfigReq lendFuseConfigReq) {

        try {
            AbstractDingNoticeBaseService<DingNoticeBaseBo> processService =
                    dingNoticeHandleFactory.getProcessService(DingNoticeItemEnum.LEND_FUSE_CONFIG.name());
            DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo = new DingFundScheduleBasicConfigBo();
            LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = new LendFuseConfigNoticeBo();

            // 组装变更后的熔断配置
            buildFundConfigOperationBaseInfo(lendFuseConfigReq, dingFundScheduleBasicConfigBo,
                    afterLendFuseConfigNoticeBo, DataOperationType.INSERT);

            processService.markDownDingNotice(dingFundScheduleBasicConfigBo);
        } catch (Exception e) {
            log.info("资金管理平台->放款管理→资金熔断管理 新增 发送钉钉通知异常：", e);
        }
    }

    /**
     * 组装资金熔断配置变更基本信息
     *
     * @param lendFuseConfigReq
     * @param dingFundScheduleBasicConfigBo
     * @param afterLendFuseConfigNoticeBo
     */
    private void buildFundConfigOperationBaseInfo(LendFuseConfigReq lendFuseConfigReq,
                                                  DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo,
                                                  LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo,
                                                  DataOperationType dataOperationType) {
        afterLendFuseConfigNoticeBo.setAssetId(lendFuseConfigReq.getAssetProductId());
        afterLendFuseConfigNoticeBo.setFreezeTime(lendFuseConfigReq.getFreezeTime());
        afterLendFuseConfigNoticeBo.setFuseStatus(lendFuseConfigReq.getFuseStatus());
        afterLendFuseConfigNoticeBo.setReserveTimes(lendFuseConfigReq.getReserveTimes());
        dingFundScheduleBasicConfigBo.setAfterLendFuseConfigNoticeBo(afterLendFuseConfigNoticeBo);
        dingFundScheduleBasicConfigBo.setOperationItem(DingNoticeItemEnum.LEND_FUSE_CONFIG.getDesc());
        dingFundScheduleBasicConfigBo.setOperationTime(DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL));
        dingFundScheduleBasicConfigBo.setOperationType(dataOperationType);
        dingFundScheduleBasicConfigBo.setOperator(ParameterThreadLocal.getName());
        dingFundScheduleBasicConfigBo.setOperationTitle("资金熔断管理");
    }

    /**
     * 发送资金熔断管理钉钉通知
     *
     * @param lendFuseConfigReq
     */
    private void sendFundConfigUpdateDingNotice(LendFuseConfigReq lendFuseConfigReq,
                                                TLendFuseConfig beforeChangeLendFuseConfig,
                                                List<LendFuseConfigReq.DatePeriod> beforeChangeReserveTimes) {

        try {
            if (Objects.isNull(beforeChangeLendFuseConfig)) {
                return;
            }
            AbstractDingNoticeBaseService<DingNoticeBaseBo> processService =
                    dingNoticeHandleFactory.getProcessService(DingNoticeItemEnum.LEND_FUSE_CONFIG.name());
            DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo = new DingFundScheduleBasicConfigBo();
            LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = new LendFuseConfigNoticeBo();
            LendFuseConfigNoticeBo beforeLendFuseConfigNoticeBo = new LendFuseConfigNoticeBo();
            // 组装变更前的熔断配置
            beforeLendFuseConfigNoticeBo.setAssetId(beforeChangeLendFuseConfig.getAssetProductId());
            beforeLendFuseConfigNoticeBo.setFreezeTime(beforeChangeLendFuseConfig.getFreezeTime());
            beforeLendFuseConfigNoticeBo.setReserveTimes(beforeChangeReserveTimes);
            beforeLendFuseConfigNoticeBo.setFuseStatus(beforeChangeLendFuseConfig.getFuseStatus());
            dingFundScheduleBasicConfigBo.setBeforeLendFuseConfigNoticeBo(beforeLendFuseConfigNoticeBo);
            // 组装变更后的熔断配置
            buildFundConfigOperationBaseInfo(lendFuseConfigReq, dingFundScheduleBasicConfigBo,
                    afterLendFuseConfigNoticeBo, DataOperationType.UPDATE);

            processService.markDownDingNotice(dingFundScheduleBasicConfigBo);
        } catch (Exception e) {
            log.info("资金管理平台->放款管理→资金熔断管理 修改 发送钉钉通知异常：", e);
        }
    }

    private StringBuffer updateReserveInfo(LendFuseConfigReq lendFuseConfigReq) {
        StringBuffer reserveIds = new StringBuffer();
        for (LendFuseConfigReq.DatePeriod datePeriod : lendFuseConfigReq.getReserveTimes()) {
            if (reserveIds.length() > 0) {
                reserveIds.append(COMMA);
            }
            TLendReserveConfig tLendReserveConfig = new TLendReserveConfig();
            if (datePeriod.getId() == null) {
                tLendReserveConfig = buildReserveConfig(lendFuseConfigReq, datePeriod);
                tLendReserveConfigMapper.insertSelective(tLendReserveConfig);
                reserveIds.append(tLendReserveConfig.getId());
                continue;
            }

            if (StringUtils.isNotEmpty(datePeriod.getBeginDate())) {
                tLendReserveConfig.setBeginDate(datePeriod.getBeginDate());
            }
            tLendReserveConfig.setId(datePeriod.getId());
            if (StringUtils.isNotEmpty(datePeriod.getEndDate())) {
                tLendReserveConfig.setEndDate(datePeriod.getEndDate());
            }

            tLendReserveConfig.setSource(lendFuseConfigReq.getSource());
            tLendReserveConfig.setStatus(datePeriod.getStatus());

            tLendReserveConfig.setUpdatedBy(lendFuseConfigReq.getUpdatedBy());
            tLendReserveConfigMapper.updateByPrimaryKeySelective(tLendReserveConfig);
            reserveIds.append(tLendReserveConfig.getId());
        }
        return reserveIds;
    }

    @Override
    public LendFuseConfigBo queryFuseConfigByAssetId(String assetProductId) {
        TLendFuseConfigExample tLendFuseConfigExample = new TLendFuseConfigExample();
        tLendFuseConfigExample.createCriteria()
                .andAssetProductIdEqualTo(assetProductId);

        List<TLendFuseConfig> lendFuseConfigs = lendFuseConfigMapper.selectByExample(tLendFuseConfigExample);
        LendFuseConfigBo lendFuseConfigBo = null;
        if (CollectionUtils.isNotEmpty(lendFuseConfigs)) {
            lendFuseConfigBo = new LendFuseConfigBo();
            TLendFuseConfig tLendFuseConfig = lendFuseConfigs.get(0);
            modelMapper.map(tLendFuseConfig, lendFuseConfigBo);
            appendLendConfigBo(lendFuseConfigBo);
        }
        return lendFuseConfigBo;
    }

    @Override
    public List<LendFuseConfigLogBo> queryFuseConfigLog(LendFuseConfigReq lendFuseConfigReq) {
        TLendFuseLogExample tLendFuseLogExample = new TLendFuseLogExample();
        tLendFuseLogExample.createCriteria()
                .andAssetProductIdEqualTo(lendFuseConfigReq.getAssetProductId());
        List<TLendFuseLog> tLendFuseLogs =
                lendFuseLogMapper.selectByAssetProductId(lendFuseConfigReq.getAssetProductId(), 10);
        List<LendFuseConfigLogBo> logResults = Lists.newArrayList();
        for (TLendFuseLog tLendFuseLog : tLendFuseLogs) {
            LendFuseConfigLogBo lendFuseConfigLogBo = new LendFuseConfigLogBo();
            lendFuseConfigLogBo.setMessage(tLendFuseLog.getMessage());
            lendFuseConfigLogBo.setRecordTime(tLendFuseLog.getCreatedAt());
            lendFuseConfigLogBo.setOperateSource(tLendFuseLog.getOperateBy());
            logResults.add(lendFuseConfigLogBo);
        }
        return logResults;
    }

    /**
     * 是否在冷静期判断
     *
     * @param assetId
     * @return
     */
    public boolean isFreezePeriod(String assetId, String status) {
        TLendFuseLogExample example = new TLendFuseLogExample();
        example.createCriteria().andAssetProductIdEqualTo(assetId).andTypeEqualTo(LEConstants.LEND_CONFIG_BY_MOKA);
        example.setOrderByClause(" id desc");
        List<TLendFuseLog> lendFuseLogs = lendFuseLogMapper.selectByExample(example);

        if (CollectionUtils.isNotEmpty(lendFuseLogs)) {
            TLendFuseLog lendFuseLog = lendFuseLogs.get(0);

            TLendFuseConfigExample tLendFuseConfigExample = new TLendFuseConfigExample();
            tLendFuseConfigExample.createCriteria()
                    .andAssetProductIdEqualTo(assetId)
                    .andFuseStatusNotEqualTo(status);
            //与指令中心所传不一致的状态的结果
            List<TLendFuseConfig> lendFuseConfigs = lendFuseConfigMapper.selectByExample(tLendFuseConfigExample);
            if (CollectionUtils.isEmpty(lendFuseConfigs)) {
                return false;
            }
            TLendFuseConfig tLendFuseConfig = lendFuseConfigs.get(0);
            //熔断关闭的指令不判断冷静期
            //if(!LEConstants.LEND_HOLD_STATUS.equals(status)){
            //    return false;
            //}
            return new DateTime(lendFuseLog.getCreatedAt()).plusMinutes(tLendFuseConfig.getFreezeTime()).isAfter(new DateTime());
        }
        return false;
    }

    @Override
    public void fuseByAssetId(HoldAndFuseBaseReq baseReq) {
        Args.notNull(baseReq.getAssetId(), "assetId");
        Args.notNull(baseReq.getStatus(), "status");
        String assetId = baseReq.getAssetId();
        TLendFuseConfigExample tLendFuseConfigExample = new TLendFuseConfigExample();
        tLendFuseConfigExample.createCriteria()
                .andAssetProductIdEqualTo(assetId);
        if (isFreezePeriod(assetId, baseReq.getStatus())) {
            log.info("处于熔断冷静期_{}", assetId);
            return;
        }
        List<TLendFuseConfig> lendFuseConfigs = lendFuseConfigMapper.selectByExample(tLendFuseConfigExample);
        if (CollectionUtils.isNotEmpty(lendFuseConfigs)) {
            TLendFuseConfig lendFuseConfig = lendFuseConfigs.get(0);

            if (!baseReq.getStatus().equals(lendFuseConfig.getFuseStatus())) {
                String msg = LEConstants.LEND_HOLD_STATUS.equals(baseReq.getStatus()) ? COMMAND_CENTER_FUSE_MSG :
                        COMMAND_CENTER_FUSE_RESET_MSG;
                lendFuseConfig.setFuseStatus(baseReq.getStatus());
                lendFuseConfig.setUpdatedBy("指令中心FUSE");
                int res = lendFuseConfigMapper.updateByExampleSelective(lendFuseConfig, tLendFuseConfigExample);
                if (res == 1) {
                    TLendFuseLog tLendFuseLog = new TLendFuseLog();
                    tLendFuseLog.setAssetProductId(assetId);
                    tLendFuseLog.setMessage(msg);
                    tLendFuseLog.setOperateBy("指令中心FUSE");
                    tLendFuseLog.setType(LEConstants.LEND_CONFIG_BY_COMMAND);
                    lendFuseLogMapper.insertSelective(tLendFuseLog);
                    insertCommandCenterLog(msg + assetId);
                }

            }

        } else if (LEConstants.LEND_HOLD_STATUS.equals(baseReq.getStatus())) {
            LendFuseConfigReq lendFuseConfigReq = new LendFuseConfigReq();
            lendFuseConfigReq.setAssetProductId(assetId);
            lendFuseConfigReq.setFuseStatus(LEConstants.LEND_HOLD_STATUS);
            lendFuseConfigReq.setFuseType(LEConstants.LEND_CONFIG_BY_COMMAND);
            lendFuseConfigReq.setCreatedBy(LEConstants.LEND_CONFIG_BY_COMMAND);
            lendFuseConfigReq.setSource(LEConstants.LEND_CONFIG_BY_COMMAND);
            createFuseConfig(lendFuseConfigReq);
            insertCommandCenterLog("指令中心触发新增熔断" + assetId);
        }
    }

    @Override
    public boolean isAssetFuse(String assetId) {
        return iLendConfigCommonService.isInFuseReservePeriod(assetId);
    }

    private void insertCommandCenterLog(String assetId) {
        TLendCommandcenterLog tLendCommandcenterLog = new TLendCommandcenterLog();
        tLendCommandcenterLog.setAssetProductId(assetId);
        tLendCommandcenterLog.setType(LEConstants.LEND_FUSE_CONFIG_NAME);
        tLendCommandcenterLog.setRequestParam(assetId);
        tLendCommandcenterLogMapper.insertSelective(tLendCommandcenterLog);
    }
}
