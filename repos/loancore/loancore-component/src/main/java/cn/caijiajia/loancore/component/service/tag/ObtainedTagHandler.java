package cn.caijiajia.loancore.component.service.tag;

/**
 * 获取标打标处理器
 * @description: ObtainedTagHandler
 * @author: zfl
 * @create: 2025-08-21 16:59
 **/

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 获取打标处理器
 */
@Component
public class ObtainedTagHandler extends AbstractTagHandler{
    @Autowired
    private Configs configs;

    /**
     * 个性化校验
     * @param context 上下文
     */
    @Override
    protected void checkByTagKind(TagContext context){
        // 满足代偿/回购条件校验

    }

    @Override
    public void doProcessByTagKind(TagContext context) {
        LoanBO loan = context.getLoan();
        AssetTaggingBo assetTaggingBo = context.getAssetTaggingBo();
        Map<String, TermBO> termMap = context.getCurrentTermMap();
        Map<String, String> ownedOrgMapping = configs.getOwnedOrgMapping();
        assetTaggingBo.getAssetTaggingList().forEach(termTaggingBo -> {
            TermBO termBO = termMap.get(termTaggingBo.getTermId());
            termBO.setCompensated(CompensateStatus.Y);
            // 归属主体变更(背景，台账归属主体已经定义，和反担保公司担保公司不一致，需要映射)
            ExceptionUtils.checkArgument(StringUtils.isNotEmpty(loan.getGuaranteeCompanyCode()),"担保公司不能为空");
            String ownedOrg = loan.getReverseGuarantee() == Indicator.Y ? loan.getReverseGuaranteeCompany() : loan.getGuaranteeCompanyCode();
            if(MapUtils.isNotEmpty(ownedOrgMapping) && StringUtils.isNotEmpty(ownedOrgMapping.get(ownedOrg))){
                ownedOrg = ownedOrgMapping.get(ownedOrg);
            }
            termBO.setOwnedOrg(ownedOrg);
        });
    }

    @Override
    public TagKind getTagKind() {
        return TagKind.O;
    }

}
