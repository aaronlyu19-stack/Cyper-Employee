package cn.caijiajia.loancore.component.processor.tag;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanTagBo;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.bo.tag.TermTaggingBo;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.tag.AbstractTagHandler;
import cn.caijiajia.loancore.component.service.tag.TagHandlerFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 资产打标数据加载和校验
 * @description: AssetTaggingConfigProcessor
 * @author: zfl
 * @create: 2025-08-21 10:15
 **/

@Slf4j
@Component
public class AssetTaggingLoadAndCheckProcessor extends BaseTagProcessor<TagContext> {

    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private ConfigsProxy configsProxy;
    @Override
    protected ExecuteStatus doProcess(TagContext context) {
        AssetTaggingBo assetTaggingBo = context.getAssetTaggingBo();
        final String uid = assetTaggingBo.getUid();
        final String billNo = assetTaggingBo.getBillNo();
        List<TermTaggingBo> assetTaggingList = assetTaggingBo.getAssetTaggingList();
        TermTaggingBo termTaggingBo = assetTaggingList.get(0);
        TagType tagType = termTaggingBo.getTagType();
        TagKind tagKind = termTaggingBo.getTagKind();
        // 设置标签分组
        context.setTagKind(tagKind);
        // 设置标签类型
        context.setTagType(tagType);
        // 加载订单
        LoanBO loanBO = loanQueryService.loadLoanBo(uid, billNo);
        ExceptionUtils.checkArgument(loanBO != null, "订单不存在:"+billNo);
        context.setLoan(loanBO);
        // 加载分期
        List<TermBO> termBOS = termQueryService.loadTerm(uid, billNo);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termBOS), "分期不存在:"+billNo);
        context.setTermMap(termBOS);
        // 加载标签
        LoanTagBo loanTagBo = loanQueryService.loadLoanTagBo(uid, billNo);
        context.setLoanTagBo(loanTagBo);
        // 加载分期标签
        List<String> termIds = assetTaggingBo.getTermIds();
        List<TermTagBo> termTags = termQueryService.loadTermTagByTermIds(uid, termIds);
        context.setTermTagMap(termTags);
        // ~ 标签执行前校验
        AbstractTagHandler jointManager = TagHandlerFactory.getJointManager(tagKind);
        // ~ 加载配置
        Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = configsProxy.getLoanEventMappingConfigMap();
        context.setLoanEventMappingConfigMap(loanEventMappingConfigMap);
        jointManager.check(context);
        return ExecuteStatus.CONTINUE;
    }

}
