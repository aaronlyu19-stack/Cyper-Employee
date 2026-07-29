package cn.caijiajia.channelcore.components.service.credit;


import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyLogRepo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author xiayu
 */
@Service
public class CreditCheckService {
  @Autowired
  private UserApplyLogRepo userApplyLogRepo;

  public void checkApply(CreditApplyInfoBo creditApplyInfoBo) {
    // 幂等校验
    UserApplyLog userApplyLog = userApplyLogRepo.findOneByApplyNo(creditApplyInfoBo.getChannel(), creditApplyInfoBo.getApplyNo());
    Checker.checkTrueThrowSeverException(userApplyLog == null, ChannelBusinessErrorEnum.CREDIT_EXIST);
  }

}
