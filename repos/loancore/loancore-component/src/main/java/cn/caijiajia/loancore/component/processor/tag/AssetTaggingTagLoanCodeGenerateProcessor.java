package cn.caijiajia.loancore.component.processor.tag;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.component.service.tag.AbstractTagHandler;
import cn.caijiajia.loancore.component.service.tag.TagHandlerFactory;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 打标交易码生成
 *
 * @description: AssetTaggingTagLoanCodeGenerateProcessor
 * @author: zfl
 * @create: 2025-08-29 18:33
 **/
@Slf4j
@Component
public class AssetTaggingTagLoanCodeGenerateProcessor extends BaseTagProcessor<TagContext> {
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(TagContext context) {
        // 账务码配置
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        // 事件账务码映射配置
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        LoanEventMappingConfig loanEventMappingConfig = loanEventMappingConfigMap.get(loanEventEnum(context));
        AbstractTagHandler jointManager = TagHandlerFactory.getJointManager(context.getTagKind());
        // 变动明细
        LoanChangeBO loanChangeBO = jointManager.transferChangeBOMap(context.getLoan(), context.getTermMap(),
                context.getCurrentTermMap(), context.getTermTagMap(), context.getCurrentTermTagMap());
        // 生成还款相关账务码
        List<LoanCodeDO> loanCodeDOS = LoanCodeUtils.generateTagLoanCodes(loanChangeBO, context,
                loanCodeConfigMap, loanEventMappingConfig);
        context.setLoanCodeDOS(loanCodeDOS);
        context.setLoanChangeBO(loanChangeBO);
        context.setLoanCodeConfigMap(loanCodeConfigMap);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 获取事件
     *
     * @param context 上下文
     * @return LoanEventEnum
     */
    protected LoanEventEnum loanEventEnum(TagContext context) {
        context.setLoanEvent(LoanEventEnum.TAG);
        return context.getLoanEvent();
    }
}
