package cn.caijiajia.accountingoperation.common.constants;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;


import static cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum.*;

@AllArgsConstructor
@Getter
public enum AssetTagEnum {

    // 待出让
    PRE_SOLD_LOAN_CORE("PRE_SOLD", TagKindEnum.PROCESS, PRE_SOLD),
    // 诉讼中
    LITIGATION_LOAN_CORE("LITIGATION", TagKindEnum.PROCESS, LITIGATION),
    // 诉讼中撤销
    LITIGATION_REVERT_LOAN_CORE("LITIGATION_REVERT", TagKindEnum.PROCESS, LITIGATION_REVERT),
    // 已判决
    ADJUDICATED_LOAN_CORE("ADJUDICATED", TagKindEnum.PROCESS, ADJUDICATED),
    // ABS预打标
    PRE_ABS_LOAN_CORE("PRE_ABS", TagKindEnum.PROCESS, PRE_ABS),
    // ABS
    ABS_LOAN_CORE("ABS", TagKindEnum.HANDLER, ABS),
    // 出让
    SOLD_LOAN_CORE("SOLD", TagKindEnum.HANDLER, SOLD),
    // 诉讼完成
    LITIGATION_FINISH_LOAN_CORE("LITIGATION_FINISH", TagKindEnum.HANDLER, LITIGATION_FINISH),
    // ABS撤销
    ABS_REVERT_LOAN_CORE("ABS_REVERT", TagKindEnum.HANDLER, ABS_REVERT),
    // 待出让撤销
    PRE_SOLD_REVERT_LOAN_CORE("PRE_SOLD_REVERT", TagKindEnum.PROCESS, PRE_SOLD_REVERT),
    // 抵押
    MORTGAGE_LOAN_CORE("MORTGAGE", TagKindEnum.HANDLER, MORTGAGE),
    // 解抵押
    RELEASE_MORTGAGE_LOAN_CORE("RELEASE_MORTGAGE", TagKindEnum.HANDLER, RELEASE_MORTGAGE),

    // 赋强公证调整
    FPN_ADJUST_LOAN_CORE("FPN_ADJUST", TagKindEnum.PROCESS, FPN_ADJUST),
    // 赋强公证调整撤销
    FPN_ADJUST_REVERT_LOAN_CORE("FPN_ADJUST_REVERT", TagKindEnum.PROCESS, FPN_ADJUST_REVERT),
    // 赋强公证协商还款
    FPN_NEGOTIATE_LOAN_CORE("FPN_NEGOTIATE", TagKindEnum.PROCESS, FPN_NEGOTIATE),
    // 赋强公证协商还款撤销
    FPN_NEGOTIATE_REVERT_LOAN_CORE("FPN_NEGOTIATE_REVERT", TagKindEnum.PROCESS, FPN_NEGOTIATE_REVERT),
    // 赋强公证停催
    FPN_NO_URGE_LOAN_CORE("FPN_NO_URGE", TagKindEnum.PROCESS, FPN_NO_URGE),
    // 赋强公证停催撤销
    FPN_NO_URGE_REVERT_LOAN_CORE("FPN_NO_URGE_REVERT", TagKindEnum.PROCESS, FPN_NO_URGE_REVERT),
    // 赋强公证已结案
    FPN_END_LOAN_CORE("FPN_END", TagKindEnum.HANDLER, FPN_END),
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
     * @param tagType loan标签类型
     * @return loancore标签类型
     */
    public static AssetTagEnum getTagTypeByEnum(String tagType) {
        return Arrays.stream(AssetTagEnum.values())
                .filter(assetTagEnum -> assetTagEnum.getTagType().equals(tagType))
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