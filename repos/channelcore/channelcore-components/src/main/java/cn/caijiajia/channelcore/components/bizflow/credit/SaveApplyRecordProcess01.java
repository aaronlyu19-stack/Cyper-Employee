package cn.caijiajia.channelcore.components.bizflow.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：授信-初始化流水信息
 *
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class SaveApplyRecordProcess01 extends BaseProcess<CreditContext> {

  @Autowired
  private CreditDbService creditDbService;

  @Resource
  private ConfigIntegrationService configIntegrationService;

  @Override
  public String getName() {
    return "授信-初始化流水信息";
  }

  /**
   * 处理授信审核处理中
   */
  @Override
  public ProcessResult process(ProcessContext<CreditContext> processContext,

                               CreditContext creditContext) {
    ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(creditContext.getChannel());
    creditContext.setConfigBo(channelConfigBo);
    creditDbService.saveApplyLog(creditContext.getCreditApplyInfoBo());
    // return createPausedProcessResult("异步返回请求结果");
    return createSuccessProcessResult();
  }

  @Override
  protected ProcessResult idempotent(ProcessContext<CreditContext> processContext, CreditContext context) {
    UserApplyLog userApplyLog = creditDbService.queryUserApplyLog(context.getChannel(), context.getApplyNo());
    return userApplyLog != null ? createSuccessProcessResult() : null;

  }

  @Override
  protected void handExceptionBizStatus(CreditContext context, Exception exception) {
    CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
    bizData.setErrorEnum(ChannelBusinessErrorEnum.CREDIT_ERROR);
    bizData.setErrorMessage("保存请求记录异常");
  }

  @Override
  protected void handCjjServerExceptionBizStatus(CreditContext context, CjjServerException exception) {
    CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
    bizData.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
    bizData.setErrorMessage("保存请求记录异常");
  }


}
