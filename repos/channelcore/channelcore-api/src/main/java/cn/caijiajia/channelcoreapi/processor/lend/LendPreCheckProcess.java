package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendExtendInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 借款前置检查
 *
 * @author liuchenglong
 * @date 2025-02-19 15:15
 */
@Slf4j
@Service
public class LendPreCheckProcess extends BaseLendSubmitProcess {

    @Autowired
    private LendCheckService lendCheckService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        final LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        LendCheckBO lendCheckBO = LendMapping.INSTANCE.convertToLendCheckBO(lendSubmitBO);
        // 借款前置检查
        LendCheckResultBO lendCheckResultBO = lendCheckService.lendSubmitFrontCheck(lendCheckBO);
        log.info("借款前置检查结果：{}", JSON.toJSONString(lendCheckResultBO));
        // 验证检查结果
        ValidateUtil.checkArgument(lendCheckResultBO.isPass(), ResponseEnum.LEND_CHECK_ERROR, lendCheckResultBO.getMsg());
        // 增加可以额度扩展字段-特征输入项需要
        final LendExtendInfo extendInfo = Optional.ofNullable(lendSubmitBO.getExtendInfo()).orElse(new LendExtendInfo());
        extendInfo.setAvailableLimit(lendCheckResultBO.getAvailableLimit());
        extendInfo.setCreditLimit(lendCheckResultBO.getCreditLimit());
        lendSubmitBO.setExtendInfo(extendInfo);
        // 检查权益token是否存在，不存在的话取最新试算结果
        if (Indicator.isTrue(lendSubmitBO.getChooseEquity())) {
            lendCheckService.checkAndQueryRightInfo(lendSubmitBO);
        }
        super.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "借款前置检查";
    }
}