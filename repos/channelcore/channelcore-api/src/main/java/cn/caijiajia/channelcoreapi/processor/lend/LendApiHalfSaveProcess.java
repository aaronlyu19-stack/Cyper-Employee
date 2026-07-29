package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款入口
 *
 * @author liuchenglong
 * @date 2025-02-20 10:53
 */
@Service
public class LendApiHalfSaveProcess extends BaseLendSubmitProcess {

    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private UserService userService;
    @Autowired
    private ChannelConfigService channelConfigService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        LendConfig lendConfig = channelConfigService.getLendConfig(lendSubmitContext.getChannel());
        lendSubmitContext.setLendConfig(lendConfig);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        lendSubmitBO.setProductCode(lendConfig.getProductCode());
        // 保存借款记录
        lendRecordService.saveApiHalfLendRecord(lendSubmitBO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "借款半流程入口";
    }
}
