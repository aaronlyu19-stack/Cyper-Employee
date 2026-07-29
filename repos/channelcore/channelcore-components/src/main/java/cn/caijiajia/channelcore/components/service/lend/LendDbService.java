package cn.caijiajia.channelcore.components.service.lend;


import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderExtRepo;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.hutool.core.util.EnumUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;



/**
 * @author xiayu
 */
@Service
public class LendDbService {

  @Autowired
  private LendOrderRepo lendOrderRepo;

  @Autowired
  private LendOrderExtRepo lendOrderExtRepo;

  @Autowired
  private LendConverter lendConverter;


  /**
   * 保存授信申请记录
   *
   * @param lendApplyInfoBo      lendApplyInfoBo
   */
  @Transactional(transactionManager = "transactionManager")
  public void updateOrSaveLendOrderInfo(LendApplyInfoBo lendApplyInfoBo) {
    updateOrSaveLendOrder(lendApplyInfoBo);
    updateOrSaveLendOrderExt(lendApplyInfoBo);
  }

  private void updateOrSaveLendOrderExt(LendApplyInfoBo lendApplyInfoBo) {
    LendOrderExt lendOrderExt = lendConverter.convertLendOrderExt(lendApplyInfoBo);
    LendOrderExt existOrderExt = lendOrderExtRepo.findProcessingOrderListBySerial(lendApplyInfoBo.getLendSerial(), null);
    if (existOrderExt != null) {
      lendOrderExt.setId(existOrderExt.getId());
      lendOrderExtRepo.updateByPrimaryKey(lendOrderExt);
    }else {
      lendOrderExtRepo.save(lendOrderExt);
    }

  }

  private void updateOrSaveLendOrder(LendApplyInfoBo lendApplyInfoBo) {
    LendOrder lendOrder = lendConverter.convertLendOrder(lendApplyInfoBo);
    LendOrder existLendOrder = lendOrderRepo.findProcessingOrderListBySerial(lendApplyInfoBo.getLendSerial(), null);
    if (existLendOrder != null) {
      lendOrder.setId(existLendOrder.getId());
      lendOrderRepo.updateByPrimaryKey(lendOrder);
    }else {
      lendOrderRepo.save(lendOrder);
    }
  }

  /**
   * 更新授信申请记录
   * @param lendSerial  lendSerial 
   * @param channel channel
   * @param sourceStatusEnum sourceStatusEnum
   * @param submitStatusEnum submitStatusEnum
   * @param message message
   * @param code code
   */
  @Transactional(transactionManager = "transactionManager")
  public void updateLendOrderInfoStatus(String lendSerial, String channel, LendSubmitStatusEnum sourceStatusEnum, LendSubmitStatusEnum submitStatusEnum, String message, String code) {
    updateLendOrderInfoStatusNoTransactional(null, lendSerial, channel, sourceStatusEnum, submitStatusEnum, message, code);
  }


  public void updateLendOrderInfoStatusNoTransactional(String lendSerial, String channel, LendSubmitStatusEnum lendSubmitStatusEnum, LendSubmitStatusEnum submitStatusEnum, String message, String code) {
    updateLendOrderInfoStatusNoTransactional(null, lendSerial, channel, lendSubmitStatusEnum, submitStatusEnum, message, code);
  }

  /**
   * 查询授信申请记录
   * @param lendSerial lendSerial
   * @param channel channel
   * @return lendOrder
   */
  public LendOrder findOneBySerial(String lendSerial, String channel) {
    return lendOrderRepo.findOneByOrderNo(lendSerial, channel);
  }

