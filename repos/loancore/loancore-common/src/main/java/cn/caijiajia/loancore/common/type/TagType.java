package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * <pre>
 * 标签类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/12/1
 */
@Getter
@AllArgsConstructor
public enum TagType {

    /**
     * 预出让
     */
    PRE_SOLD("待出让", true, null, TagKind.P, false, false),
    /**
     * 预出让撤销
     */
    PRE_SOLD_REVERT("待出让撤销", true, Lists.newArrayList(PRE_SOLD), TagKind.P, false, true),
    /**
     * 诉讼中
     */
    LITIGATION("诉讼中", false, null, TagKind.P, false, false),
    /**
     * 诉讼中撤销
     */
    LITIGATION_REVERT("诉讼中撤销", false, Lists.newArrayList(LITIGATION), TagKind.P, false, true),
    /**
     * 已判决
     */
    ADJUDICATED("已判决", false, null, TagKind.P, false, false),
    /**
     * 已判决撤销
     */
    ADJUDICATED_REVERT("已判决撤销", false, Lists.newArrayList(ADJUDICATED), TagKind.P, false, true),
    /**
     * ABS预打标
     */
    PRE_ABS("ABS预打标", false, null, TagKind.P, false, false),
    /**
     * ABS预打标撤销
     */
    PRE_ABS_REVERT("ABS预打标撤销", false, Lists.newArrayList(PRE_ABS), TagKind.P, false, true),
    /**
     * 赋强公证调整
     */
    FPN_ADJUST("赋强公证调整", false, null, TagKind.P, true, false),
    /**
     * 赋强公证调整撤销
     */
    FPN_ADJUST_REVERT("赋强公证调整撤销", false, Lists.newArrayList(FPN_ADJUST), TagKind.P, false, true),
    /**
     * 赋强公证协商还款
     */
    FPN_NEGOTIATE("赋强公证协商还款", false, null, TagKind.P, true, false),
    /**
     * 赋强公证协商还款撤销
     */
    FPN_NEGOTIATE_REVERT("赋强公证协商还款撤销", false, Lists.newArrayList(FPN_NEGOTIATE), TagKind.P, false, true),
    /**
     * 赋强公证停催
     */
    FPN_NO_URGE("赋强公证停催", false, null, TagKind.P, true, false),
    /**
     * 赋强公证停催撤销
     */
    FPN_NO_URGE_REVERT("赋强公证停催撤销", false, Lists.newArrayList(FPN_NO_URGE), TagKind.P, false, true),
    /**
     * 出让
     */
    SOLD("出让", true, Lists.newArrayList(PRE_SOLD), TagKind.H, false, false),
    /**
     * 出让撤销
     */
    SOLD_REVERT("出让撤销", false, Lists.newArrayList(SOLD), TagKind.H, false, true),
    /**
     * ABS
     */
    ABS("ABS", true, null, TagKind.H, false, false),
    /**
     * 出让撤销
     */
    ABS_REVERT("ABS撤销", false, Lists.newArrayList(ABS), TagKind.H, false, true),
    /**
     * 抵押
     */
    MORTGAGE("抵押", true, null, TagKind.H, false, false),
    /**
     * 抵押撤销
     */
    MORTGAGE_REVERT("抵押撤销", false, Lists.newArrayList(MORTGAGE), TagKind.H, false, true),
    /**
     * 解抵押
     */
    RELEASE_MORTGAGE("解抵押", true, null, TagKind.H, false, false),
    /**
     * 解抵押撤销
     */
    RELEASE_MORTGAGE_REVERT("解抵押撤销", false, Lists.newArrayList(RELEASE_MORTGAGE), TagKind.H, false, true),
    /**
     * 诉讼完成
     */
    LITIGATION_FINISH("诉讼完成", false, null, TagKind.H, false, false),
    /**
     * 赋强公证已结案
     */
    FPN_END("赋强公证已结案", false, Lists.newArrayList(FPN_ADJUST, FPN_NEGOTIATE, FPN_NO_URGE), TagKind.H, false, false),
    /**
     * 赋强公证执行失败
     */
    FPN_FAIL("赋强公证执行失败", false, Lists.newArrayList(FPN_ADJUST, FPN_NEGOTIATE, FPN_NO_URGE), TagKind.H, false, false),
    /**
     * 出表
     */
    OUT_TABLE("出表", true, null, TagKind.W, false, false),
    /**
     * 代偿
     */
    COMPENSATE("代偿", false, null, TagKind.O, true, false),
    /**
     * 回购
     */
    BUYBACK("回购", false, null, TagKind.O, true, false),

    ;

    /**
     * 说明
     */
    private final String desc;
    /**
     * 是否状态标签
     */
    private final boolean statusTag;
    /**
     * 标签顺序
     */
    private final List<TagType> afterAt;
    /**
     * 标签类型
     */
    private final TagKind tagKind;
    /**
     * 是否与其他同类型标签互斥
     */
    private final boolean exclusive;
    /**
     * 是否撤销标
     */
    private final boolean revoke;

}
