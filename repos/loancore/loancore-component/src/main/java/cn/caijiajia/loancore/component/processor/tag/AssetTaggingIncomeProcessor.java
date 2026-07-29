package cn.caijiajia.loancore.component.processor.tag;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.component.service.tag.AbstractTagHandler;
import cn.caijiajia.loancore.component.service.tag.TagHandlerFactory;
import cn.caijiajia.loancore.repository.TagRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.TagDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 打标入账
 * @description: AssetTaggingIncomeGenerateProcessor
 * @author: zfl
 * @create: 2025-09-01 10:54
 **/

@Component
public class AssetTaggingIncomeProcessor extends BaseTagProcessor<TagContext> {

    @Autowired
    private TagRepositoryProxy tagRepositoryProxy;
    @Override
    protected ExecuteStatus doProcess(TagContext context) {
        // 个性化打标操作
        AbstractTagHandler jointManager = TagHandlerFactory.getJointManager(context.getTagKind());
        TagDTO tagDTO = jointManager.tagIncome(context);
        tagRepositoryProxy.tagIncome(tagDTO);
        return ExecuteStatus.CONTINUE;
    }
}
