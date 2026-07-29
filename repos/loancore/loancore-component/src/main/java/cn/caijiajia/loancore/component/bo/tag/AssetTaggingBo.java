package cn.caijiajia.loancore.component.bo.tag;

import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 资产打标对象
 *
 * @description: AssetTaggingBo
 * @author: zfl
 * @create: 2025-08-20 16:54
 **/
@Getter
@Setter
@ToString
public class AssetTaggingBo {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 借据号
     */
    private String billNo;


    /**
     * 资产打标列表
     */
    private List<TermTaggingBo> assetTaggingList;

    /**
     * 打标批次号
     */
    private String batchNo;

    /**
     * 校验资产打标对象
     */
    public void check() {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(uid), "用户uid不能为空");
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(billNo), "借据号不能为空");
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(assetTaggingList), String.format("资产打标列表:%s, 资产打标列表不能为空", assetTaggingList));
        Set<TagType> tagTypes = assetTaggingList.stream().map(TermTaggingBo::getTagType).collect(Collectors.toSet());
        assetTaggingList.forEach(TermTaggingBo::checkTermTaggingBo);
        ExceptionUtils.checkArgument(tagTypes.size() == 1,"单次只支持处理一种标签");
    }

    /**
     * 获取资产标签对应的termId
     * @return termId
     */
    public List<String> getTermIds(){
        return assetTaggingList.stream()
                .map(TermTaggingBo::getTermId)
                .collect(Collectors.toList());
    }
}
