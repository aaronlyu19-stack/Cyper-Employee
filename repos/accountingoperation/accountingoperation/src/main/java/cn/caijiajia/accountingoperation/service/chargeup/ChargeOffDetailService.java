package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.bo.ChargeOffDetailBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.ConfirmChargeOffReq;
import cn.caijiajia.accountingoperation.constant.ChargeOffTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.TChargeOffDetailMapper;
import cn.caijiajia.accountingoperation.util.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * date 2019/11/25
 * time 上午10:41
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class ChargeOffDetailService {
    @Autowired
    private TChargeOffDetailMapper chargeOffDetailMapper;

    private static final String CHARGE_OFF_SUCCESS = "CHARGE_OFF_SUCCESS";

    public void insertRecord(ChargeOffDetailBo v) {
        TChargeOffDetail record = new TChargeOffDetail();
        BeanUtils.copyProperties(v, record);
        chargeOffDetailMapper.insertSelective(record);
    }

    /**
     * 根据workNo获取销账明细
     * @param stagePlanNo stagePlanNo
     * @param workNos workNos
     * @return List<ChargeOffDetailBo>
     */
    public List<ChargeOffDetailBo> getChargeOffDetailByOfflineRepayWorkOrderNoWith(String stagePlanNo, List<String> workNos) {
        List<ChargeOffDetailBo> chargeOffDetailBos = Lists.newArrayList();
        if (CollectionUtils.isEmpty(workNos) || StringUtils.isBlank(stagePlanNo)) {
            return chargeOffDetailBos;
        }
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andStagePlanNoEqualTo(stagePlanNo).andWorkNoIn(workNos);
        List<TChargeOffDetail> tChargeOffDetails = chargeOffDetailMapper.selectByExample(example);
        tChargeOffDetails.forEach(v -> {
            ChargeOffDetailBo bo = new ChargeOffDetailBo();
            BeanUtils.copyProperties(v, bo);
            chargeOffDetailBos.add(bo);
        });
        return chargeOffDetailBos;
    }
    /**
     * 根据workNo获取销账明细
     * @param stagePlanNos stagePlanNos
     * @param workNo workNo
     * @return List<ChargeOffDetailBo>
     */
    public List<ChargeOffDetailBo> getChargeOffDetailByOfflineRepayWorkOrderNoWith(List<String> stagePlanNos, String workNo) {
        List<ChargeOffDetailBo> chargeOffDetailBos = Lists.newArrayList();
        if (CollectionUtils.isEmpty(stagePlanNos) || StringUtils.isBlank(workNo)) {
            return chargeOffDetailBos;
        }
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andStagePlanNoIn(stagePlanNos).andWorkNoEqualTo(workNo);
        List<TChargeOffDetail> tChargeOffDetails = chargeOffDetailMapper.selectByExample(example);
        tChargeOffDetails.forEach(v -> {
            ChargeOffDetailBo bo = new ChargeOffDetailBo();
            BeanUtils.copyProperties(v, bo);
            chargeOffDetailBos.add(bo);
        });
        return chargeOffDetailBos;
    }

    public void insertRecordWithRepayReverseByOfflineRepay(List<ChargeOffDetailBo> chargeOffDetailBos, WorkOrderRepayReverseWithBLOBs repayReverseWorkOrder) {
        chargeOffDetailBos.forEach(v -> {
            TChargeOffDetail newRecord = new TChargeOffDetail();
            newRecord.setAmount(-v.getAmount());
            newRecord.setChargeOffDate(new Date());
            newRecord.setStagePlanNo(v.getStagePlanNo());
            newRecord.setChargeOffType(ChargeOffTypeEnum.REPAY_REVERSE.name());
            newRecord.setBankSerial(v.getBankSerial());
            newRecord.setTransSerial(getUuid());
            newRecord.setWorkNo(repayReverseWorkOrder.getWorkOrderNo());
            newRecord.setStatus(CHARGE_OFF_SUCCESS);
            newRecord.setCreatedAt(repayReverseWorkOrder.getCreatedAt());
            chargeOffDetailMapper.insertSelective(newRecord);
        });
    }

    private static String getUuid() {
        String uuid = UUID.randomUUID().toString();
        //去掉“-”符号
        return uuid.replaceAll("-", "");
    }

    public void insertRecordWithRepayReverseByShuhe(WorkOrderRepayReverseWithBLOBs workOrderRepayReverseWithBLOBs) {
        String bankSerial = workOrderRepayReverseWithBLOBs.getWorkOrderNo() + workOrderRepayReverseWithBLOBs.getIncomeSerial();
        TChargeOffDetail newRecord = new TChargeOffDetail();
        newRecord.setAmount(-workOrderRepayReverseWithBLOBs.getAmount());
        newRecord.setChargeOffDate(new Date());
        newRecord.setStagePlanNo(workOrderRepayReverseWithBLOBs.getStagePlanNo());
        newRecord.setChargeOffType(ChargeOffTypeEnum.REPAY_REVERSE.name());
        // 数禾扣的冲销后挂账流水号用冲销工单号
        newRecord.setBankSerial(bankSerial);
        newRecord.setTransSerial(getUuid());
        newRecord.setWorkNo(workOrderRepayReverseWithBLOBs.getWorkOrderNo());
        newRecord.setStatus(CHARGE_OFF_SUCCESS);
        newRecord.setCreatedAt(workOrderRepayReverseWithBLOBs.getCreatedAt());
        chargeOffDetailMapper.insertSelective(newRecord);

    }

    public void deleteWithWorkNo(List<String> workNos) {
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andWorkNoIn(workNos);
        chargeOffDetailMapper.deleteByExample(example);
    }

    public List<TChargeOffDetail> getChargeOffDetailByWorkOrderNo(String workOrderNo) {
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andWorkNoEqualTo(workOrderNo);
        return chargeOffDetailMapper.selectByExample(example);
    }

    /**
     * 保存销账数据
     * @param req
     */
    public void saveChargeOffDetail(ConfirmChargeOffReq req, ChargeOffWorkOrder chargeOffWorkOrder) {
        TChargeOffDetail chargeOffDetail = new TChargeOffDetail();
        chargeOffDetail.setStatus(CHARGE_OFF_SUCCESS);
        chargeOffDetail.setUpdatedAt(new Date());
        chargeOffDetail.setAmount(req.getChargeOffAmount());
        chargeOffDetail.setBankSerial(req.getBankSerial());
        chargeOffDetail.setRemark(req.getRemark());
        chargeOffDetail.setChargeOffDate(new Date());
        chargeOffDetail.setWorkNo(req.getWorkNo());
        chargeOffDetail.setChargeOffType(req.getChargeOffType());
        chargeOffDetail.setCreatedAt(chargeOffWorkOrder.getCreatedAt());
        chargeOffDetail.setTransSerial(req.getTransSerial());
        chargeOffDetail.setChargeOffId(req.getChargeOffId());
        chargeOffDetailMapper.insertSelective(chargeOffDetail);
    }

    /**
     * 根据流水号获取处理中销账工单
     * @param bankSerial
     * @return
     */
    public List<TChargeOffDetail> getChargeOffListByBankSerial(String bankSerial) {
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial)
                .andStatusEqualTo(WorkOrderStatusEnum.SUCCESS.name());
        return chargeOffDetailMapper.selectByExample(example);
    }

    /**
     * 根据流水号获取销账明细
     * @param bankSerials
     * @return
     */
    public List<TChargeOffDetail> getChargeOffListByBankSerial(List<String> bankSerials, int day) {
        if (CollectionUtils.isEmpty(bankSerials)){
            return Collections.emptyList();
        }
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andBankSerialIn(bankSerials).andChargeOffDateBetween(DateUtil.currentDateAddDay(DateUtil.getStartTimeOfDay(new Date()).toDate(), day), DateUtil.getStartTimeOfDay(new Date()).toDate());
        return chargeOffDetailMapper.selectByExample(example);
    }

    /**
     *  更新销账明细表状态
     * @param transSerial
     * @param status
     */
    public void updateStatus(String transSerial, String status) {
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);

        TChargeOffDetail chargeOffDetail = new TChargeOffDetail();
        chargeOffDetail.setStatus(status);
        chargeOffDetail.setUpdatedAt(new Date());
        chargeOffDetailMapper.updateByExampleSelective(chargeOffDetail, example);
    }

    /**
     * 根据stagePlanNo和incomeSerial获取销账明细
     * @param stagePlanNo 分期号
     * @param incomeSerialsHaveRelation 入账关系
     * @return list
     */
    public List<ChargeOffDetailBo> getChargeOffDetailByIncomeSerialsHaveRelation(String stagePlanNo, List<OfflineRepayChargeRelation> incomeSerialsHaveRelation) {
        return incomeSerialsHaveRelation.stream()
                .map(e -> getChargeOffDetailBo(e.getWorkOrderNo(), e.getBankSerial(), stagePlanNo))
                .collect(Collectors.toList());
    }

    private ChargeOffDetailBo getChargeOffDetailBo(String workOrderNo, String bankSerial, String stagePlanNo) {
        TChargeOffDetailExample example = new TChargeOffDetailExample();
        example.createCriteria()
                .andStagePlanNoEqualTo(stagePlanNo)
                .andWorkNoEqualTo(workOrderNo)
                .andBankSerialEqualTo(bankSerial);
        List<TChargeOffDetail> tChargeOffDetails = chargeOffDetailMapper.selectByExample(example);
        List<ChargeOffDetailBo> chargeOffDetailBos = Lists.newArrayList();
        tChargeOffDetails.forEach(v -> {
            ChargeOffDetailBo bo = new ChargeOffDetailBo();
            BeanUtils.copyProperties(v, bo);
            chargeOffDetailBos.add(bo);
        });
        return CollectionUtils.isEmpty(chargeOffDetailBos) ? null : chargeOffDetailBos.get(0);
    }
}
