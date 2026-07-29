package cn.caijiajia.repayengineapi.service.repo;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.repository.dto.TDeductBill;
import cn.caijiajia.repayengineapi.repository.dto.TDeductBillExample;
import cn.caijiajia.repayengineapi.repository.mapper.TDeductBillMapper;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 扣款单
 * @description: 扣款单
 * @author: wuqingwu
 * @create: 2024/09/23 11:00
 */
@Slf4j
@Service
public class DeductBillService {

    @Autowired
    private TDeductBillMapper deductBillMapper;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 保存扣款单
     * @param deductBillList 扣款单
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSave(List<DeductBill> deductBillList) {
        Args.notEmpty(deductBillList, "deductBillList");
        List<TDeductBill> deductBills = ConvertUtils.convert(deductBillList, this::buildTDeductBill);
        checkDeductBillSerialRepeat(deductBills);
        deductBillMapper.insertBatch(deductBills);
    }


    /**
     * 查询扣款单
     * @param repayApplyNo 还款流水号
     * @return 扣款单列表
     */
    public List<DeductBill> getByRepayApplyNo(String repayApplyNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        return buildFromDb(tDeductBills);
    }

    /**
     * 查询扣款单
     * @param deductBillNo 扣款流水号
     * @return 扣款单
     */
    public DeductBill getByDeductBillNo(String deductBillNo) {
        Args.notNull(deductBillNo, "deductBillNo");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tDeductBills)){
            return null;
        }
        return buildFromDb(tDeductBills).get(0);
    }

    /**
     * 根据还款单号查询扣款单
     * @param repaymentBillNo 还款单编号
     * @return 扣款单列表
     */
    public List<DeductBill> getByRepaymentBillNo(String repaymentBillNo) {
        Args.notNull(repaymentBillNo, "repaymentBillNo");
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        return buildFromDb(tDeductBills);
    }

    /**
     * 按照扣款流水号更新扣款单数据
     */
    public void updateByDeductBillNo(DeductBill deductBill){
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBill.getDeductBillNo());
        TDeductBill record = buildTDeductBill(deductBill);
        record.setDeductBillNo(null);
        deductBillMapper.updateByExampleSelective(record, example);
    }

    /**
     * 扣款成功更新数据
     * @param deductBillNo 扣款流水号
     * @param successAmount 扣款成功金额
     */
    public void updateDeductSuccess(String deductBillNo, Integer successAmount){
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(DeductStatus.DEDUCT_SUCCESS.name());
        record.setDeductDesc(DeductStatus.DEDUCT_SUCCESS.getCaption());
        record.setRealDeductAmount(successAmount);

        deductBillMapper.updateByExampleSelective(record, example);
    }

    /**
     * 更新扣款单状态
     * @param deductBillList 扣款单
     * @param deductStatus 扣款状态
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchUpdateRecordStatus(List<DeductBill> deductBillList,DeductStatus deductStatus){
        deductBillList.forEach(deductBill -> {
            updateAmountAndStatus(deductBill.getDeductBillNo(),
                    DeductStatus.RECORD_SUCCESS == deductStatus ? deductBill.getDeductAmount() : 0,
                    deductStatus);
        });

    }

    /**
     * 更新金额和状态。
     * @param deductBillNo 流水号
     * @param successAmount 成功金额
     * @param deductStatus 扣款状态
     */
    public void updateAmountAndStatus(String deductBillNo, Integer successAmount, DeductStatus deductStatus) {
        TDeductBill tDeductBillWithEdition = getTDeductBillWithEdition(deductBillNo);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(deductStatus.name());
        record.setDeductDesc(deductStatus.getCaption());
        record.setRealDeductAmount(successAmount);
        record.setEdtion(tDeductBillWithEdition.getEdtion());

        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }

    /**
     * 更新金额和状态。扩展信息
     * @param deductBillNo 流水号
     * @param successAmount 成功金额
     * @param deductStatus 扣款状态
     * @param deductBillExtend 扩展信息
     */
    public void updateAmountAndStatusAndExtInfo(String deductBillNo, Integer successAmount, DeductStatus deductStatus,DeductBillExtend deductBillExtend) {
        TDeductBill tDeductBillWithEdition = getTDeductBillWithEdition(deductBillNo);
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        TDeductBill record = new TDeductBill();
        record.setDeductStatus(deductStatus.name());
        record.setDeductDesc(deductStatus.getCaption());
        record.setRealDeductAmount(successAmount);
        record.setEdtion(tDeductBillWithEdition.getEdtion());
        if(deductBillExtend != null){
            record.setExtInfo(JSON.toJSONString(deductBillExtend));
        }
        int count = deductBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(deductBillNo, count);
    }


    /**
     * 检查DeductBill的流水号是否重复
     * @param deductBills 扣款单列表
     */
    private void checkDeductBillSerialRepeat(List<TDeductBill> deductBills) {
        Collection<List<TDeductBill>> tDeductBillRepeatIncomeSerialNo = deductBills.stream().collect(Collectors.groupingBy(TDeductBill::getIncomeSerialNo)).values().stream().filter(list -> list.size() > 1).collect(Collectors.toList());
        Collection<List<TDeductBill>> tDeductBillRepeatDeductBillNo = deductBills.stream().collect(Collectors.groupingBy(TDeductBill::getDeductBillNo)).values().stream().filter(list -> list.size() > 1).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(tDeductBillRepeatIncomeSerialNo)) {
            throw REExceptionUtil.newServerExceptionWithDevMsg(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT, JSON.toJSONString(tDeductBillRepeatIncomeSerialNo));
        }
        if (CollectionUtils.isNotEmpty(tDeductBillRepeatDeductBillNo)) {
            throw REExceptionUtil.newServerExceptionWithDevMsg(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT, JSON.toJSONString(tDeductBillRepeatDeductBillNo));
        }
    }


    /**
     * 构建扣款单
     * @param deductBill 扣款单
     * @return 扣款单
     */
    private TDeductBill buildTDeductBill(DeductBill deductBill) {
        TDeductBill target = new TDeductBill();
        modelMapper.map(deductBill, target);
        if(deductBill.fetchExtInfo() != null){
            target.setExtInfo(JSON.toJSONString(deductBill.fetchExtInfo()));
        }
        if (deductBill.getDeductStatus() != null) {
            target.setDeductDesc(deductBill.getDeductStatus().getCaption());
        }
        return target;
    }

    /**
     * 校验结果
     * @param deductBillNo 流水号
     * @param count 数量
     */
    private void checkUpdateResult(String deductBillNo, int count) {
        if (count < 1) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, "deductBillNo：" + deductBillNo);
        }
    }


    /**
     * 构建扣款单
     * @param tDeductBills 扣款单
     * @return 扣款单
     */
    private List<DeductBill> buildFromDb(List<TDeductBill> tDeductBills) {
        return tDeductBills.stream().map(tDeductBill -> {
            DeductBill deductBill = new DeductBill();
            modelMapper.map(tDeductBill, deductBill);
            deductBill.setDeductBillExtend(JSON.parseObject(tDeductBill.getExtInfo(), DeductBillExtend.class));
            return deductBill;
        }).collect(Collectors.toList());
    }

    /**
     * 获取扣款单
     * @param deductBillNo 流水号
     * @return 扣款单
     */
    private TDeductBill getTDeductBillWithEdition(String deductBillNo) {
        TDeductBillExample example = new TDeductBillExample();
        example.createCriteria().andDeductBillNoEqualTo(deductBillNo);
        List<TDeductBill> tDeductBills = deductBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tDeductBills)) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DATA_TABLE_NOT_FOUND, "deductBillNo：" + deductBillNo);
        }
        return tDeductBills.get(0);
    }

}
