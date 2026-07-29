package cn.caijiajia.channelcore.components.service.card;


import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyResp;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyLogRepo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.utils.PreconditionUtil;
import cn.hutool.core.util.EnumUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


/**
 * @author xiayu
 */
@Service
public class CardDbService {

  @Autowired
  private UserApplyLogRepo userApplyLogRepo;

  @Autowired
  private CreditConverter creditConverter;


  /**
   * 保存授信申请记录
   *
   * @param applyInfoBo      applyInfoBo
   */
  @Transactional(transactionManager = "transactionManager")
  public void saveApplyLog(CreditApplyInfoBo applyInfoBo) {
    UserApplyLog userApplyLog = creditConverter.convertLog(applyInfoBo);
    userApplyLogRepo.save(userApplyLog);
  }

  /**
   * 根据申请号查询授信申请记录
   *
   * @param channel 渠道
   * @param applyNo 申请号
   * @return 申请对象
   */
  public UserApplyLog queryUserApplyLogByApplyNo(String channel, String applyNo) {
    UserApplyLog userApplyLog = userApplyLogRepo.findOneByApplyNo(channel, applyNo);
    PreconditionUtil.checkArgument(userApplyLog != null, () -> new BizException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
    return userApplyLog;
  }

  
  /**
   * 更新授信申请记录状态
   *
   * @param applyNo          applyNo
   * @param channel          channel
   * @param sourceStatusEnum sourceStatusEnum
   * @param targetStatusEnum targetStatusEnum
   * @param message          message
   * @param errorCode        errorCode
   */
  public void updateApplyLogStatus(String applyNo, String channel, SubmitStatusEnum sourceStatusEnum, SubmitStatusEnum targetStatusEnum, String message, String errorCode) {
    UserApplyLog userApplyLog = new UserApplyLog();
    userApplyLog.setStatus(targetStatusEnum.name());
    userApplyLog.setCode(errorCode);
    userApplyLog.setMessage(message);
    String sourceStatus = Optional.ofNullable(sourceStatusEnum).map(SubmitStatusEnum::name).orElse(null);
    userApplyLogRepo.updateApplyLogStatus(applyNo, channel, sourceStatus, userApplyLog);
  }

  /**
   * 更新用户信息
   *
   * @param busUserInfo   busUserInfo
   * @param creditApplyInfoBo bizContext
   */
  public void updateUserInfo(UserInfo busUserInfo, CreditApplyInfoBo creditApplyInfoBo) {
    creditApplyInfoBo.setUid(busUserInfo.getUid());
    UserApplyLog userApplyLog = new UserApplyLog();
    userApplyLog.setUid(busUserInfo.getUid());
    String applyNo = creditApplyInfoBo.getApplyNo();
    userApplyLogRepo.updateApplyLog(applyNo, creditApplyInfoBo.getChannel(), userApplyLog);
  }

  /**
   * 处理授信申请结果
   *
   * @param resp          resp
   * @param creditApplyInfoBo creditApplyInfoBo
   * @return
   */
  public ProcessResult handleApplyResult(CreditApplyResp resp, CreditApplyInfoBo creditApplyInfoBo) {
    SubmitStatusEnum submitStatusEnum = null;
    if (Boolean.FALSE.equals(resp.isSuccess())) {
      return AbstractBizFlowProcess.createPausedProcessResult(ChannelBusinessErrorEnum.CREDIT_HANDLER_CREDIT_APPLY_ERROR.getMsg());
    }
    if (StringUtils.isNotBlank(resp.getErrorCode())) {
      submitStatusEnum = SubmitStatusEnum.FAIL;
      updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), null, submitStatusEnum, resp.getReturnMessage(), ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_ERROR.getCode());
      return AbstractBizFlowProcess.createErrorProcessResult(resp.getReturnMessage());
    }
    submitStatusEnum = creditConverter.convertApplyResult(resp);
    if (SubmitStatusEnum.FAIL == submitStatusEnum) {
      updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), null, submitStatusEnum, resp.getReturnMessage(), ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_ERROR.getCode());
      return AbstractBizFlowProcess.createErrorProcessResult(resp.getReturnMessage());
    } else if (SubmitStatusEnum.SUBMIT_SUCCESS == submitStatusEnum) {
      // 下游异常，重试
      updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), null, submitStatusEnum, resp.getReturnMessage(), ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode());
      return AbstractBizFlowProcess.createPausedProcessResult(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getMsg());
    } else if (SubmitStatusEnum.AUDITING == submitStatusEnum) {
      updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), null, submitStatusEnum, submitStatusEnum.getDesc(), ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode());
      return AbstractBizFlowProcess.createSuccessProcessResult();
    } else if (SubmitStatusEnum.ACCEPTED == submitStatusEnum) {
      updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), null, submitStatusEnum, submitStatusEnum.getDesc(), null);
      return AbstractBizFlowProcess.createSuccessProcessResult();

    }
    return AbstractBizFlowProcess.createSuccessProcessResult();
  }


  public SubmitStatusEnum getApplyResultStatus(String channel, String applyNo) {
    UserApplyLog userApplyLog = queryUserApplyLogByApplyNo(channel, applyNo);
    return EnumUtil.fromString(SubmitStatusEnum.class, userApplyLog.getStatus());

  }

  public UserApplyLog findUserApplyLog(String channel, String applyNo) {
    return userApplyLogRepo.findOneByApplyNo(channel, applyNo);
  }
}
