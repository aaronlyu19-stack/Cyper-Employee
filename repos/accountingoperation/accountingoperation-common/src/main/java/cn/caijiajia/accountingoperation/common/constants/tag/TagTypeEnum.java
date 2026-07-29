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
 * @date 2023-09-13 15:04
 */
@AllArgsConstructor
@Getter
public enum TagTypeEnum {

    PRE_SOLD("normal",null,"待出让"),
    PRE_SOLD_REVERT("revert",PRE_SOLD,"待出让撤销"),
    LITIGATION("normal",null,"诉讼中"),
    LITIGATION_REVERT("revert",LITIGATION,"诉讼中撤销"),
    ADJUDICATED("normal",null,"已判决"),
    ADJUDICATED_REVERT("revert",ADJUDICATED,"已判决撤销"),
    PRE_ABS("normal",null,"ABS预打标"),
    PRE_ABS_REVERT("revert",PRE_ABS,"ABS预打标撤销"),
    FPN("normal",null,"赋强公证"),
    FPN_REVERT("revert",FPN,"赋强公证撤销"),

    FPN_ADJUST("normal",null,"赋强公证调整"),
    FPN_ADJUST_REVERT("revert",FPN_ADJUST,"赋强公证调整撤销"),
    FPN_NEGOTIATE("normal",null,"赋强公证协商还款"),
    FPN_NEGOTIATE_REVERT("revert",FPN_NEGOTIATE,"赋强公证协商还款撤销"),
    FPN_NO_URGE("normal",null,"赋强公证停催"),
    FPN_NO_URGE_REVERT("revert",FPN_NO_URGE,"赋强公证停催撤销"),

    SOLD("normal",null,"出让"),
    SOLD_REVERT("revert",SOLD,"出让撤销"),
    ABS("normal",null,"ABS"),
    ABS_REVERT("revert",ABS,"ABS撤销"),
    MORTGAGE("normal",null,"抵押"),
    RELEASE_MORTGAGE("revert",MORTGAGE,"解抵押"),
    LITIGATION_FINISH("normal",null,"诉讼完成"),
    FPN_END("normal",null,"赋强公证已结案"),
    FPN_FAIL("revert",FPN_END,"赋强公证执行失败"),

    COMPENSATE("normal",null,"代偿"),
    COMPENSATE_REVERT("revert",COMPENSATE,"代偿撤销"),
    BUYBACK("normal",null,"回购"),
    BUYBACK_REVERT("revert",BUYBACK,"回购撤销"),
    TRANSFER("normal",null,"受让"),
    TRANSFER_REVERT("revert",TRANSFER,"受让撤销"),

    OUT_TABLE("normal",null,"已核销"),
    OUT_TABLE_REVERT("revert",OUT_TABLE,"已核销撤销"),
    BELONG("normal",null,"归属"),
    BELONG_REVERT("revert",BELONG,"归属撤销");

    private String key;
    private TagTypeEnum originTag;
    private String desc;

    public static List<String> getRevertEnumList(){
        List<String> enumList = new ArrayList<>();
        for(TagTypeEnum enumTemp : EnumUtils.getEnumList(TagTypeEnum.class)) {
            if(enumTemp.getKey().equals("revert")){
                enumList.add(enumTemp.name());
            }
        }
        return enumList;
    }

    public static List<String> getTagEnumList(){
        List<String> enumList = new ArrayList<>();
        for(TagTypeEnum enumTemp : EnumUtils.getEnumList(TagTypeEnum.class)) {
            if(enumTemp.getKey().equals("normal")){
                enumList.add(enumTemp.name());
            }
        }
        return enumList;
    }

    public static final Set<TagTypeEnum> STOP_INTEREST = Sets.newHashSet(TagTypeEnum.SOLD);

    public static final Set<String> FPN_SET = Sets.newHashSet(TagTypeEnum.FPN_ADJUST.name(), FPN_NEGOTIATE.name(), FPN_NO_URGE.name());
}
