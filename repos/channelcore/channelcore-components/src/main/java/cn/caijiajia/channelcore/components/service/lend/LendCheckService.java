package cn.caijiajia.channelcore.components.service.lend;


import cn.caijiajia.channelcore.components.config.Configs;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.UserLendInfoBO;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyRepo;
import cn.caijiajia.channelcore.components.common.LogMonitorService;
import cn.caijiajia.channelcore.components.constants.LogMonitorKey;
import cn.caijiajia.channelcore.utils.Checker;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;



/**
 * @author xiayu
 */
@Service
public class LendCheckService {
  @Autowired
  private UserApplyRepo userApplyRepo;

  @Autowired
  private LendOrderRepo lendOrderRepo;
  @Autowired
  @Setter
  private LendParamEnhanceService lendParamEnhanceService;
  @Autowired
  private Configs configs;
  @Autowired
  private LogMonitorService logMonitorService;

    /**
     * 接口申请校验
     * @param lendApplyInfoBo 借款申对象
     */
  public void checkApply(LendApplyInfoBo lendApplyInfoBo) {
    // 幂等校验
    LendOrder lendOrder = lendOrderRepo.findProcessingOrderListBySerial(lendApplyInfoBo.getLendSerial(),null);
    Checker.checkTrueThrowSeverException(lendOrder == null, ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR);
    // 2.检查记录是否存在
    checkUserApplyByUid(lendApplyInfoBo.getChannel(),lendApplyInfoBo.getUid());
    // 3.加强bank和asset
    UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
    lendParamEnhanceService.enhanceBankAndAssetId(userLendInfo.getJointLoan(), lendApplyInfoBo.getChannel(), userLendInfo.getAssetBank(), userLendInfo.getAssetId(),
            (bank, assetId) -> {
              userLendInfo.setAssetBank(bank);
              userLendInfo.setAssetId(assetId);
            });
    // 4.校验外部综合费率
    checkExternalComprehensiveRate(lendApplyInfoBo.getChannel(), userLendInfo.getExternalComprehensiveRate());
  }

  /**
   * 检查记录是否存在
   *
   * @param channel
   * @param uid
   */
  public void checkUserApplyByUid(String channel, String uid) {
    UserApply userApply = userApplyRepo.findByUidAndChannel(channel, uid);
    Checker.checkTrueThrowSeverException(userApply != null, ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
  }

  /**
   * 校验外部综合费率是否超限
   *
   * @param channel 渠道
   * @param externalComprehensiveRate 外部综合费率
   */
  private void checkExternalComprehensiveRate(String channel, BigDecimal externalComprehensiveRate) {
    if (externalComprehensiveRate == null) {
      return;
    }
    BigDecimal rateLimit = configs.getExternalComprehensiveRateLimit();
    if (externalComprehensiveRate.compareTo(rateLimit) > 0) {
      logMonitorService.logMonitor(LogMonitorKey.EXTERNAL_COMPREHENSIVE_RATE_EXCEED,
              String.format("外部综合费率超限, channel=%s, rate=%s, limit=%s", channel, externalComprehensiveRate, rateLimit));
      Checker.throwSeverException(ChannelBusinessErrorEnum.EXTERNAL_COMPREHENSIVE_RATE_EXCEED);
    }
  }
}
