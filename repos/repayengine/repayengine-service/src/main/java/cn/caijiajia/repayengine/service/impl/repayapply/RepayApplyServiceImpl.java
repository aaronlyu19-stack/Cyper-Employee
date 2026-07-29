package cn.caijiajia.repayengine.service.impl.repayapply;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.repository.dto.*;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyPayItemMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepayApplySlaveMapper;
import cn.caijiajia.repayengine.repository.slaver.dto.TRepayApplySlaver;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.HBaseQueryConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.hbase.HBaseService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.IRepayArchUserService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayArchUser;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyPayItem;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
import cn.caijiajia.repayengine.util.*;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 还款申请服务实现，提供还款申请记录查询、分页封装和明细补全能力。
 *
 * @author shehong
 * @date 2018/11/27
 */
@Slf4j
@Service
public class RepayApplyServiceImpl implements IRepayApplyService {

    @Autowired
    private TRepayApplyMapper tRepayApplyMapper;

    @Autowired
    private TRepayApplySlaveMapper tRepayApplySlaveMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private TRepayApplyPayItemMapper tRepayApplyPayItemMapper;

    @Autowired
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;

    @Autowired
    private IRepayArchUserService repayArchUserService;

    @Autowired
    private HBaseService hBaseService;

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public String saveNew(RepayApply repayApply, String operator) {
        Args.notNull(repayApply, "repayApply");
        Args.notNull(operator, "operator");
        TRepayApply record = new TRepayApply();
        String repayApplyNo = UUID.randomUUID().toString();
        modelMapper.map(repayApply, record);
        record.setCreateBy(operator);
        record.setUpdateBy(operator);
        record.setRepayApplyNo(repayApplyNo);
        record.setRepayLockSerial(repayApplyNo);
        record.setStatusDesc(repayApply.getRepayStatus().getCaption());
        tRepayApplyMapper.insertSelective(record);

        List<RepayApplyStagePlanItem> stagePlanItemList = repayApply.getStagePlanItemList();
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            List<TRepayApplyStagePlanItem> stagePlanItems = ConvertUtils.convert(stagePlanItemList,
                    new Converter<RepayApplyStagePlanItem, TRepayApplyStagePlanItem>() {
                        @Override
                        public TRepayApplyStagePlanItem convert(RepayApplyStagePlanItem source) {
                            TRepayApplyStagePlanItem target = new TRepayApplyStagePlanItem();
                            modelMapper.map(source, target);
                            target.setCreateBy(operator);
                            target.setUpdateBy(operator);
                            target.setRepayApplyNo(record.getRepayApplyNo());
                            target.setUid(repayApply.getUid());
                            return target;
                        }
                    });
            tRepayApplyStagePlanItemMapper.insertBatch(stagePlanItems);
        }
        List<RepayApplyPayItem> payItemList = repayApply.getPayItemList();
        if (payItemList != null && payItemList.size() > 0) {
            List<TRepayApplyPayItem> payItems =
                    ConvertUtils.convert(payItemList, new Converter<RepayApplyPayItem, TRepayApplyPayItem>() {
                        @Override
                        public TRepayApplyPayItem convert(RepayApplyPayItem source) {
                            TRepayApplyPayItem target = new TRepayApplyPayItem();
                            modelMapper.map(source, target);
                            target.setCreateBy(operator);
                            target.setUpdateBy(operator);
                            target.setRepayApplyNo(record.getRepayApplyNo());
                            return target;
                        }
                    });
            tRepayApplyPayItemMapper.insertBatch(payItems);
        }
        return record.getRepayApplyNo();
    }

    @Override
    public RepayApply getByRepayApplyNo(String repayApplyNo, boolean fetchItems) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRepayApply> tRepayApplies = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplies)) {
//            log.warn("还款申请编号为" + repayApplyNo + "的还款申请信息不存在");
            return null;
        }
        TRepayApply tRepayApply = tRepayApplies.get(0);
        RepayApply repayApply = convertRepayApply(tRepayApply);
        repayApply.setRepayStatus(RepayStatus.valueOf(tRepayApply.getRepayStatus()));
        if (fetchItems) {
            TRepayApplyPayItemExample payItemExample = new TRepayApplyPayItemExample();
            payItemExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
            List<TRepayApplyPayItem> tRepayApplyPayItems = tRepayApplyPayItemMapper.selectByExample(payItemExample);
            List<RepayApplyPayItem> payItems =
                    ConvertUtils.convertByMapper(tRepayApplyPayItems, RepayApplyPayItem.class, modelMapper);
            TRepayApplyStagePlanItemExample stagePlanItemExample = new TRepayApplyStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
            List<TRepayApplyStagePlanItem> tRepayApplyStagePlanItems =
                    tRepayApplyStagePlanItemMapper.selectByExample(stagePlanItemExample);
            List<RepayApplyStagePlanItem> stagePlanItems =
                    ConvertUtils.convertByMapper(tRepayApplyStagePlanItems, RepayApplyStagePlanItem.class, modelMapper);

            repayApply.setPayItemList(payItems);
            repayApply.setStagePlanItemList(stagePlanItems);
        }
        return repayApply;
    }

    @Override
    public PagingResult<RepayApplyVo> getByDef(QueryRepayApplyDef def) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.setOrderByClause("create_at DESC");
        TRepayApplyExample.Criteria criteria = example.createCriteria().andUidEqualTo(def.getUid());
        if(def.getLastId() != null && def.getLastId() > 0){
            criteria.andIdLessThan(def.getLastId());
        }
        if (def.getTimeStart() != null && def.getTimeEnd() != null) {
            criteria.andCreateAtBetween(def.getTimeStart(), def.getTimeEnd());
        }
        if(CollectionUtils.isNotEmpty(def.getRepayCategoryList())){
            criteria.andRepayTypeIn(RepayCategoryConverter.repayTypeStringList(def.getRepayCategoryList()));
        }else if (def.getRepayType() != null) {
            criteria.andRepayTypeIn(RepayCategoryConverter.repayTypeStringList(def.getRepayType()));
        }
        if (def.getRepayStatus() != null) {
            List<RepayStatus> repayStatusList = blearMatchStatus(def.getRepayStatus());
            criteria.andRepayStatusIn(repayStatusList.stream().map(RepayStatus::name).collect(Collectors.toList()));
        }else if (CollectionUtils.isNotEmpty(def.getRepayStatusList())) {//还款全链路新增条件
            criteria.andRepayStatusIn(def.getRepayStatusList().stream().map(RepayStatus::name).collect(Collectors.toList()));
        }
        //还款全链路新增条件
        if(CollectionUtils.isNotEmpty(def.getRepayWayList())){
            criteria.andRepayWayIn(def.getRepayWayList().stream().map(RepayWay::name).collect(Collectors.toList()));
        }

        if(CollectionUtils.isNotEmpty(def.getRequestSourceList())){
            criteria.andRequestSourceIn(def.getRequestSourceList());
        }
        if(CollectionUtils.isNotEmpty(def.getUnRequestSourceList())){
            criteria.andRequestSourceNotIn(def.getUnRequestSourceList());
        }
        if (StringUtils.isNotBlank(def.getStageOrderNo()) || CollectionUtils.isNotEmpty(def.getStageOrderNoList())) {
            List<String> repayApplyNoList = getRepayApplyNosByStageOrderNo(def);
            if (CollectionUtils.isNotEmpty(repayApplyNoList)) {
                criteria.andRepayApplyNoIn(repayApplyNoList);
            } else {
                criteria.andRepayApplyNoIsNull();
            }
        }
        PageInfo<TRepayApply> pageInfo = configs.getQueryFromSlaveSwitch() ?
                PageHelper.startPage(def.getPageNum(), def.getPageSize())
                .doSelectPageInfo(() -> tRepayApplySlaveMapper.selectByExample(example)) :
                PageHelper.startPage(def.getPageNum(), def.getPageSize())
                .doSelectPageInfo(() -> tRepayApplyMapper.selectByExample(example));

        PagingResult<TRepayApply> rawResult = RepayPagingUtils.convertToPagingResult(pageInfo);

        //查询Hbase
        List<TRepayApply> hbaseRepayApplyList = queryFromHBase(rawResult.getRecords(),def);
        if(CollectionUtils.isNotEmpty(hbaseRepayApplyList)){
            rawResult.getRecords().addAll(hbaseRepayApplyList);
            rawResult.setRecordCount(rawResult.getRecordCount() + hbaseRepayApplyList.size());
        }

        return PagingUtils.typedQueryResult(rawResult, repayApply -> {
            RepayApplyVo vo = modelMapper.map(repayApply, RepayApplyVo.class);
            vo.setRepayType(RepayCategoryConverter.repayType(repayApply.getRepayType()));
            vo.setRepayCategory(RepayCategoryConverter.repayCategory(repayApply.getRepayType()));
            vo.setExtInfoMap(ConvertUtils.convertExtInfo(repayApply.getExtField()));
            return vo;
        });
    }

    private List<TRepayApply> queryFromHBase(List<TRepayApply> repayApplyList, QueryRepayApplyDef def) {
        //已存在,不查询Hbase
        if(CollectionUtils.isNotEmpty(repayApplyList)){
            return Collections.emptyList();
        }
        HBaseQueryConfig hBaseQueryConfig = configs.getHBaseQueryConfig();
        //总开关未开启、未配置灰度配置，不查询Hbase
        if(!hBaseQueryConfig.getRepayApplySwitch() || MapUtils.isEmpty(hBaseQueryConfig.getRepayWayGrayUid())){
            return Collections.emptyList();
        }

        //按照repayWay灰度uid校验，未匹配则不查询Hbase
        if(CollectionUtils.isNotEmpty(def.getRepayWayList())){
            Map<String, List<String>> repayWayGrayUidMap = hBaseQueryConfig.getRepayWayGrayUid();
            AtomicBoolean repayWayFlag = new AtomicBoolean(false);
            def.getRepayWayList().forEach( repayWay -> {
                if(CollectionUtils.isNotEmpty(repayWayGrayUidMap.get(repayWay.name())) &&
                        repayWayGrayUidMap.get(repayWay.name()).stream().anyMatch(def.getUid()::startsWith)){
                    repayWayFlag.set(true);
                }
            });
            if(!repayWayFlag.get()){
                return Collections.emptyList();
            }
        }

        RepayArchUser repayArchUser = repayArchUserService.queryByUid(def.getUid());
        //该uid未归档
        if(repayArchUser == null){
            return Collections.emptyList();
        }
        log.info("触发查询Hbase,repayApply");
        List<TRepayApplySlaver> hbaseRecord = hBaseService.selectByMutilCondition(def,def.getPageSize());
        if(CollectionUtils.isNotEmpty(hbaseRecord)){
            return ConvertUtils.convertByMapper(hbaseRecord, TRepayApply.class, modelMapper);
        }
        return Collections.emptyList();
    }

    /**
     * 仅用于客服管理页面状态模糊匹配
     */
    private List<RepayStatus> blearMatchStatus(RepayStatus repayStatus) {
        if (repayStatus == RepayStatus.FAILURE) {
            return Lists.newArrayList(RepayStatus.FAILURE, RepayStatus.INIT_ABORT);
        }
        if (repayStatus == RepayStatus.SUCCESS) {
            return Lists.newArrayList(RepayStatus.SUCCESS, RepayStatus.PART_SUCCESS);
        }
        return EnumUtils
                .getEnumList(RepayStatus.class).stream().filter(item -> item != RepayStatus.FAILURE
                        && item != RepayStatus.INIT_ABORT && item != RepayStatus.SUCCESS && item != RepayStatus.PART_SUCCESS)
                .collect(Collectors.toList());
    }

    /**
     * 仅用于客服管理页面状态模糊匹配
     */
    private List<String> getRepayApplyNosByStageOrderNo(QueryRepayApplyDef def) {
        List<String> orderNoList = Lists.newArrayList();
        if(StringUtils.isNotBlank(def.getStageOrderNo())){
            orderNoList.add(def.getStageOrderNo());
        } else {
            orderNoList.addAll(def.getStageOrderNoList());
        }
        TRepayApplyStagePlanItemExample example = new TRepayApplyStagePlanItemExample();
        TRepayApplyStagePlanItemExample.Criteria criteria =
                example.createCriteria().andStageOrderNoIn(orderNoList);
        if (def.getTimeStart() != null) {
            criteria.andCreateAtGreaterThanOrEqualTo(def.getTimeStart());
        }
        if (def.getTimeEnd() != null) {
            criteria.andCreateAtLessThanOrEqualTo(def.getTimeEnd());
        }
        return tRepayApplyStagePlanItemMapper.selectByExample(example).stream()
                .map(TRepayApplyStagePlanItem::getRepayApplyNo).distinct().collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateStatus(String repayApplyNo, RepayStatus status, String statusDesc, String operator) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(status, "status");
        Integer edition = getTRepayApplyOnlyEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayStatus(status.toString());
        tRepayApply.setStatusDesc(StringUtils.left(statusDesc, 128));
        tRepayApply.setUpdateBy(operator);
        tRepayApply.setEdtion(edition);
        if (tRepayApply.getStatusDesc() == null && tRepayApply.getRepayStatus() != null) {
            tRepayApply.setStatusDesc(status.getCaption());
        }
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }

    @Override
    @SuppressWarnings("Duplicates")
    public boolean initAbort(String repayApplyNo, String message) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRepayApply tRepayApplySource = getTRepayApplyWithEdition(repayApplyNo);
        if (!RepayStatus.INIT.name().equals(tRepayApplySource.getRepayStatus())) {
            return false;
        }
        Integer edition = tRepayApplySource.getEdtion();
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayStatus(RepayStatus.INIT_ABORT.name());
        String statusDesc =
                new StringBuilder(RepayStatus.INIT_ABORT.getCaption()).append("-").append(message).toString();
        tRepayApply.setStatusDesc(statusDesc.substring(0, statusDesc.length() > 128 ? 128 : statusDesc.length()));
        tRepayApply.setUpdateBy(CommonConst.REPAY_ENGINE);
        tRepayApply.setEdtion(edition);
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        return count > 0;
    }

    @Override
    @SuppressWarnings("Duplicates")
    public boolean initAbortByBizSerial(String bizSerial, String message) {
        Args.notNull(bizSerial, "repayApplyNo");
        TRepayApply tRepayApplySource = getTRepayApplyWithBizSerialEdition(bizSerial);
        if (ObjectUtils.isEmpty(tRepayApplySource)
                || (!RepayStatus.INIT.name().equals(tRepayApplySource.getRepayStatus()) && !RepayStatus.PROCESSING.name().equals(tRepayApplySource.getRepayStatus()))) {
            return false;
        }
        Integer edition = tRepayApplySource.getEdtion();
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayStatus(RepayStatus.INIT_ABORT.name());
        String statusDesc = new StringBuilder(RepayStatus.INIT_ABORT.getCaption()).append(message).toString();
        tRepayApply.setStatusDesc(statusDesc.substring(0, statusDesc.length() > 128 ? 128 : statusDesc.length()));
        tRepayApply.setUpdateBy(CommonConst.REPAY_ENGINE);
        tRepayApply.setEdtion(edition);
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);

        return count > 0;
    }

    @Override
    public RepayApply getByBizSerial(String bizSerial, boolean fetchItems) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TRepayApply> tRepayApplies = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplies)) {
            return null;
        }
        TRepayApply tRepayApply = tRepayApplies.get(0);
        RepayApply repayApply = convertRepayApply(tRepayApply);
        if (fetchItems) {
            TRepayApplyPayItemExample payItemExample = new TRepayApplyPayItemExample();
            payItemExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
            List<TRepayApplyPayItem> tRepayApplyPayItems = tRepayApplyPayItemMapper.selectByExample(payItemExample);
            List<RepayApplyPayItem> payItems =
                    ConvertUtils.convertByMapper(tRepayApplyPayItems, RepayApplyPayItem.class, modelMapper);
            TRepayApplyStagePlanItemExample stagePlanItemExample = new TRepayApplyStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
            List<TRepayApplyStagePlanItem> tRepayApplyStagePlanItems =
                    tRepayApplyStagePlanItemMapper.selectByExample(stagePlanItemExample);
            List<RepayApplyStagePlanItem> stagePlanItems =
                    ConvertUtils.convertByMapper(tRepayApplyStagePlanItems, RepayApplyStagePlanItem.class, modelMapper);
            repayApply.setPayItemList(payItems);
            repayApply.setStagePlanItemList(stagePlanItems);
        }
        return repayApply;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateRepayLockSerial(String repayApplyNo, String repayLockSerial) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(repayLockSerial, "repayLockSerial");
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayLockSerial(repayLockSerial);
        tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);

    }

    @Override
    public void updateAmountAndStatus(String repayApplyNo, Integer repayAmount,Integer successAmount, Integer failureAmount,
        RepayStatus status) throws CjjServerException {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRepayApply sourceRepayApply = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo)
        .andEdtionEqualTo(sourceRepayApply.getEdtion());
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepaySuccessAmount(sourceRepayApply.getRepaySuccessAmount() + successAmount);
        tRepayApply.setRepayFailureAmount(Math.max(IntegerUtil.subtract(tRepayApply.getRepaySuccessAmount(),repayAmount),0));
        if(RepayStatus.isPartSuccess(status) && sourceRepayApply.getRepayAmount().equals(tRepayApply.getRepaySuccessAmount())){
            tRepayApply.setRepayStatus(RepayStatus.SUCCESS.name());
            tRepayApply.setStatusDesc(RepayStatus.SUCCESS.getCaption());
        }else{
            tRepayApply.setRepayStatus(status == null ? null : status.name());
            tRepayApply.setStatusDesc(status == null ? null : status.getCaption());
        }
        tRepayApply.setUpdateBy(CommonConst.REPAY_ENGINE);
        tRepayApply.setEdtion(sourceRepayApply.getEdtion());
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }

    @Override
    public void updateForPreRepay(String repayApplyNo, Integer desiredAmount) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(desiredAmount, "desiredAmount");
        Integer edition = getTRepayApplyOnlyEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayAmount(desiredAmount);
        tRepayApply.setRepayStatus(RepayStatus.PRE_LOCK.name());
        tRepayApply.setStatusDesc(RepayStatus.PRE_LOCK.getCaption());
        tRepayApply.setUpdateBy(CommonConst.REPAY_ENGINE);
        tRepayApply.setEdtion(edition);
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }

    @Override
    public boolean addExtInfoKV(String repayApplyNo, String key, String value) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(key, "key");
        TRepayApply repayApply = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        // 更新扩展域名

        HashMap<String, Object> extInfoMap = new HashMap<>();
        if (StringUtils.isNotEmpty(repayApply.getExtField())) {
            JSONObject jsonObject = JSONObject.parseObject(repayApply.getExtField());
            extInfoMap.putAll(jsonObject);
        }
        extInfoMap.put(key, value);
        repayApply.setExtField(MapUtils.isEmpty(extInfoMap) ? null : JSON.toJSONString(extInfoMap));
        return tRepayApplyMapper.updateByExampleSelective(repayApply, example) == 0;

    }

    @Override
    public boolean addRepayDeductedAmountToExtInfo(String repayApplyNo, String key, int value) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(key, "key");
        TRepayApply repayApply = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);

        Map<String, Object> extInfoMap = new HashMap<>();
        if (StringUtils.isNotEmpty(repayApply.getExtField())) {
            JSONObject jsonObject = JSON.parseObject(repayApply.getExtField());
            extInfoMap.putAll(jsonObject);
        }

        value += Integer.parseInt(extInfoMap.getOrDefault(key, 0).toString());
        extInfoMap.put(key, value);
        repayApply.setExtField(JSON.toJSONString(extInfoMap));
        return tRepayApplyMapper.updateByExampleSelective(repayApply, example) == 0;
    }

    @Override
    public String mappingRepayResultDesc(String repayDesc) {
        if (StringUtil.isEmpty(repayDesc)) {
            return repayDesc;
        }
        try {
            Map map = JSON.parseObject(repayDesc);
            StringBuilder msgBuilder = new StringBuilder();
            return msgBuilder.append(map.get("message")).append("-").append(map.get("code")).append("-")
                    .append(map.get("requestId")).append("-").append(map.get("httpOutUrl")).toString();
        } catch (Exception e) {
            //
        }
        // 截取掉Bizflow通用输出前缀
        for (Map.Entry<String, String> kv : configs.getRepayDescMappingConfig().entrySet()) {
            repayDesc = repayDesc.replace(kv.getKey(), kv.getValue());
        }
        return repayDesc;
    }

    private void checkUpdateResult(String repayApplyNo, int count) {
        if (count < 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR,
                    "repayApplyNo：" + repayApplyNo);
        }
    }

    private TRepayApply getTRepayApplyWithEdition(String repayApplyNo) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRepayApply> tRepayApplyList = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplyList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_NOT_FOUND,
                    "repayApplyNo：" + repayApplyNo);
        }
        return tRepayApplyList.get(0);
    }

    private TRepayApply getTRepayApplyWithBizSerialEdition(String bizSerial) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TRepayApply> tRepayApplyList = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplyList)) {
            return null;
        }
        return tRepayApplyList.get(0);
    }

    private Integer getTRepayApplyOnlyEdition(String repayApplyNo) {
        TRepayApply tRepayApply = getTRepayApplyWithEdition(repayApplyNo);
        return tRepayApply.getEdtion();
    }

    private RepayApply convertRepayApply(TRepayApply tRepayApply) {
        RepayApply repayApply = new RepayApply();
        modelMapper.map(tRepayApply, repayApply);
        repayApply.setRepayType(RepayCategoryConverter.repayType(tRepayApply.getRepayType()));
        return repayApply;
    }


    @Override
    public void updateRepayApplyAmountAndStatus(String repayApplyNo, Integer repayAmount,Integer successAmount,
                                      RepayStatus status) throws CjjServerException {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRepayApply sourceRepayApply = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo)
                .andEdtionEqualTo(sourceRepayApply.getEdtion());
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepaySuccessAmount(successAmount);
        tRepayApply.setRepayFailureAmount(IntegerUtil.subtract(tRepayApply.getRepaySuccessAmount(),repayAmount));
        if(RepayStatus.isPartSuccess(status) && sourceRepayApply.getRepayAmount().equals(tRepayApply.getRepaySuccessAmount())){
            tRepayApply.setRepayStatus(RepayStatus.SUCCESS.name());
            tRepayApply.setStatusDesc(RepayStatus.SUCCESS.getCaption());
        }else{
            tRepayApply.setRepayStatus(status == null ? null : status.name());
            tRepayApply.setStatusDesc(status == null ? null : status.getCaption());
        }
        tRepayApply.setUpdateBy(CommonConst.REPAY_ENGINE);
        tRepayApply.setEdtion(sourceRepayApply.getEdtion());
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }

    @Override
    public void addExtInfoReduceAmount(String repayApplyNo, String key, Integer reduceAmount) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(key, "key");
        TRepayApply repayApply = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo)
                .andEdtionEqualTo(repayApply.getEdtion());
        // 更新扩展域名

        HashMap<String, Object> extInfoMap = new HashMap<>();
        if (StringUtils.isNotEmpty(repayApply.getExtField())) {
            JSONObject jsonObject = JSONObject.parseObject(repayApply.getExtField());
            extInfoMap.putAll(jsonObject);
        }
        TRepayApply tRepayApply = new TRepayApply();
        extInfoMap.put(key, reduceAmount);
        tRepayApply.setExtField(MapUtils.isEmpty(extInfoMap) ? null : JSON.toJSONString(extInfoMap));
        tRepayApply.setEdtion(repayApply.getEdtion());
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }

    @Override
    public TRepayApplyPayItem getRepayApplyPayItem(String repayApplyNo, String payType) {
        TRepayApplyPayItemExample example = new TRepayApplyPayItemExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo)
                .andPayTypeEqualTo(payType);
        List<TRepayApplyPayItem> repayApplyPayItemList = tRepayApplyPayItemMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(repayApplyPayItemList)) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR);
        }
        return repayApplyPayItemList.get(0);
    }

    /**
     * 特殊场景异常数据自动修复
     */
    @Override
    public void dealRepayExceptionData(Integer withinHour, Integer withoutHour, List<String> repayStatusList, Integer size) {
        String startDateTime = DateUtil.toLongDateString(DateUtil.addHours(DateUtil.toDate(LocalDateTime.now()), -withinHour));
        String endDateTime = DateUtil.toLongDateString(DateUtil.addHours(DateUtil.toDate(LocalDateTime.now()), -withoutHour));
        List<TRepayApply> repayApplyList = tRepayApplySlaveMapper.selectForDataFix(startDateTime, endDateTime, repayStatusList,size);
        if(CollectionUtils.isEmpty(repayApplyList)){
            return;
        }
        repayApplyList.forEach( repayApply -> {
            BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
            bfFlowInfoExample.createCriteria().andBizSerialEqualTo(repayApply.getBizSerial())
                    .andBizKeyEqualTo(buildBizKey(repayApply.getRepayType(),repayApply.getExtField()));
            List<BfFlowInfo> bfFlowInfo = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
            if(CollectionUtils.isEmpty(bfFlowInfo)){
                updAndUnLock(repayApply);
            }
        });
    }


    /**
     * 获取指定流程key
     */
    private String buildBizKey(String repayType, String extField) {
        if(RepayCategory.BILL.name().equals(repayType)){
            return BizFlowConstants.BIZFLOW_BIZ_KEY_ENJOYPAY_V4_0_0_HANDLE;
        }
        if(StringUtils.isBlank(extField)){
            return BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_HANDLE;
        }
        Map<String, String> extInfoMap = ConvertUtils.convertExtInfo(extField);
        if(MapUtils.isEmpty(extInfoMap) || StringUtils.isBlank(extInfoMap.get(Constant.ASSET_TYPE))){
            return BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_HANDLE;
        }
        String assetType = extInfoMap.get(Constant.ASSET_TYPE);
        if(Constant.HEAVY_ASSET.equals(assetType)){
            if(!CommonConst.FLAG_Y.equals(extInfoMap.get(CommonConst.FREE_REPAY))){
                return BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_HANDLE;
            }
            return configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V4_0_0_HANDLE);
        }
        return configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_LIGHT_V3_1_0_HANDLE);
    }

    /**
     * 更新数据并解锁
     */
    private void updAndUnLock(TRepayApply repayApply) {
        try {
            TRepayApplyExample example = new TRepayApplyExample();
            example.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
            TRepayApply updRepayApply = new TRepayApply();
            updRepayApply.setRepayStatus(RepayStatus.INIT_ABORT.name());
            updRepayApply.setStatusDesc(RepayStatus.INIT_ABORT.getCaption() + "(自动)");
            tRepayApplyMapper.updateByExampleSelective(updRepayApply,example);
            loanCoreRepayService.cancelRepayPlans(repayApply.getRepayApplyNo());
        } catch (Exception e){
            log.warn(e.getMessage());
        }
    }


}
