package cn.sunline.feignclient.constants;

import cn.caijiajia.loan.common.constants.TagTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

import static cn.caijiajia.loan.common.constants.TagTypeEnum.*;


/**
 * 资产打标-标签类型
 *
 * @author wangtaotao
 * @date 2020/4/28
 */
@AllArgsConstructor
@Getter
public enum AssetTagEnum {

    // 待出让
    PRE_SOLD_LOAN_CORE("PRE_SOLD", TagKindEnum.PROCESS, PRE_SOLD),
    // 诉讼中
    LITIGATION_LOAN_CORE("LITIGATION", TagKindEnum.PROCESS, LITIGATION),
    // 已判决
    ADJUDICATED_LOAN_CORE("ADJUDICATED", TagKindEnum.PROCESS, ADJUDICATED),
    // ABS预打标
    PRE_ABS_LOAN_CORE("PRE_ABS", TagKindEnum.PROCESS, PRE_ABS),
    // ABS
    ABS_LOAN_CORE("ABS", TagKindEnum.HANDLER, ABS),
    // 出让
    SOLD_LOAN_CORE("SOLD", TagKindEnum.HANDLER, SOLD),
    // ABS撤销
    ABS_REVERT_LOAN_CORE("ABS_REVERT", TagKindEnum.HANDLER, ABS_REVERT),

    ;
    /**
     * loancore标签类型
     */
    private String tagType;
    /**
     * loancore标签种类
     * P:过程标
     * H:处置标
     */
    private TagKindEnum tagKind;
    /**
     * loan标签类型
     */
    private TagTypeEnum tagTypeEnum;

    /**
     * 根据loan标签类型获取loancore标签类型
     *
     * @param tagTypeEnum loan标签类型
     * @return loancore标签类型
     */
    public static AssetTagEnum getTagTypeByEnum(TagTypeEnum tagTypeEnum) {
        return Arrays.stream(AssetTagEnum.values())
                .filter(assetTagEnum -> assetTagEnum.tagTypeEnum.equals(tagTypeEnum))
                .findFirst().orElse(null);
    }

    /**
     * 根据loancore标签类型获取loan标签类型
     *
     * @param tagType
     * @return
     */
    public static TagTypeEnum getTagTypeEnum(String tagType) {
        return Arrays.stream(AssetTagEnum.values())
                .filter(assetTagEnum -> assetTagEnum.getTagType().equals(tagType))
                .map(AssetTagEnum::getTagTypeEnum)
                .findFirst().orElse(null);
    }

    /**
     * 判断loancore标签是不是过程标
     *
     * @param tagType
     * @return
     */
    public static boolean isProcessTag(String tagType) {
        return Arrays.stream(AssetTagEnum.values())
                .filter(assetTagEnum -> assetTagEnum.getTagType().equals(tagType))
                .map(assetTagEnum -> assetTagEnum.getTagKind().equals(TagKindEnum.PROCESS))
                .findFirst().orElse(false);
    }

    /**
     * 判断loancore标签是不是处置标
     *
     * @param tagType
     * @return
     */
    public static boolean isHandlerTag(String tagType) {
        return Arrays.stream(AssetTagEnum.values())
                .filter(assetTagEnum -> assetTagEnum.getTagType().equals(tagType))
                .map(assetTagEnum -> assetTagEnum.getTagKind().equals(TagKindEnum.HANDLER))
                .findFirst().orElse(false);
    }

    /**
     * 判断标签是否已结算(出让或者待出让)
     *
     * @param tagType
     * @return
     */
    public static boolean isPayOff(String tagType) {
        return Arrays.stream(AssetTagEnum.values())
                .filter(assetTagEnum -> PRE_SOLD_LOAN_CORE.equals(assetTagEnum))
                .filter(assetTagEnum -> SOLD_LOAN_CORE.equals(assetTagEnum))
                .filter(assetTagEnum -> assetTagEnum.getTagType().equals(tagType))
                .map(assetTagEnum -> assetTagEnum.getTagKind().equals(TagKindEnum.HANDLER))
                .findFirst().orElse(false);
    }

}
