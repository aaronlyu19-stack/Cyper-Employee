package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessExtendFacts;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.imagedata.ImageDataService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 提审初始化
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class ZhxInitProcess extends BaseZhxLendApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private LendRecordService lendRecordService;
    /**
     * 1.加载渠道配置(撞库 + 进件)
     * 3.进件资料校验(注解 + 代码)
     * 4.构建撞库子流程上下文
     * 5.初始化进件记录
     *
     * @param processContext     业务流上下文
     * @param zhxLendApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        // 资料校验
        ValidateUtil.validate(zhxLendApplyContext);
        final CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        // 初始化进件记录
        creditApplyService.initCreditApplyRecord(creditApplyBO);
        // 保存初始化借款记录
        lendRecordService.initLendRecord(lendSubmitBO);
        return handleProcess(zhxLendApplyContext);
    }

    @Override
    protected void handException(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext, Exception exception) {
    }


    @Override
    public String getName() {
        return "提审初始化";
    }
}
