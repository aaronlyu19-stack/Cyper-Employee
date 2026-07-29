package cn.caijiajia.repayengine.service.impl.repaymentbill;


import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentPayItem;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.repository.dto.*;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentBillMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentPayItemMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepaymentBillSlaveMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepaymentPayItemSlaveMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepaymentStagePlanItemSlaveMapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.Converter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款账单服务实现，提供还款账单记录查询、分期明细查询和分页封装能力。
 *
 * @author shehong
 * @date 2018/11/29
 */
@Slf4j
@Service
public class RepaymentBillServiceImpl implements IRepaymentBillService {

    @Autowired(required = false)
    private TRepaymentBillMapper repaymentBillMapper;

    @Autowired(required = false)
    private TRepaymentPayItemMapper repaymentPayItemMapper;

    @Autowired(required = false)
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;

    @Autowired
    private TRepaymentBillSlaveMapper repaymentBillSlaveMapper;

    @Autowired
    private TRepaymentPayItemSlaveMapper repaymentPayItemSlaveMapper;

    @Autowired
    private TRepaymentStagePlanItemSlaveMapper repaymentStagePlanItemSlaveMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;


    /**
     * 构建还款单，拆分还款单的个数和stagePlanItemMap的大小一致
     * 对于微信支付和线下还款，因为只能一笔支付，并且不存在部分成功的情况，所以当有多个资方时则资方取值记录为 SELF,否则取该唯一资方的取值
     *
     * @param stagePlanItemMap
     * @return BaseRepaymentBill
     */
    @Override
    public List<BaseRepaymentBill> createRepaymentBill(String uid, String repayApplyNo, Map<String, List<StagePlanItem>> stagePlanItemMap) {
        List<BaseRepaymentBill> repaymentBillList = Lists.newArrayList();
        stagePlanItemMap.forEach((k, stagePlanItemList) -> {
            List<BankEnum> assetBankList = stagePlanItemList.stream().map(StagePlanItem::getAssetBank).distinct().collect(Collectors.toList());
            List<String> assetIdList = stagePlanItemList.stream().map(StagePlanItem::getAssetId).distinct().collect(Collectors.toList());
            BankEnum assetBank = CollectionUtils.isNotEmpty(assetBankList) && assetBankList.size() > 1 ? BankEnum.SELF : assetBankList.stream().findAny().orElse(BankEnum.SELF);
            String assetId = CollectionUtils.isNotEmpty(assetIdList) && assetIdList.size() > 1 ? StringUtils.EMPTY : assetIdList.stream().findAny().orElse(StringUtils.EMPTY);
            repaymentBillList.add(initRepaymentBill(uid, repayApplyNo, assetBank, assetId, stagePlanItemList));
        });
        return repaymentBillList;
    }

