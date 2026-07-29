package cn.caijiajia.repayengine.service.impl.deductbill;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.repository.dto.TDeductBillExample;
import cn.caijiajia.repayengine.repository.mapper.TDeductBillMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TDeductBillSlaveMapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.HBaseQueryConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.hbase.HBaseService;
import cn.caijiajia.repayengine.service.hbase.table.RepayArchInfo;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RepayPagingUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 扣款单服务实现，提供扣款记录查询、分页封装和明细补全能力。
 *
 * @author shehong
 * @date 2018/11/30
 */
@Slf4j
@Service
public class DeductBillServiceImpl implements IDeductBillService {

    @Autowired(required = false)
    private TDeductBillMapper deductBillMapper;

    @Autowired
    private TDeductBillSlaveMapper deductBillSlaveMapper;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private HBaseService hBaseService;

    @Autowired
    private Configs configs;

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public String saveNew(DeductBill deductBill, String operator) {
        Args.notNull(deductBill, "deductBill");
        Args.notNull(operator, "operator");
        TDeductBill tDeductBill = buildTDeductBill(deductBill, operator);
        deductBillMapper.insertSelective(tDeductBill);
        return tDeductBill.getDeductBillNo();
    }

    @Override
    public DeductBill getByDeductBillNo(String deductBillNo) {
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tDeductBills)) {
            return null;
        }
        TDeductBill tDeductBill = tDeductBills.get(0);
        DeductBill deductBill = new DeductBill();
        modelMapper.map(tDeductBill, deductBill);
        deductBill.setExtInfo(JSON.parseObject(tDeductBill.getExtInfo(), DeductBillExtInfo.class));
        return deductBill;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateStatus(String deductBillNo, DeductStatus status, String deductDesc, String operator) throws CjjServerException {
        Args.notNull(deductBillNo, "deductBillNo");
        Args.notNull(status, "status");
        if (deductDesc == null) {
            deductDesc = status.getCaption();
        }
        Integer edition = getTDeductBillOnlyEdition(deductBillNo);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(status.toString());
        record.setDeductDesc(StringUtils.left(deductDesc, 128));
        record.setUpdateBy(operator);
        record.setEdtion(edition);
        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }

    @Override
    public void updateExtInfo(String repayApplyNo, String deductBillNo, DeductBillExtInfo extInfo, String operator) throws CjjServerException {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(deductBillNo, "deductBillNo");
        Args.notNull(extInfo, "extInfo");
        Args.notNull(operator, "operator");
        Integer edition = getTDeductBillOnlyEdition(deductBillNo);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo).andRepayApplyNoEqualTo(repayApplyNo);
        TDeductBill record = new TDeductBill();
        record.setExtInfo(JSONObject.toJSONString(extInfo));
        record.setUpdateBy(operator);
        record.setEdtion(edition);
        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateStatusAndExtInfo(String deductBillNo, DeductStatus status, DeductBillExtInfo extInfo, String operator) throws CjjServerException {
        Args.notNull(deductBillNo, "deductBillNo");
        Args.notNull(status, "status");
        Integer edition = getTDeductBillOnlyEdition(deductBillNo);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(status.toString());
        record.setDeductDesc(StringUtils.left(status.getCaption(), 128));
        record.setEdtion(edition);
        record.setUpdateBy(operator);

        if (DeductStatus.DEDUCTING == status) {
            if (extInfo == null) {
                extInfo = new DeductBillExtInfo();
            }
            extInfo.setDeductStartedAt(ObjectUtils.defaultIfNull(extInfo.getDeductStartedAt(), LocalDateTime.now()));
            record.setExtInfo(JSONObject.toJSONString(extInfo));
        }

        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }

    /**
     * 扣款单扣款失败时补扣，扣款单持久化
     *
     * @param sourceDeductBillNo   原始扣款失败的扣款单，进行废弃处理
     * @param targetDeductBillList 新生成的扣款单，持久化处理
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveDeductBillForBk(String sourceDeductBillNo, List<DeductBill> targetDeductBillList) {
        batchSaveDeductBill(targetDeductBillList, CommonConst.REPAY_ENGINE);
    }

    /**
     * 保存兜底扣款单
     * 同时已合并的扣款单置为废弃
     * @param deductBill 兜底扣款单
     * @param abortDeductBillList 已合并扣款单
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveMegerDeductBillForBk(DeductBill deductBill, List<DeductBill> abortDeductBillList) {

        TDeductBill tDeductBill = buildTDeductBill(deductBill, CommonConst.REPAY_ENGINE);
        deductBillMapper.insertSelective(tDeductBill);

        abortDeductBillList.forEach(deductBill1 -> {
            TDeductBillExample example = new TDeductBillExample();
            example.createCriteria().andDeductBillNoEqualTo(deductBill1.getDeductBillNo());
            TDeductBill updDeductBill = new TDeductBill();
            updDeductBill.setDeductStatus(DeductStatus.ABORTED.name());
            updDeductBill.setDeductDesc(DeductStatus.ABORTED.getCaption());
            deductBillMapper.updateByExampleSelective(updDeductBill, example);
        });
    }

    private void checkUpdateResult(String deductBillNo, int count) {
        if (count < 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, "deductBillNo：" + deductBillNo);
        }
    }

    private TDeductBill getTDeductBillWithEdition(String deductBillNo) {
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tDeductBills)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_NOT_FOUND, "deductBillNo：" + deductBillNo);
        }
        return tDeductBills.get(0);
    }

    private Integer getTDeductBillOnlyEdition(String deductBillNo) {
        TDeductBill tDeductBill = getTDeductBillWithEdition(deductBillNo);
        return tDeductBill.getEdtion();
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveNew(List<DeductBill> deductBillList, String operator) {
        Args.notNull(operator, "operator");
        Args.notEmpty(deductBillList, "deductBillList");
        //调整扣款顺序
        List<DeductBill> sortedDeductBills = adjustDeductBillSeqNo(deductBillList);
        List<TDeductBill> deductBills = ConvertUtils.convert(sortedDeductBills, source -> buildTDeductBill(source, operator));
        checkDeductBillSerialRepeat(deductBills);
        deductBillMapper.insertBatch(deductBills);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveDeductBill(List<DeductBill> deductBillList, String operator) {
        Args.notNull(operator, "operator");
        Args.notEmpty(deductBillList, "deductBillList");
        //调整扣款顺序
        List<TDeductBill> deductBills = ConvertUtils.convert(deductBillList, source -> buildTDeductBill(source, operator));
        checkDeductBillSerialRepeat(deductBills);
        deductBillMapper.insertBatch(deductBills);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSave(List<BaseDeductBill> deductBillList) {
        Args.notEmpty(deductBillList, "deductBillList");
        List<TDeductBill> deductBills = ConvertUtils.convert(deductBillList, source -> buildTDeductBill(source));
        checkDeductBillSerialRepeat(deductBills);
        deductBillMapper.insertBatch(deductBills);
    }

    /**
     * 根据扣款单号列表查询
     * @param deductBillNoList 扣款单列表
     * @return 扣款单列表
     */
    @Override
    public List<DeductBill> getByDeductBillNoList(List<String> deductBillNoList) {
        Args.notEmpty(deductBillNoList, "deductBillNoList");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoIn(deductBillNoList);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        return buildFromDb(tDeductBills);
    }


    private List<DeductBill> adjustDeductBillSeqNo(List<DeductBill> deductBillList) {
        List<DeductBill> retDeductBillList = Lists.newArrayList();
        //TODO 冗余代码，后可以删除，兼容需要，暂时保留
        Map<String, List<DeductBill>> deductBillListMap = deductBillList.stream().collect(Collectors.groupingBy(DeductBill::getRepaymentBillNo));
        deductBillListMap.forEach((k, deductBillListItem) -> {
            AtomicInteger deductSeqNo = new AtomicInteger(1);
            List<DeductBill> sortedDeductBills =
                    deductBillListItem.stream().sorted((o1, o2) -> {
                        return o1.getRepaymentBillNo().compareTo(o2.getRepaymentBillNo()) != 0 ?
                                o1.getRepaymentBillNo().compareTo(o2.getRepaymentBillNo()) :
                                o1.getDeductSeqNo().compareTo(o2.getDeductSeqNo());
                    }).collect(Collectors.toList());
            //依次更新扣款单需要，对于同一次还款申请的多个扣款单，具有相同序号的扣款单序号调整
            sortedDeductBills.forEach(deductBill -> deductBill.setDeductSeqNo(deductSeqNo.getAndAdd(1)));
            retDeductBillList.addAll(sortedDeductBills);
        });
        return retDeductBillList;
    }

    /**
     * 检查DeductBill的流水号是否重复
     */
    private void checkDeductBillSerialRepeat(List<TDeductBill> deductBills) {
        Collection<List<TDeductBill>> tDeductBillRepeatIncomeSerialNo = deductBills.stream().collect(Collectors.groupingBy(TDeductBill::getIncomeSerialNo)).values().stream().filter(list -> list.size() > 1).collect(Collectors.toList());
        Collection<List<TDeductBill>> tDeductBillRepeatDeductBillNo = deductBills.stream().collect(Collectors.groupingBy(TDeductBill::getDeductBillNo)).values().stream().filter(list -> list.size() > 1).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(tDeductBillRepeatIncomeSerialNo)) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT, JSON.toJSONString(tDeductBillRepeatIncomeSerialNo));
        }
        if (CollectionUtils.isNotEmpty(tDeductBillRepeatDeductBillNo)) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT, JSON.toJSONString(tDeductBillRepeatDeductBillNo));
        }
    }

    private TDeductBill buildTDeductBill(DeductBill source, String operator) {
        TDeductBill target = new TDeductBill();
        modelMapper.map(source, target);
        String incomeSerial = UUID.randomUUID().toString();
        target.setCreateBy(operator);
        target.setUpdateBy(operator);
        target.setDeductBillNo(TradeUtils.nvl(source.getDeductBillNo(), incomeSerial));
        target.setIncomeSerialNo(TradeUtils.nvl(source.getIncomeSerialNo(), incomeSerial));
        target.setExtInfo(JSON.toJSONString(source.fetchExtInfo()));
        if (source.getDeductStatus() != null && source.getDeductDesc() == null) {
            target.setDeductDesc(source.getDeductStatus().getCaption());
        }
        return target;
    }

    private TDeductBill buildTDeductBill(BaseDeductBill deductBill) {
        TDeductBill target = new TDeductBill();
        modelMapper.map(deductBill, target);
        String incomeSerial = UUID.randomUUID().toString();
        target.setCreateBy(deductBill.getOperator());
        target.setUpdateBy(deductBill.getOperator());
        target.setPayInstrumentNo(deductBill.getPayToolItem().getPayInstrumentNo());
        target.setDeductBillNo(TradeUtils.nvl(deductBill.getDeductBillNo(), incomeSerial));
        target.setIncomeSerialNo(TradeUtils.nvl(deductBill.getIncomeSerialNo(), incomeSerial));
        target.setExtInfo(JSON.toJSONString(deductBill.fetchExtInfo()));
        if (deductBill.getDeductStatus() != null) {
            target.setDeductDesc(deductBill.getDeductStatus().getCaption());
        }
        return target;
    }

    @Override
    public List<DeductBill> getByRepayApplyNo(String repayApplyNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        return buildFromDb(tDeductBills);
    }

    @Override
    public List<DeductBill> getByRepaymentBillNo(String repaymentBillNo) {
        Args.notNull(repaymentBillNo, "repaymentBillNo");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        return buildFromDb(tDeductBills);
    }

    @Override
    @Deprecated
    public List<BaseDeductBill> getDeductBillList(String repayApplyNo, String repaymentBillNo) {
        TDeductBillExample example = new TDeductBillExample();
        TDeductBillExample.Criteria criteria = example.createCriteria();
        if (!StringUtils.isEmpty(repayApplyNo)) {
            criteria.andRepayApplyNoEqualTo(repayApplyNo);
        }
        if (!StringUtils.isEmpty(repaymentBillNo)) {
            criteria.andRepaymentBillNoEqualTo(repaymentBillNo);
        }
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        return tDeductBills.stream().map(tDeductBill -> {
            BaseDeductBill deductBill = new BaseDeductBill();
            modelMapper.map(tDeductBill, deductBill);
            PayToolItem payToolItem = new PayToolItem();
            payToolItem.setPayInstrumentNo(tDeductBill.getPayInstrumentNo());
            payToolItem.setPayType(PayType.valueOf(tDeductBill.getPayType()));
            if (StringUtils.isNotEmpty(tDeductBill.getAssetBank())) {
                deductBill.setAssetBank(BankEnum.valueOf(tDeductBill.getAssetBank()));
            }
            deductBill.setPayToolItem(payToolItem);
            deductBill.setDeductBillExtInfo(JSON.parseObject(tDeductBill.getExtInfo(), DeductBillExtInfo.class));
            return deductBill;
        }).collect(Collectors.toList());
    }


    @Override
    public BaseDeductBill getDeductBillByDeductBillNo(String deductBillNo) {
        Args.notNull(deductBillNo, "deductBillNo");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        List<BaseDeductBill> deductBillList =
                tDeductBills.stream().map(tDeductBill -> {
                    BaseDeductBill deductBill = new BaseDeductBill();
                    modelMapper.map(tDeductBill, deductBill);
                    PayToolItem payToolItem = new PayToolItem();
                    payToolItem.setPayType(PayType.valueOf(tDeductBill.getPayType()));
                    payToolItem.setPayInstrumentNo(tDeductBill.getPayInstrumentNo());
                    deductBill.setPayToolItem(payToolItem);
                    deductBill.setDeductBillExtInfo(JSON.parseObject(tDeductBill.getExtInfo(),
                            DeductBillExtInfo.class));
                    return deductBill;
                }).collect(Collectors.toList());
        if (!ObjectUtils.allNotNull(deductBillList)) {
            return null;
        }
        return deductBillList.get(0);
    }

    @Override
    public BaseDeductBill getDeductBillByDeductBillId(Long deductBillId) {
        TDeductBill tDeductBill = deductBillMapper.selectByPrimaryKey(deductBillId);
        BaseDeductBill deductBill = new BaseDeductBill();
        modelMapper.map(tDeductBill, deductBill);
        PayToolItem payToolItem = new PayToolItem();
        payToolItem.setPayType(PayType.valueOf(tDeductBill.getPayType()));
        payToolItem.setPayInstrumentNo(tDeductBill.getPayInstrumentNo());
        deductBill.setPayToolItem(payToolItem);
        deductBill.setDeductBillExtInfo(JSON.parseObject(tDeductBill.getExtInfo(), DeductBillExtInfo.class));
        return deductBill;
    }

    @Override
    public void updateSuccessAmountAndStatusAndExtInfo(String deductBillNo, Integer desuctAmount, Integer successAmount, DeductStatus deductStatus, DeductBillExtInfo extInfoSource) {
        TDeductBill tDeductBillWithEdition = getTDeductBillWithEdition(deductBillNo);
        DeductBillExtInfo extInfoTarget = consumeExtInfo(extInfoSource, tDeductBillWithEdition);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(deductStatus == null ? null : deductStatus.name());
        record.setDeductDesc(deductStatus == null ? null : deductStatus.getCaption());
        record.setUpdateBy(CommonConst.REPAY_ENGINE);
        record.setRealDeductAmount(successAmount);
        record.setDeductAmount(desuctAmount);
        if (deductStatus.isReconFinished()) {
            extInfoTarget.setRecordStartedAt(ObjectUtils.defaultIfNull(extInfoTarget.getRecordStartedAt(), LocalDateTime.now()));
        }
        //2022年08月01日10:21:00新增逻辑，渠道方返回实际扣款卡号则以渠道方卡号为准。
        if(StringUtils.isNotBlank(extInfoSource.getRepayCardNo())){
            record.setPayInstrumentNo(extInfoSource.getRepayCardNo());
        }
        record.setExtInfo(JSON.toJSONString(extInfoTarget));
        record.setEdtion(tDeductBillWithEdition.getEdtion());

        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }


    @Override
    public void updateFailureAmountAndStatusAndExtInfo(String deductBillNo, DeductStatus deductStatus, DeductBillExtInfo extInfoSource) {
        TDeductBill tDeductBillWithEdition = getTDeductBillWithEdition(deductBillNo);
        DeductBillExtInfo extInfoTarget = consumeExtInfo(extInfoSource, tDeductBillWithEdition);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(deductStatus == null ? null : deductStatus.name());
        record.setDeductDesc(deductStatus == null ? null : deductStatus.getCaption());
        record.setUpdateBy(CommonConst.REPAY_ENGINE);
        if (deductStatus.isReconFinished()) {
            extInfoTarget.setRecordStartedAt(ObjectUtils.defaultIfNull(extInfoTarget.getRecordStartedAt(), LocalDateTime.now()));
        }
        record.setExtInfo(JSON.toJSONString(extInfoTarget));
        record.setEdtion(tDeductBillWithEdition.getEdtion());
        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }

    @Override
    public PagingResult<DeductBillVo> getByDef(QueryDeductBillDef def) {
        TDeductBillExample example = new TDeductBillExample();
        example.setOrderByClause("create_at DESC");
        TDeductBillExample.Criteria criteria = example.createCriteria().andRepayApplyNoEqualTo(def.getRepayApplyNo());
        if (StringUtils.isNotBlank(def.getUid())) {
            criteria.andUidEqualTo(def.getUid());
        }
        if (def.getTimeStart() != null && def.getTimeEnd() != null) {
            criteria.andCreateAtBetween(def.getTimeStart(), def.getTimeEnd());
        }
        PageInfo<TDeductBill> pageInfo = configs.getQueryFromSlaveSwitch() ?
                PageHelper.startPage(def.getPageNum(), def.getPageSize())
                .doSelectPageInfo(() -> deductBillSlaveMapper.selectByExample(example)) :
                PageHelper.startPage(def.getPageNum(), def.getPageSize())
                        .doSelectPageInfo(() -> deductBillMapper.selectByExample(example));
        PagingResult<TDeductBill> rawResult = RepayPagingUtils.convertToPagingResult(pageInfo);

        //查询hbase
        List<TDeductBill> hbaseDeductBillList = queryFromHBase(rawResult.getRecords(),def.getRepayApplyNo());
        if(CollectionUtils.isNotEmpty(hbaseDeductBillList)){
            rawResult.getRecords().addAll(hbaseDeductBillList);
            rawResult.setRecordCount(rawResult.getRecordCount() + hbaseDeductBillList.size());
        }


        PagingResult<DeductBillVo> deductBillVoPagingResult = PagingUtils.typedQueryResult(rawResult, deductBill -> {
            DeductBillVo deductBillVo = modelMapper.map(deductBill, DeductBillVo.class);
            DeductBillExtInfo target = JSON.parseObject(deductBill.getExtInfo(), DeductBillExtInfo.class);
            if (target != null) {
                deductBillVo.setRepayChannel(target.getRepayChannel());
                deductBillVo.setRawMsg(target.getMessage());
                deductBillVo.setRepayDetailList(target.getRepayDetailList());
                deductBillVo.setStandardCode(target.getStandardCode());
                deductBillVo.setStandardMessage(target.getStandardMessage());
                deductBillVo.setAssetType(ObjectUtils.defaultIfNull(target.getLightAsset(),Boolean.FALSE) ? Constant.LIGHT_ASSET : Constant.HEAVY_ASSET);
                deductBillVo.setMerchId(target.getMerchId());
                deductBillVo.setMerchSerial(target.getMerchSerial());
            }
            return deductBillVo;
        });
        if(CollectionUtils.isNotEmpty(deductBillVoPagingResult.getRecords())){
            List<DeductBillVo> successDeductBillList = deductBillVoPagingResult.getRecords().stream().filter
                    (deductBillVo -> DeductStatus.RECORD_SUCCESS == deductBillVo.getDeductStatus()
                     && CollectionUtils.isEmpty(deductBillVo.getRepayDetailList())
                     && Constant.HEAVY_ASSET.equals(deductBillVo.getAssetType())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(successDeductBillList)){
                Map<String, List<DeductBillVo>> deductBillByRepayApplyNoMap = successDeductBillList.stream().collect(Collectors.groupingBy(DeductBillVo::getRepayApplyNo, Collectors.toList()));
                deductBillByRepayApplyNoMap.forEach((kRepayApplyNo,vDeductBillVoList) ->{
                    List<LoanOrderItemFeign> orderIncomeList = loanCoreQueryService.findRepayDetail(kRepayApplyNo);
                    vDeductBillVoList.forEach(deductBillVo -> {
                        List<LoanOrderItemFeign> deductBillIncomeList = orderIncomeList.stream().filter(item -> deductBillVo.getDeductBillNo().equals(item.getExBizOrderId()) && StringUtils.isNotBlank(item.getRepayInfo())).collect(Collectors.toList());
                        if(CollectionUtils.isNotEmpty(deductBillIncomeList)){
                            List<RepayDetailBo.RepayDetailPlan> repayDetailList = Lists.newArrayList();
                            deductBillIncomeList.forEach(deductBillIncome -> {
                                IncomeOrderTrialFeign incomeOrderDetail = JSON.parseObject(deductBillIncome.getRepayInfo(), IncomeOrderTrialFeign.class);
                                if(incomeOrderDetail != null && CollectionUtils.isNotEmpty(incomeOrderDetail.getIncomePlanTrialList())){
                                    incomeOrderDetail.getIncomePlanTrialList().forEach(incomePlanDetail -> {
                                        if(MapUtils.isNotEmpty(incomePlanDetail.getAdjustAmountInfoMap())){
                                            RepayDetailBo.RepayDetailPlan repayDetailPlan = new RepayDetailBo.RepayDetailPlan();
                                            repayDetailPlan.setUid(deductBillVo.getUid());
                                            repayDetailPlan.setOrderNo(incomeOrderDetail.getBillNo());
                                            repayDetailPlan.setStagePlanNo(incomePlanDetail.getTermId());
                                            repayDetailPlan.setStageNo(Integer.valueOf(ObjectUtils.defaultIfNull(incomePlanDetail.getTermNo(),"0")));
                                            repayDetailPlan.setStageTotal(incomeOrderDetail.getLoanTerm());

                                            repayDetailPlan.setRepayComponents(buildComponentList(incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setRepayAmount(incomePlanDetail.getRepayAmount());
                                            repayDetailPlan.setRealRepayAmount(incomePlanDetail.getRepayAmount());
                                            repayDetailPlan.setLeftAmount(incomePlanDetail.getAmount());
                                            repayDetailPlan.setPrinciple(findRepayAmountByComponent(ComponentsEnum.PRINCIPAL,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setFee(findRepayAmountByComponent(ComponentsEnum.FEE,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setWarrantyFee(findRepayAmountByComponent(ComponentsEnum.WARRANTY_FEE,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setLateFee(findRepayAmountByComponent(ComponentsEnum.LATE_FEE,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setInterest(findRepayAmountByComponent(ComponentsEnum.INTEREST,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setMerchantFee(findRepayAmountByComponent(ComponentsEnum.MERCHANT_FEE,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setPrepaymentFee(findRepayAmountByComponent(ComponentsEnum.EARLY_SETTLE_FEE,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setCompoundInterest(findRepayAmountByComponent(ComponentsEnum.COMPOUND_INTEREST,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailPlan.setAmcFee(findRepayAmountByComponent(ComponentsEnum.AMC_FEE,incomePlanDetail.getAdjustAmountInfoMap()));
                                            repayDetailList.add(repayDetailPlan);
                                        }
                                    });
                                }
                            });
                            deductBillVo.setRepayDetailList(repayDetailList);
                        }
                    });
                });
            }
        }
        return deductBillVoPagingResult;
    }

    private List<TDeductBill> queryFromHBase(List<TDeductBill> records, String repayApplyNo) {
        if(CollectionUtils.isNotEmpty(records)){
            return Collections.emptyList();
        }
        HBaseQueryConfig hBaseQueryConfig = configs.getHBaseQueryConfig();
        //总开关未开启、不查询Hbase
        if(!hBaseQueryConfig.getDeductBillSwitch()){
            return Collections.emptyList();
        }
        log.info("触发查询Hbase,dedcutBill");
        RepayArchInfo repayArchInfo = hBaseService.getByRowKey(repayApplyNo, RepayArchInfo.class);
        if(repayArchInfo == null || CollectionUtils.isEmpty(repayArchInfo.getDeductBillList())){
            return Collections.emptyList();
        }
        return JSONArray.parseArray(JSON.toJSONString(repayArchInfo.getDeductBillList()), TDeductBill.class);
    }

    private List<ComponentsEnum> buildComponentList(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        if(MapUtils.isEmpty(adjustAmountInfoMap)){
            return Lists.newArrayList();
        }
        return adjustAmountInfoMap.keySet().stream().map(ComponentsEnum::valueOf).filter(item -> ComponentsEnum.AMOUNT != item).collect(Collectors.toList());
    }

    private Integer findRepayAmountByComponent(ComponentsEnum componentsEnum, Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        return adjustAmountInfoMap.get(componentsEnum.name()) == null ? 0 : adjustAmountInfoMap.get(componentsEnum.name()).getRepayValue();
    }

    private DeductBillExtInfo consumeExtInfo(DeductBillExtInfo source, TDeductBill tDeductBillWithEdition) {
        DeductBillExtInfo target = JSON.parseObject(tDeductBillWithEdition.getExtInfo(), DeductBillExtInfo.class);
        target = DeductBillExtInfo.deepClone(target);
        if (source != null) {
            target.setTccType(TradeUtils.nvl(source.getTccType(), target.getTccType()));
            target.setRepayChannel(TradeUtils.nvl(source.getRepayChannel(), target.getRepayChannel()));
            target.setWeChatSubAppPayChannel(TradeUtils.nvl(source.getWeChatSubAppPayChannel(), target.getWeChatSubAppPayChannel()));
            target.setRepayDetailList(source.getRepayDetailList());
            target.setDeductStartedAt(source.getDeductStartedAt());
            target.setDeductEndedAt(source.getDeductEndedAt());
            target.setMessage(source.getMessage());
            target.setTradeNo(source.getTradeNo());
            target.setThirdPartySerial(source.getThirdPartySerial());
            target.setMerchSerial(source.getMerchSerial());
            target.setMerchId(source.getMerchId());
            Set<String> tagSet = Sets.newHashSet(target.fetchTagList());
            tagSet.addAll(source.fetchTagList());
            target.setTagList(Lists.newArrayList(tagSet));
            target.setTransChannelApplyTime(source.getTransChannelApplyTime());
            target.setTransChannelFinalTime(source.getTransChannelFinalTime());
            //扣款失败话术新增 2021年04月28日15:02:05 by wqw  start
            target.setCode(source.getCode());
            target.setStandardCode(source.getStandardCode());
            //扣款失败话术新增 2021年04月28日15:02:05 by wqw  end
            target.setDockingIncomeDate(source.getDockingIncomeDate());
            target.setShareMerchSubjectList(source.getShareMerchSubjectList());
            target.setSettlementSerial(source.getSettlementSerial());
        }
        return target;
    }

    private List<DeductBill> buildFromDb(List<TDeductBill> tDeductBills) {
        return tDeductBills.stream().map(tDeductBill -> {
            DeductBill deductBill = new DeductBill();
            modelMapper.map(tDeductBill, deductBill);
            PayToolItem payToolItem = new PayToolItem();
            payToolItem.setPayInstrumentNo(tDeductBill.getPayInstrumentNo());
            payToolItem.setPayType(PayType.valueOf(tDeductBill.getPayType()));
            deductBill.setPayToolItem(payToolItem);
            deductBill.setExtInfo(JSON.parseObject(tDeductBill.getExtInfo(), DeductBillExtInfo.class));
            return deductBill;
        }).collect(Collectors.toList());
    }
}
