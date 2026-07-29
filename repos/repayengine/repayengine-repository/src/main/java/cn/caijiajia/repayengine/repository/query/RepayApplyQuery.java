package cn.caijiajia.repayengine.repository.query;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：还款申请记录归档查询 Repository 入参 DTO。
 *
 * <p>由于 repayengine-repository 模块不依赖 common/domain，
 * 为避免跨模块耦合，此处使用独立 DTO（字段均为 String/原生类型），
 * 由上层 Service 完成枚举 -> String、stageOrderNo -> repayApplyNo 反查等转换。
 *
 * <p>字段与 RepayApplyServiceImpl.getByDef 原查询条件对齐：
 * <ul>
 *   <li>uid               必填，andUidEqualTo</li>
 *   <li>timeStart/timeEnd 冷存查询必填，andCreateAtBetween</li>
 *   <li>lastId            可选且 &gt;0 时，andIdLessThan</li>
 *   <li>repayTypeList     非空时，andRepayTypeIn</li>
 *   <li>repayStatusList   非空时，andRepayStatusIn（blearMatch 已在 Service 层展开）</li>
 *   <li>repayWayList      非空时，andRepayWayIn</li>
 *   <li>requestSourceList 非空时，andRequestSourceIn</li>
 *   <li>unRequestSourceList 非空时，andRequestSourceNotIn</li>
 *   <li>repayApplyNoList  非空时，andRepayApplyNoIn（stageOrderNo 反查结果或直接指定）</li>
 *   <li>matchNone         true 时表示查询条件已确定无匹配结果</li>
 * </ul>
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Getter
@Setter
public class RepayApplyQuery {

    /** 用户 ID，必填。 */
    private String uid;

    /** 创建时间下界（含），冷存查询必填。 */
    private Date timeStart;

    /** 创建时间上界（含），冷存查询必填。 */
    private Date timeEnd;

    /** 游标分页用，大于 0 时追加 id &lt; lastId 条件，用于向前翻页。 */
    private Long lastId;

    /** 还款类型列表（IN 查询），为空时不作为过滤条件。 */
    private List<String> repayTypeList;

    /** 还款状态列表（IN 查询），为空时不作为过滤条件。 */
    private List<String> repayStatusList;

    /** 还款方式列表（IN 查询），为空时不作为过滤条件。 */
    private List<String> repayWayList;

    /** 请求来源白名单列表（IN 查询），为空时不作为过滤条件。 */
    private List<String> requestSourceList;

    /** 请求来源黑名单列表（NOT IN 查询），为空时不作为过滤条件。 */
    private List<String> unRequestSourceList;

    /**
     * stageOrderNo / stageOrderNoList 经冷热反查并合并后的 repayApplyNo 列表，
     * 或由上层直接指定。空/null 则不追加该条件。
     */
    private List<String> repayApplyNoList;

    /**
     * 是否匹配空结果。
     *
     * <p>用于表达"用户显式传入了某个过滤条件，但该条件经过前置反查后没有任何匹配值"。
     * 例如 stageOrderNo -> repayApplyNoList 反查为空。此时业务语义是无结果，
     * 不能把空集合下传给 Repository 后退化成"不追加过滤条件"。
     */
    private Boolean matchNone;
}
