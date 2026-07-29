package cn.caijiajia.loancore.component.service.tag;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.bo.tag.TermTaggingBo;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.enums.TagProcessorType;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 信贷打标相关服务
 * @description: TagService
 * @author: zfl
 * @create: 2025-09-05 17:59
 **/

@Service
public class TagService {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private ProcessorChain processorChain;
    /**
     * 打标入账
     *
     * @param assetTaggingBo 打标对象
     */
    @DistLock(lockKeyPreFix = "loancore:tagIncome:", lockKey = {"#repayBO.uid"})
    public void tagIncome (AssetTaggingBo assetTaggingBo) {
        TermTaggingBo termTaggingBo = assetTaggingBo.getAssetTaggingList().get(0);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        TagContext context = new TagContext();
        context.setBizSerial(assetTaggingBo.getBatchNo());
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setTagTime(DateUtil.toLocalDateTime(termTaggingBo.getTagTime()));
        context.setTagKind(termTaggingBo.getTagKind());
        context.setTagType(termTaggingBo.getTagType());
        context.setLoanEvent(LoanEventEnum.TAG);
        context.setAssetTaggingBo(assetTaggingBo);

        // 执行调用处理器链
        processorChain.doProcess(context, TagProcessorType.getProcessorList());
    }
}