    /**
     * 初始化还款单-BY 订单维度初始化（对于微信支付和线下还款所有的分期都默认是一个订单下的）
     *
     * @param assetBank         还款单所属的资方,分期属于多资方时 assetBank=SELF
     * @param uid
     * @param repayApplyNo      还款单所属的还款申请号
     * @param stagePlanItemList BY 订单维度的分期信息
     * @return BaseRepaymentBill 还款单
     */
    private BaseRepaymentBill initRepaymentBill(String uid, String repayApplyNo, BankEnum assetBank, String assetId, List<StagePlanItem> stagePlanItemList) {
        int repaymentBillAmount = stagePlanItemList.stream().map(StagePlanItem::getAmount).mapToInt(Integer::intValue).sum();
        if (repaymentBillAmount <= 0) {
            log.warn(JSON.toJSONString(LogPayLoad.of(ErrorCode.REPAYMENT_BILL_AMOUNT_ERROR.getMsg(), stagePlanItemList)));
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_AMOUNT_ERROR);
        }
        Map<String, List<StagePlanItem>> stagePlanItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));

        BaseRepaymentBill baseRepaymentBill = BaseRepaymentBill.builder()
                .repaymentBillNo(IDUtils.genUUID())
                .repayApplyNo(repayApplyNo)
                .uid(uid)
                .assetBank(assetBank)
                .assetId(assetId)
                .repayAmount(repaymentBillAmount)
                .splitAmount(0)
                .unDeductAmount(repaymentBillAmount)
                .repayStatus(RepayStatus.INIT)
                .repayType(RepayCategory.STAGE)
                .repaymentBillType(RepaymentBillType.NORMAL)
                .stageOrderItemList(convert(stagePlanItemList))
                .stageOrderItemMap(stagePlanItemMap)
                .build();
        return baseRepaymentBill;
    }


    @Override
    public RepaymentBill getByRepaymentBillNo(String repaymentBillNo, boolean fetchItems) {
        Args.notNull(repaymentBillNo, "repaymentBillNo");
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentBill> tRepaymentBills = repaymentBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentBills)) {
            return null;
        }
        TRepaymentBill tRepaymentBill = tRepaymentBills.get(0);
        RepaymentBill repaymentBill = new RepaymentBill();
        modelMapper.map(tRepaymentBill, repaymentBill);
        if (fetchItems) {
            TRepaymentPayItemExample payItemExample = new TRepaymentPayItemExample();
            payItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentPayItem> tRepaymentPayItems = repaymentPayItemMapper.selectByExample(payItemExample);
            List<RepaymentPayItem> repaymentPayItems = ConvertUtils.convertByMapper(tRepaymentPayItems, RepaymentPayItem.class, modelMapper);

            TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
            List<RepaymentStagePlanItem> repaymentStagePlanItems = ConvertUtils.convertByMapper(tRepaymentStagePlanItems, RepaymentStagePlanItem.class, modelMapper);

            repaymentBill.setPayItemList(repaymentPayItems);
            repaymentBill.setStagePlanItemList(repaymentStagePlanItems);

        }
        return repaymentBill;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateStatus(String repaymentBillNo, RepayStatus status, String statusDesc, String operator) throws CjjServerException {
        Args.notNull(repaymentBillNo, "repaymentBillNo");
        Args.notNull(status, "status");
        Integer edition = getRepaymentBillWithEdition(repaymentBillNo);
        if (statusDesc == null) {
            statusDesc = status.getCaption();
        }
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        TRepaymentBill tRepaymentBill = new TRepaymentBill();
        tRepaymentBill.setRepayStatus(status.toString());
        tRepaymentBill.setStatusDesc(StringUtils.left(statusDesc, 128));
        tRepaymentBill.setUpdateBy(operator);
        tRepaymentBill.setEdtion(edition);
        int count = repaymentBillMapper.updateByExampleSelective(tRepaymentBill, example);
        checkUpdateResult(repaymentBillNo, count);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveNew(List<RepaymentBill> repaymentBillList, String operator) {
        Args.notNull(operator, "operator");
        Args.notEmpty(repaymentBillList, "repaymentBillList");

        Map<String, List<TRepaymentPayItem>> payMap = new HashMap<>(16);
        Map<String, List<TRepaymentStagePlanItem>> stageMap = new HashMap<>(16);

        RepaymentPayItemConverter payItemConverter = new RepaymentPayItemConverter();
        RepaymentStagePlanItemConverter stagePlanItemConverter = new RepaymentStagePlanItemConverter(operator);
        List<TRepaymentBill> tRepaymentBills = ConvertUtils.convert(repaymentBillList, new Converter<RepaymentBill, TRepaymentBill>() {
            @Override
            public TRepaymentBill convert(RepaymentBill source) {
                if (source.getRepayStatus() != null && source.getStatusDesc() == null) {
                    source.setStatusDesc(source.getRepayStatus().getCaption());
                }
                TRepaymentBill target = new TRepaymentBill();
                modelMapper.map(source, target);
                target.setCreateBy(operator);
                target.setUpdateBy(operator);
                payMap.put(source.getRepaymentBillNo(), ConvertUtils.convert(source.getPayItemList(), payItemConverter));
                stageMap.put(source.getRepaymentBillNo(), ConvertUtils.convert(source.getStagePlanItemList(), stagePlanItemConverter));
                return target;
            }
        });
        repaymentBillMapper.insertBatch(tRepaymentBills);

        List<TRepaymentPayItem> payItemList = new ArrayList<>();
        List<TRepaymentStagePlanItem> stagePlanItemList = new ArrayList<>();

        Map<String, String> billNoUidMap = tRepaymentBills.stream()
                .collect(Collectors.toMap(TRepaymentBill::getRepaymentBillNo, b -> b.getUid() != null ? b.getUid() : "", (a, b) -> a));

        for (Map.Entry<String, List<TRepaymentPayItem>> entry : payMap.entrySet()) {
            String repaymentBillNo = entry.getKey();
            List<TRepaymentPayItem> payItems = entry.getValue();
            TradeUtils.setValues(payItems, "repaymentBillNo", repaymentBillNo);
            TradeUtils.safeAddAll(payItemList, payItems);
        }
        for (Map.Entry<String, List<TRepaymentStagePlanItem>> entry : stageMap.entrySet()) {
            String repaymentBillNo = entry.getKey();
            List<TRepaymentStagePlanItem> stageItems = entry.getValue();
            TradeUtils.setValues(stageItems, "repaymentBillNo", repaymentBillNo);
            String uid = billNoUidMap.get(repaymentBillNo);
            if (StringUtils.isNotBlank(uid)) {
                TradeUtils.setValues(stageItems, "uid", uid);
            }
            TradeUtils.safeAddAll(stagePlanItemList, stageItems);
        }

        if (payItemList.size() > 0) {
            repaymentPayItemMapper.insertBatch(payItemList);
        }

        if (stagePlanItemList.size() > 0) {
            repaymentStagePlanItemMapper.insertBatch(stagePlanItemList);
        }
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveRepaymentPayItem(Map<String, RepaymentPayItem> repaymentPayItemMap) {
        List<TRepaymentPayItem> tRepaymentPayItemList = repaymentPayItemMap.entrySet().stream()
                .map(entry -> {
                    TRepaymentPayItem tRepaymentPayItem = modelMapper.map(entry.getValue(), TRepaymentPayItem.class);
                    tRepaymentPayItem.setRepaymentBillNo(entry.getKey());
                    tRepaymentPayItem.setCreateBy(CommonConst.REPAY_ENGINE);
                    tRepaymentPayItem.setUpdateBy(CommonConst.REPAY_ENGINE);
                    tRepaymentPayItem.setExtInfo(StringUtils.isNotBlank(entry.getValue().getExtInfo()) ? entry.getValue().getExtInfo() : new JSONObject().toString());
                    return tRepaymentPayItem;
                }).collect(Collectors.toList());
        repaymentPayItemMapper.insertBatch(tRepaymentPayItemList);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSave(List<BaseRepaymentBill> repaymentBillList) {
        Args.notEmpty(repaymentBillList, "repaymentBillList");

        List<TRepaymentBill> tRepaymentBills = Lists.newArrayList();
        repaymentBillList.stream().forEach(repaymentBill -> {
            TRepaymentBill target = new TRepaymentBill();
            modelMapper.map(repaymentBill, target);
            target.setStatusDesc(repaymentBill.getRepayStatus().getCaption());
            target.setLeftDeductAmount(repaymentBill.getUnDeductAmount());
            target.setCreateBy(CommonConst.REPAY_ENGINE);
            target.setUpdateBy(CommonConst.REPAY_ENGINE);
            tRepaymentBills.add(target);
        });
        repaymentBillMapper.insertBatch(tRepaymentBills);

//        List<TRepaymentPayItem> payItemList = Lists.newArrayList();
        List<TRepaymentStagePlanItem> stagePlanItemList = Lists.newArrayList();

        //构造支付工具类
//        repaymentBillList.stream().filter(item -> CollectionUtils.isNotEmpty(item.getDeductBillList()))
//                .forEach(repaymentBill -> {
//            repaymentBill.getDeductBillList().forEach(deductBill -> {
//                TRepaymentPayItem target = new TRepaymentPayItem();
//                modelMapper.map(deductBill.getPayToolItem(), target);
//                deductBill.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
//                target.setPayAmount(deductBill.getDeductAmount());
//                target.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
//                target.setCreateBy(CommonConst.REPAY_ENGINE);
//                target.setUpdateBy(CommonConst.REPAY_ENGINE);
//                payItemList.add(target);
//            });
//        });


        //构造分期信息
        repaymentBillList.forEach(repaymentBill -> {
            repaymentBill.getStagePlanItemList().forEach(stagePlanItem -> {
                TRepaymentStagePlanItem target = new TRepaymentStagePlanItem();
                modelMapper.map(stagePlanItem, target);
                target.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                target.setUid(repaymentBill.getUid());
                target.setCreateBy(CommonConst.REPAY_ENGINE);
                target.setUpdateBy(CommonConst.REPAY_ENGINE);
                stagePlanItemList.add(target);
            });
        });

//        if (payItemList.size() > 0) {
//            repaymentPayItemMapper.insertBatch(payItemList);
//        }

        if (stagePlanItemList.size() > 0) {
            repaymentStagePlanItemMapper.insertBatch(stagePlanItemList);
        }
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveBill(List<BaseRepaymentBill> repaymentBillList, List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList) {
        Args.notEmpty(repaymentBillList, "repaymentBillList");
        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = repaymentBillHandleForDcpList.stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        List<TRepaymentBill> tRepaymentBills = Lists.newArrayList();
        repaymentBillList.forEach(repaymentBill -> {
            TRepaymentBill target = new TRepaymentBill();
            modelMapper.map(repaymentBill, target);
            target.setStatusDesc(repaymentBill.getRepayStatus().getCaption());
            target.setLeftDeductAmount(repaymentBill.getUnDeductAmount());
            target.setCreateBy(CommonConst.REPAY_ENGINE);
            target.setUpdateBy(CommonConst.REPAY_ENGINE);
            tRepaymentBills.add(target);
        });
        repaymentBillMapper.insertBatch(tRepaymentBills);

        List<TRepaymentPayItem> payItemList = Lists.newArrayList();
        //构造支付工具类
        repaymentBillList.forEach(repaymentBill -> {
            ByAmountRepaymentBill byAmountRepaymentBill = (ByAmountRepaymentBill) repaymentBill;
            RepaymentBillHandleForDcp repaymentBillHandleForDcp = repaymentBillHandleForDcpMap.get(byAmountRepaymentBill.getRepaymentBillNo());
            repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList().forEach(payToolItem -> {
                TRepaymentPayItem target = new TRepaymentPayItem();
                target.setPayType(payToolItem.getPayType().name());
                target.setPayAmount(payToolItem.getLimitedAmount());
                target.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
                target.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                target.setCreateBy(CommonConst.REPAY_ENGINE);
                target.setUpdateBy(CommonConst.REPAY_ENGINE);
                payItemList.add(target);
            });
        });

        if (!payItemList.isEmpty()) {
            repaymentPayItemMapper.insertBatch(payItemList);
        }
    }

    @Override
    public List<RepaymentBill> getByRepayApplyNo(String repayApplyNo, boolean fetchItems) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRepaymentBill> tRepaymentBills = repaymentBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentBills)) {
            log.warn("还款账单申请编号为" + repayApplyNo + "的还款账单信息不存在");
            return null;
        }
        List<String> repaymentBillNoList = TradeUtils.extractFields(tRepaymentBills, "repaymentBillNo");

        TRepaymentBillExample example1 = new TRepaymentBillExample();
        example1.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);

        List<RepaymentBill> repaymentBills = ConvertUtils.convertByMapper(tRepaymentBills, RepaymentBill.class, modelMapper);
        if (fetchItems) {
            TRepaymentPayItemExample payItemExample = new TRepaymentPayItemExample();
            payItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);

            List<TRepaymentPayItem> tRepaymentPayItems = repaymentPayItemMapper.selectByExample(payItemExample);
            Map<String, List<TRepaymentPayItem>> tRepaymentPayItemMap = tRepaymentPayItems.stream().collect(Collectors.groupingBy(TRepaymentPayItem::getRepaymentBillNo));

            TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);

            List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
            Map<String, List<TRepaymentStagePlanItem>> tRepaymentStagePlanItemMap = tRepaymentStagePlanItems.stream().collect(Collectors.groupingBy(TRepaymentStagePlanItem::getRepaymentBillNo));

            for (RepaymentBill bill : repaymentBills) {
                bill.setPayItemList(ConvertUtils.convertByMapper(tRepaymentPayItemMap.get(bill.getRepaymentBillNo()), RepaymentPayItem.class, modelMapper));
                bill.setStagePlanItemList(ConvertUtils.convertByMapper(tRepaymentStagePlanItemMap.get(bill.getRepaymentBillNo()), RepaymentStagePlanItem.class, modelMapper));
            }
        }
        return repaymentBills;
    }

    @Override
    public TRepaymentStagePlanItem getRepaymentStagePlanItemByRepayApplyNoAndStageOrderNo(String repayApplyNo, String stageOrderNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(stageOrderNo, "stageOrderNo");
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRepaymentBill> tRepaymentBills = repaymentBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentBills)) {
            log.warn("还款账单申请编号为" + repayApplyNo + "的还款账单信息不存在");
            return null;
        }
        List<String> repaymentBillNoList = TradeUtils.extractFields(tRepaymentBills, "repaymentBillNo");

        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        stagePlanItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList)
                .andStageOrderNoEqualTo(stageOrderNo);

        List<TRepaymentStagePlanItem> repaymentStagePlanItemList = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        return CollectionUtils.isEmpty(repaymentStagePlanItemList) ? null : repaymentStagePlanItemList.get(0);
    }

    @Override
    public void updateLeftDeductAmountAndStatus(String repaymentBillNo, Integer leftDeductAmount, RepayStatus status) {
        Integer edition = getRepaymentBillWithEdition(repaymentBillNo);
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        TRepaymentBill tRepaymentBill = new TRepaymentBill();
        tRepaymentBill.setLeftDeductAmount(leftDeductAmount);
        tRepaymentBill.setRepayStatus(status == null ? null : status.name());
        tRepaymentBill.setStatusDesc(status == null ? null : status.getCaption());
        tRepaymentBill.setUpdateBy(CommonConst.REPAY_ENGINE);
        tRepaymentBill.setEdtion(edition);
        int count = repaymentBillMapper.updateByExampleSelective(tRepaymentBill, example);
        checkUpdateResult(repaymentBillNo, count);
    }

    private void checkUpdateResult(String repaymentBillNo, int count) {
        if (count < 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, "repaymentBillNo：" + repaymentBillNo);
        }
    }

    private Integer getRepaymentBillWithEdition(String repaymentBillNo) {
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentBill> tRepaymentBillList = repaymentBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentBillList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_NOT_FOUND, "repaymentBillNo：" + repaymentBillNo);
        }
        TRepaymentBill tRepaymentBill = tRepaymentBillList.get(0);
        return tRepaymentBill.getEdtion();
    }

    @Override
    public TRepaymentPayItem getTRepaymentPayItem(String repaymentBillNoEqualTo, String payType) {
        TRepaymentPayItemExample example = new TRepaymentPayItemExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNoEqualTo)
                .andPayTypeEqualTo(payType);
        List<TRepaymentPayItem> tRepaymentPayItems = repaymentPayItemMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentPayItems)) {
            throw REExceptionUtils.newClientException(ErrorCode.COMMON_CLIENT_ERROR);
        }
        return tRepaymentPayItems.get(0);
    }

    @Override
    public TRepaymentPayItem getTRepaymentPayItemOrNull(String repaymentBillNoEqualTo, String payType) {
        TRepaymentPayItemExample example = new TRepaymentPayItemExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNoEqualTo)
                .andPayTypeEqualTo(payType);
        List<TRepaymentPayItem> tRepaymentPayItems = repaymentPayItemMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentPayItems)) {
            return null;
        }
        return tRepaymentPayItems.get(0);
    }

    @Override
    public List<String> getStageOrderList(String repaymentBillNo) {
        List<TRepaymentStagePlanItem> tRepaymentStagePlanItemList = getRepaymentStagePlanItemList(repaymentBillNo);
        return tRepaymentStagePlanItemList.stream()
                .map(TRepaymentStagePlanItem::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<TRepaymentStagePlanItem> getRepaymentStagePlanItemList(String repaymentBillNo) {
        Args.notNull(repaymentBillNo, "repaymentBillNo");
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        stagePlanItemExample.createCriteria()
                .andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentStagePlanItem> list = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list;
    }

    private class RepaymentPayItemConverter implements Converter<RepaymentPayItem, TRepaymentPayItem> {

        @Override
        public TRepaymentPayItem convert(RepaymentPayItem source) {
            TRepaymentPayItem target = new TRepaymentPayItem();
            modelMapper.map(source, target);
            return target;
        }
    }

    private class PayToolItemConverter implements Converter<PayToolItem, TRepaymentPayItem> {
        @Override
        public TRepaymentPayItem convert(PayToolItem source) {
            TRepaymentPayItem target = new TRepaymentPayItem();
            modelMapper.map(source, target);
            return target;
        }
    }

    @AllArgsConstructor
    private class RepaymentStagePlanItemConverter implements Converter<RepaymentStagePlanItem, TRepaymentStagePlanItem> {
        private String operator;

        @Override
        public TRepaymentStagePlanItem convert(RepaymentStagePlanItem source) {
            TRepaymentStagePlanItem target = new TRepaymentStagePlanItem();
            modelMapper.map(source, target);
            target.setCreateBy(operator);
            return target;
        }
    }

    @Override
    public RepaymentBill getByRepaymentBillNoFromSlave(String repaymentBillNo, boolean fetchItems) {
        Args.notNull(repaymentBillNo, "repaymentBillNo");
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentBill> tRepaymentBills = configs.getQueryFromSlaveSwitch() ?
                repaymentBillSlaveMapper.selectByExample(example) : repaymentBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentBills)) {
            return null;
        }
        TRepaymentBill tRepaymentBill = tRepaymentBills.get(0);
        RepaymentBill repaymentBill = new RepaymentBill();
        modelMapper.map(tRepaymentBill, repaymentBill);
        if (fetchItems) {
            TRepaymentPayItemExample payItemExample = new TRepaymentPayItemExample();
            payItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentPayItem> tRepaymentPayItems = configs.getQueryFromSlaveSwitch() ?
                    repaymentPayItemSlaveMapper.selectByExample(payItemExample) : repaymentPayItemMapper.selectByExample(payItemExample);
            List<RepaymentPayItem> repaymentPayItems = ConvertUtils.convertByMapper(tRepaymentPayItems, RepaymentPayItem.class, modelMapper);

            TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = configs.getQueryFromSlaveSwitch() ?
                    repaymentStagePlanItemSlaveMapper.selectByExample(stagePlanItemExample) : repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
            List<RepaymentStagePlanItem> repaymentStagePlanItems = ConvertUtils.convertByMapper(tRepaymentStagePlanItems, RepaymentStagePlanItem.class, modelMapper);

            repaymentBill.setPayItemList(repaymentPayItems);
            repaymentBill.setStagePlanItemList(repaymentStagePlanItems);
        }
        return repaymentBill;
    }

    public List<StageOrderItem> convert(List<StagePlanItem> stagePlanItemList) {
        List<StageOrderItem> stageOrderItemList = Lists.newArrayList();
        Map<String, List<StagePlanItem>> stagePlanItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        stagePlanItemMap.forEach((k, v) -> {
            stageOrderItemList.add(StageOrderItem.builder().stageOrderNo(k).totalNo(0).stagePlanItemList(v).build());
        });
        return stageOrderItemList;
    }

    @Override
    public void batchSaveRepaymentBill(List<BaseRepaymentBill> repaymentBillList) {
        List<TRepaymentBill> tRepaymentBills = Lists.newArrayList();
        repaymentBillList.forEach(repaymentBill -> {
            TRepaymentBill target = new TRepaymentBill();
            modelMapper.map(repaymentBill, target);
            target.setStatusDesc(repaymentBill.getRepayStatus().getCaption());
            target.setLeftDeductAmount(repaymentBill.getUnDeductAmount());
            target.setCreateBy(CommonConst.REPAY_ENGINE);
            target.setUpdateBy(CommonConst.REPAY_ENGINE);
            tRepaymentBills.add(target);
        });
        repaymentBillMapper.insertBatch(tRepaymentBills);

    }
}
