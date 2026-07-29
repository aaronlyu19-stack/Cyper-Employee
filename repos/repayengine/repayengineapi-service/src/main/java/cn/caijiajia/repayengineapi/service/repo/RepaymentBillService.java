package cn.caijiajia.repayengineapi.service.repo;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.repository.dto.TRepaymentBill;
import cn.caijiajia.repayengineapi.repository.dto.TRepaymentBillExample;
import cn.caijiajia.repayengineapi.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengineapi.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengineapi.repository.mapper.TRepaymentBillMapper;
import cn.caijiajia.repayengineapi.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款单
 * @description: 还款单
 * @author: wuqingwu
 * @create: 2024/09/14 17:20
 */
@Slf4j
@Service
public class RepaymentBillService {

    @Autowired
    private TRepaymentBillMapper repaymentBillMapper;

    @Autowired
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;

    @Autowired
    private ModelMapper modelMapper;


    /**
     * 保存还款单
     * @param repaymentBillList 还款单列表
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSave(List<RepaymentBill> repaymentBillList) {
        Args.notEmpty(repaymentBillList, "repaymentBillList");

        List<TRepaymentStagePlanItem> stagePlanItemList = Lists.newArrayList();

        List<TRepaymentBill> tRepaymentBills = ConvertUtil.convert(repaymentBillList, source -> {
            if (source.getRepayStatus() != null) {
                source.setStatusDesc(source.getRepayStatus().getCaption());
            }
            TRepaymentBill target = new TRepaymentBill();
            modelMapper.map(source, target);
            stagePlanItemList.addAll(ConvertUtil.convert(source.getRepayStagePlanList(), stagePlanItem -> {
                TRepaymentStagePlanItem tRepaymentStagePlanItem = new TRepaymentStagePlanItem();
                modelMapper.map(stagePlanItem, tRepaymentStagePlanItem);
                tRepaymentStagePlanItem.setRepaymentBillNo(source.getRepaymentBillNo());
                return tRepaymentStagePlanItem;
            }));
            return target;
        });
        repaymentBillMapper.insertBatch(tRepaymentBills);
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            repaymentStagePlanItemMapper.insertBatch(stagePlanItemList);
        }
    }


    /**
     * 获取还款单
     * @param repaymentBillNo 流水号
     * @param fetchItems 是否获取分期信息
     * @return 还款单
     */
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
            TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
            List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
            List<RepayApplyStagePlanItem> repaymentStagePlanItems = ConvertUtil.convertByMapper(tRepaymentStagePlanItems, RepayApplyStagePlanItem.class, modelMapper);
            repaymentBill.setRepayStagePlanList(repaymentStagePlanItems);
        }
        return repaymentBill;
    }


    /**
     * 更还款单
     * @param repaymentBillNo 流水号
     * @param deductSuccAmount 扣款成功金额
     * @param status 还款状态
     */
    public void updateLeftDeductAmountAndStatus(String repaymentBillNo, Integer deductSuccAmount, RepayStatus status) {
        TRepaymentBill sourceRepaymentBill = getRepaymentBillWithEdition(repaymentBillNo);
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        TRepaymentBill tRepaymentBill = new TRepaymentBill();
        tRepaymentBill.setLeftDeductAmount(sourceRepaymentBill.getRepayAmount() - deductSuccAmount);
        tRepaymentBill.setRepayStatus(status == null ? null : status.name());
        tRepaymentBill.setStatusDesc(status == null ? null : status.getCaption());

        tRepaymentBill.setEdtion(sourceRepaymentBill.getEdtion());
        int count = repaymentBillMapper.updateByExampleSelective(tRepaymentBill, example);
        checkUpdateResult(repaymentBillNo, count);
    }

    /**
     * 获取还款单
     * @param repaymentBillNo 流水号
     * @return 还款单
     */
    private TRepaymentBill getRepaymentBillWithEdition(String repaymentBillNo) {
        TRepaymentBillExample example = new TRepaymentBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentBill> tRepaymentBillList = repaymentBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepaymentBillList)) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DATA_TABLE_NOT_FOUND, "repaymentBillNo：" + repaymentBillNo);
        }
        return tRepaymentBillList.get(0);
    }

    /**
     * 校验结果
     * @param repaymentBillNo 流水号
     * @param count 数量
     */
    private void checkUpdateResult(String repaymentBillNo, int count) {
        if (count < 1) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, "repaymentBillNo：" + repaymentBillNo);
        }
    }

    /**
     * 获取还款单列表
     * @param repayApplyNo 申请流水号
     * @param fetchItems 是否查询分期
     * @return 还款单列表
     */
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

        List<RepaymentBill> repaymentBills = ConvertUtil.convertByMapper(tRepaymentBills, RepaymentBill.class, modelMapper);
        if (fetchItems) {
            TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);

            List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
            Map<String, List<TRepaymentStagePlanItem>> tRepaymentStagePlanItemMap = tRepaymentStagePlanItems.stream().collect(Collectors.groupingBy(TRepaymentStagePlanItem::getRepaymentBillNo));

            for (RepaymentBill bill : repaymentBills) {
                bill.setRepayStagePlanList(ConvertUtil.convertByMapper(tRepaymentStagePlanItemMap.get(bill.getRepaymentBillNo()), RepayApplyStagePlanItem.class, modelMapper));
            }
        }
        return repaymentBills;
    }
}
