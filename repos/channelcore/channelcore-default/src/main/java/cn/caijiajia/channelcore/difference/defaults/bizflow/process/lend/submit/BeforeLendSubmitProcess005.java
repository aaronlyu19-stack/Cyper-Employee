package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/10/26 16:02
 */
@Slf4j
@Component("beforeLendSubmitProcess005")
public class BeforeLendSubmitProcess005 extends BaseChannelProcess {

    @Autowired
    private List<IBeforeLendSubmitService> beforeLendSubmitServiceList;

    @Resource
    private ConfigsUtil configsUtil;

    @Resource
    private ILendBasicService lendBasicService;


    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        LendParams lendParams = bizContext.getLendParams();
        String lendSubmitTimes = FactsUtils.getFactsString(processContext.getFacts(), BizFact.LEND_SUBMIT_TIMES.getCode());
        int submitTimes = (StringUtils.isNotBlank(lendSubmitTimes) ? Integer.parseInt(lendSubmitTimes) : 0) + 1;
        processContext.getFacts().put(BizFact.LEND_SUBMIT_TIMES.getCode(), String.valueOf(submitTimes));
        //贷中补件或贷中绑卡保存代扣协议
        IBeforeLendSubmitService iBeforeLendSubmitService = null;
        for (int i = 0; (beforeLendSubmitServiceList != null
                && i < beforeLendSubmitServiceList.size()); i++) {
            if (lendParams.getChannel().equals(beforeLendSubmitServiceList.get(i).getCreditChannel())) {
                iBeforeLendSubmitService = beforeLendSubmitServiceList.get(i);
                break;
            }
        }
        if (iBeforeLendSubmitService == null) {
            log.info("借款提交未匹配实现类.channel:{}", lendParams.getChannel());
            return createSuccessProcessResult();
        }
        log.info("开始异步借款提交处理:{}", JSON.toJSON(lendParams));
        // 借款前贷中补件
        iBeforeLendSubmitService.beforeLendSubmit(lendParams);
        processContext.getFacts().put(BizFact.LEND_SUBMIT_TIMES.getCode(), String.valueOf(0));
        return createSuccessProcessResult();
    }

    @Override
    @SneakyThrows
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        LendParams lendParams = bizContext.getLendParams();
        String lendSubmitTimes = FactsUtils.getFactsString(processContext.getFacts(), BizFact.LEND_SUBMIT_TIMES.getCode());
        int submitTimes = (StringUtils.isNotBlank(lendSubmitTimes) ? Integer.parseInt(lendSubmitTimes) : 0) + 1;
        log.warn("innerSerial:{},submitTimes:{},贷中补件流程出错：{}", lendParams.getInnerSerial(), submitTimes, e);
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendParams.getChannel());
        Integer lendSubmitMaxTimes = channelConfig.getLendConfig().getLendSubmitMaxTimes();
        if (submitTimes >= (Objects.nonNull(lendSubmitMaxTimes) ? lendSubmitMaxTimes : 5)) {
            log.info("贷中补件达到最大次数.innerSerial={}, channel={}", lendParams.getInnerSerial(), lendParams.getChannel());

            // 更新借款提交失败
            lendBasicService.handleLendOrderAndExtSubmitFail(lendParams.getSerial(),lendParams.getChannel(),
                    StringUtils.substring(e.getMessage(), 0, 100), lendParams.getInnerSerial(),
                    StringUtils.defaultIfBlank(lendParams.getExtInfo(), "{}"));

            // 推送审核状态
            lendBasicService.lendAuditResultNotify(lendParams.getSerial(), lendParams.getChannel());

            return createSuccessProcessResult();
        }
        throw e;
    }



    @Override
    public String getName() {
        return "贷中补件";
    }
}
