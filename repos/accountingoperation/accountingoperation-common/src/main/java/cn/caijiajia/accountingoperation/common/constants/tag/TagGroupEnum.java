package cn.caijiajia.accountingoperation.common.constants.tag;

import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author maxinyu
 * @description:
 * @date 2023-09-13 15:06
 */
@AllArgsConstructor
@Getter
public enum TagGroupEnum {

    PROCESS("过程标", Sets.newHashSet(TagTypeEnum.PRE_SOLD, TagTypeEnum.PRE_SOLD_REVERT, TagTypeEnum.LITIGATION, TagTypeEnum.LITIGATION_REVERT, TagTypeEnum.ADJUDICATED, TagTypeEnum.ADJUDICATED_REVERT, TagTypeEnum.PRE_ABS, TagTypeEnum.PRE_ABS_REVERT, TagTypeEnum.FPN, TagTypeEnum.FPN_REVERT,
            TagTypeEnum.FPN_ADJUST, TagTypeEnum.FPN_ADJUST_REVERT, TagTypeEnum.FPN_NEGOTIATE, TagTypeEnum.FPN_NEGOTIATE_REVERT, TagTypeEnum.FPN_NO_URGE, TagTypeEnum.FPN_NO_URGE_REVERT)),
    HANDLE("处置标", Sets.newHashSet(TagTypeEnum.SOLD, TagTypeEnum.SOLD_REVERT, TagTypeEnum.ABS, TagTypeEnum.ABS_REVERT, TagTypeEnum.MORTGAGE, TagTypeEnum.RELEASE_MORTGAGE, TagTypeEnum.LITIGATION_FINISH, TagTypeEnum.FPN_END, TagTypeEnum.FPN_FAIL)),
    OBTAIN("获取标", Sets.newHashSet(TagTypeEnum.COMPENSATE, TagTypeEnum.COMPENSATE_REVERT, TagTypeEnum.BUYBACK, TagTypeEnum.BUYBACK_REVERT, TagTypeEnum.TRANSFER, TagTypeEnum.TRANSFER_REVERT)),
    OUT_TABLE("核销标", Sets.newHashSet(TagTypeEnum.OUT_TABLE, TagTypeEnum.OUT_TABLE_REVERT)),
    BELONG("归属标", Sets.newHashSet(TagTypeEnum.BELONG, TagTypeEnum.BELONG_REVERT));

    private String desc;
    private Set<TagTypeEnum> tagTypes;

    public static List<String> getTagGroupEnumList(String group){
        List<String> enumList = new ArrayList<>();
        for(TagGroupEnum enumTemp : EnumUtils.getEnumList(TagGroupEnum.class)) {
            if(enumTemp.name().equals(group)){
                Set<TagTypeEnum> tagTypes = enumTemp.getTagTypes();
                for (TagTypeEnum tagType : tagTypes) {
                    if(tagType.getKey().equals("normal")){
                        enumList.add(tagType.name());
                    }
                }
            }
        }
        return enumList;
    }

    public static TagGroupEnum getTagGroupEnum(TagTypeEnum tagTypeEnum) {
        for(TagGroupEnum enumTemp : EnumUtils.getEnumList(TagGroupEnum.class)) {
            Set<TagTypeEnum> tagTypes = enumTemp.getTagTypes();
            if (tagTypes.contains(tagTypeEnum))
                return enumTemp;
        }
        return null;
    }

}
