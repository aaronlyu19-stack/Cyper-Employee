package cn.caijiajia.channelcore.components.service.limit;


import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderExtRepo;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.caijiajia.channelcore.utils.Checker;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author xiayu
 */
@Service
public class LimitCheckService {
  @Autowired
  private LendOrderExtRepo lendOrderExtRepo;

  @Autowired
  private LendOrderRepo lendOrderRepo;

  public void checkApply(AdjustCreditLimitsBO lendApplyInfoBo) {
    // // 幂等校验
    // LendOrder lendOrder = lendOrderRepo.findProcessingOrderListBySerial(lendApplyInfoBo.getLendSerial(), LendSubmitStatusEnum.getHandlingStatus());
    // Checker.checkTrueThrowSeverException(lendOrder == null, ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR);
    // // 存在处理中的授信申请
    // List<LendOrder> userApplyLogHandling = lendOrderRepo.findProcessingOrderListByUid(lendApplyInfoBo.getUid(),  SubmitStatusEnum.getHandlingStatus());
    // Checker.checkTrueThrowSeverException(CollectionUtils.isEmpty(userApplyLogHandling), ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR);
  }

}
