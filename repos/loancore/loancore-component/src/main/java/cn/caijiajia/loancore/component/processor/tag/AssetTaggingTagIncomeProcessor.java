package cn.caijiajia.loancore.component.processor.tag;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.component.service.tag.AbstractTagHandler;
import cn.caijiajia.loancore.component.service.tag.TagHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * AssetTaggingTagIncomeProcessor
 * @description: AssetTaggingTagIncomeProcessor
 * @author: zfl
 * @create: 2025-08-22 14:15
 **/
@Slf4j
@Component
public class AssetTaggingTagIncomeProcessor extends BaseTagProcessor<TagContext> {
    @Override
    protected ExecuteStatus doProcess(TagContext context) {
        Map<String, TermBO> termMap = context.getTermMap();
        Map<String, TermTagBo> termTagMap = context.getTermTagMap();
        // 深拷贝当前分期
        final Map<String, TermBO> currentTermMap = LoanQueryMapper.INSTANCE.snapshotSignleTermMap(termMap);
        Map<String, TermTagBo> currentTermTagBoMap = LoanQueryMapper.INSTANCE.snapshotTermTagMap(termTagMap);
        context.setCurrentTermMap(currentTermMap).setCurrentTermTagMap(currentTermTagBoMap);
        // 个性化打标操作
        AbstractTagHandler jointManager = TagHandlerFactory.getJointManager(context.getTagKind());
        jointManager.doProcess(context);
        return ExecuteStatus.CONTINUE;
    }
}
