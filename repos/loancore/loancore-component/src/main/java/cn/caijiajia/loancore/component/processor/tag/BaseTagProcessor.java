package cn.caijiajia.loancore.component.processor.tag;

import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseFeeFunctionProcessor;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import org.apache.commons.collections4.MapUtils;

import java.util.ArrayList;

/**
 * 标签处理器
 * @param <T> 处理器上下文
 * @author flz
 * @date 2025/8/20
 */
public abstract class BaseTagProcessor <T extends TagContext> extends BaseFeeFunctionProcessor<T> {
    @Override
    protected void doSnapshot(T context) {
        context.getSnapshotTermMap().put(this.processName(), LoanQueryMapper.INSTANCE.snapshotTermBOList(MapUtils.isEmpty(context.getCurrentTermMap()) ? new ArrayList<>() : new ArrayList<>(context.getCurrentTermMap().values())));
    }
}
