package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：借款-初始化流水信息
 *
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class SaveApplyRecordProcess extends BaseProcess<LendContext> {

  @Autowired
  private LendDbService lendDbService;

  @Resource
  private ConfigIntegrationService configIntegrationService;

  @Override
  public String getName() {
    return "借款-初始化流水信息";
  }

  /**
   * 初始化流水信息
   */
  @Override
  public ProcessResult process(ProcessContext<LendContext> processContext,
                               LendContext context) {
    LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
    // 初始化配置
    ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(context.getChannel());
    context.setConfigBo(channelConfigBo);
    // 保存记录
    lendDbService.updateOrSaveLendOrderInfo(lendApplyInfoBo);
    return createSuccessProcessResult();
  }

  @Override
  protected void handExceptionBizStatus(LendContext context, Exception exception) {
    LendApplyInfoBo bizData = context.getLendApplyInfoBo();
    bizData.setErrorEnum(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL);
    bizData.setErrorMessage("保存请求记录异常");
  }

  @Override
  protected void handCjjServerExceptionBizStatus(LendContext context, CjjServerException exception) {
    LendApplyInfoBo bizData = context.getLendApplyInfoBo();
    bizData.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
    bizData.setErrorMessage(exception.getMessage());
  }


}