    /**
     * 根据渠道和订单号查询借款记录
     * @param channel 渠道
     * @param orderNo 订单号
     * @return lendOrder
     */
  public LendOrder findOneByChannelAndOrderNo(String channel, String orderNo) {
      return lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo);
  }

  /**
   * 根据渠道和渠道订单号查询借款记录
   *
   * @param channel        渠道
   * @param channelOrderNo 渠道订单号
   * @return lendOrder
   */
  public LendOrder findOneByChannelAndChannelOrderNo(String channel, String channelOrderNo) {
    return lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
  }

  /**
   * 查询授信申请记录
   * @param lendSerial lendSerial
   * @param channel channel
   * @return lendOrder
   */
  public LendOrderExt findLendOrderExtOneBySerial(String lendSerial, String channel) {
    return lendOrderExtRepo.findOneByOrderNo(lendSerial, channel);
  }

  /**
   * 查询授信申请记录
   * @param lendSerial lendSerial
   * @param channel channel
   * @return lendOrder
   */
  public LendOrder findOneBySerial(String lendSerial, String channel, String uid, String orderNo) {
    return lendOrderRepo.findOneByOrderNoAndOrderNo(lendSerial, channel, uid, orderNo);
  }
  @Transactional(transactionManager = "transactionManager")
  public void updateLendOrderInfoStatus(String orderNo,String lendSerial, String channel, LendSubmitStatusEnum lendSubmitStatusEnum, LendSubmitStatusEnum submitStatusEnum, String message, String code) {
    updateLendOrderInfoStatusNoTransactional(orderNo, lendSerial, channel, lendSubmitStatusEnum, submitStatusEnum, message, code);
  }

  private void updateLendOrderInfoStatusNoTransactional(String orderNo, String lendSerial, String channel, LendSubmitStatusEnum lendSubmitStatusEnum, LendSubmitStatusEnum submitStatusEnum, String message, String code) {
    String sourceStatus = Optional.ofNullable(lendSubmitStatusEnum).map(LendSubmitStatusEnum::name).orElse(null);
    String submitStatus = Optional.ofNullable(submitStatusEnum).map(LendSubmitStatusEnum::name).orElse(null);
    LendOrder lendOrder = lendConverter.convertLendOrder(orderNo, message, submitStatus, null);
    LendOrderExt lendOrderExt = lendConverter.convertLendOrderExt(orderNo, message, submitStatus, code);
    lendOrderRepo.updateByLendSerial(lendSerial, channel, sourceStatus, lendOrder);
    lendOrderExtRepo.updateByLendSerial(lendSerial, channel, sourceStatus, lendOrderExt);
  }

  @Transactional(transactionManager = "transactionManager")
  public void updateLendOrderInfoStatusAndLentTime(String orderNo, String lendSerial, String channel, LendSubmitStatusEnum lendSubmitStatusEnum, LendSubmitStatusEnum submitStatusEnum, String message, String code, Date lentTime) {
    String sourceStatus = Optional.ofNullable(lendSubmitStatusEnum).map(LendSubmitStatusEnum::name).orElse(null);
    String submitStatus = Optional.ofNullable(submitStatusEnum).map(LendSubmitStatusEnum::name).orElse(null);
    LendOrder lendOrder = lendConverter.convertLendOrder(orderNo, message, submitStatus, lentTime);
    LendOrderExt lendOrderExt = lendConverter.convertLendOrderExt(orderNo, message, submitStatus, code);
    lendOrderRepo.updateByLendSerial(lendSerial, channel, sourceStatus, lendOrder);
    lendOrderExtRepo.updateByLendSerial(lendSerial, channel, sourceStatus, lendOrderExt);
  }

  public LendSubmitStatusEnum getApplyResultStatus(LendApplyInfoBo lendApplyInfoBo) {
    LendOrder lendOrder = findOneBySerial(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel());
    return EnumUtil.fromString(LendSubmitStatusEnum.class, lendOrder.getLoanStatus());
  }

  public void updateContractStatus(String lendSerial, String channel, ContractStatusEnum sourceStatus, ContractStatusEnum contractStatusEnum) {
    String sourceContractStatus = Optional.ofNullable(sourceStatus).map(ContractStatusEnum::name).orElse(null);
    String submitStatus = Optional.ofNullable(contractStatusEnum).map(ContractStatusEnum::name).orElse(null);
    lendOrderExtRepo.updateByLendSerial(lendSerial, channel, sourceContractStatus, submitStatus);

  }

  public ContractStatusEnum getContractStatusEnum(String channel, String lendSerial) {
    LendOrderExt lendOrder = findLendOrderExtOneBySerial(lendSerial, channel);
    return EnumUtil.fromString(ContractStatusEnum.class, lendOrder.getContractStatus(), ContractStatusEnum.NOT_SUBMIT);
  }

  /**
   * 查询借款扩展记录
   * @param orderNo orderNo
   * @return LendOrderExt
   */
  public LendOrderExt findOneByOrderNo(String orderNo) {
    return lendOrderExtRepo.findOneByOrderNo(orderNo);
  }

  /**
   * 根据用户uid查询用户订单记录列表
   *
   * @param channel 渠道
   * @param uid     小贷用户uid
   * @return 订单列表
   */
  public List<LendOrder> findAllByUid(String channel, String uid) {
    return lendOrderRepo.findAllByUid(channel, uid);
  }
}
