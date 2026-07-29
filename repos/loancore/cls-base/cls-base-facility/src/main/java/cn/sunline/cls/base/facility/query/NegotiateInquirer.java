package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNegotiateItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 协商还款相关查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/11/21
 */
@Service
public class NegotiateInquirer {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private final QClsNegotiateFlow qClsNegotiateFlow = QClsNegotiateFlow.clsNegotiateFlow;
    private final QClsTermNegotiate qClsTermNegotiate = QClsTermNegotiate.clsTermNegotiate;

    /**
     * 查询订单协商还款流水
     *
     * @param billNo          订单号
     * @param negotiateStatus 协商还款状态
     * @return
     */
    public ClsNegotiateFlow queryClsNegotiateFlow(String billNo, NegotiateStatus negotiateStatus) {
        return new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.billNo.eq(billNo), qClsNegotiateFlow.negotiateStatus.eq(negotiateStatus))
                .fetchFirst();
    }

    /**
     * 查询订单协商还款流水
     * 并按订单分组
     *
     * @param billNos         订单列表
     * @param negotiateStatus 协商还款状态
     * @return
     */
    public Map<String, ClsNegotiateFlow> queryClsNegotiateFlowMap(List<String> billNos, NegotiateStatus negotiateStatus) {
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.billNo.in(billNos), qClsNegotiateFlow.negotiateStatus.eq(negotiateStatus))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsNegotiateFlows)) {
            return clsNegotiateFlows.stream().collect(Collectors.toMap(ClsNegotiateFlow::getBillNo, clsNegotiateFlow -> clsNegotiateFlow));
        }
        return Maps.newHashMap();
    }

    /**
     * 查询订单协商还款流水
     *
     * @param bizSerial 业务流水号
     * @return
     */
    public ClsNegotiateFlow queryClsNegotiateFlow(String bizSerial) {
        return new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.bizSerial.eq(bizSerial))
                .fetchFirst();
    }

    /**
     * 查询订单协商还款流水
     *
     * @param uid 用户id
     * @return
     */
    public List<ClsNegotiateFlow> queryClsNegotiateFlows(String uid) {
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.uid.eq(uid))
                .fetch();
        return CollectionUtils.isNotEmpty(clsNegotiateFlows) ? clsNegotiateFlows : Lists.newArrayList();
    }

    /**
     * 查询订单协商还款流水
     * 并按订单分组
     *
     * @param uids    用户id列表
     * @param billNos 订单列表
     * @return
     */
    public Map<String, List<ClsNegotiateFlow>> queryClsNegotiateFlowMap(Collection<String> uids, List<String> billNos) {
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.uid.in(uids), qClsNegotiateFlow.billNo.in(billNos))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsNegotiateFlows)) {
            return clsNegotiateFlows.stream().collect(Collectors.groupingBy(ClsNegotiateFlow::getBillNo));
        }
        return Maps.newHashMap();
    }

    /**
     * 从ClsNegotiateFlowMap中获取合适的协商还款流水
     * 1. 如果存在协商还款成功的记录,优先选择
     * 2. 不存在协商还款成功,则获取创建时间最新的记录
     *
     * @param billNo
     * @return
     */
    public ClsNegotiateFlow fetchClsNegotiateFlow(String billNo, Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {
        final Optional<List<ClsNegotiateFlow>> clsNegotiateFlowsOptional = MapUtil.getOptional(billNo, negotiateFlowMap);
        return clsNegotiateFlowsOptional.map(clsNegotiateFlows -> {
                    final Optional<ClsNegotiateFlow> clsNegotiateFlowSuccess = clsNegotiateFlows.stream().filter(clsNegotiateFlow -> NegotiateStatus.S.equals(clsNegotiateFlow.getNegotiateStatus())).findFirst();
                    return clsNegotiateFlowSuccess.orElseGet(() -> clsNegotiateFlows.stream().filter(clsNegotiateFlow -> clsNegotiateFlow.getCreatedAt() != null).max(Comparator.comparing(ClsNegotiateFlow::getCreatedAt)).orElse(null));
                })
                .orElse(null);
    }

    /**
     * 获取用户是否存在协商还款中或协商还款成功的记录
     *
     * @param uid 用户id
     * @return
     */
    public boolean existUserNegotiateFlow(String uid) {
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.uid.eq(uid), qClsNegotiateFlow.negotiateStatus.in(NegotiateStatus.negotiateNotTerminalStatus()))
                .fetch();
        return CollectionUtils.isNotEmpty(clsNegotiateFlows);
    }

    /**
     * 检查是否存在协商还款中或协商还款成功的记录
     *
     * @param billNo 订单号
     * @return
     */
    public void checkOrderNegotiateFlow(String billNo) {
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.billNo.eq(billNo), qClsNegotiateFlow.negotiateStatus.in(NegotiateStatus.negotiateNotTerminalStatus()))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsNegotiateFlows)) {
            RespCode.E_999.exception(String.format("借据已协商还款，不能进行处理，借据号：[%s]", billNo));
        }
    }

    /**
     * 检查是否存在协商还款中或协商还款成功的记录
     *
     * @param billNo 订单号
     * @return
     */
    public void checkOrderNegotiateFlow(String billNo, String bizSerial) {
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(qClsNegotiateFlow.billNo.eq(billNo), qClsNegotiateFlow.negotiateStatus.in(NegotiateStatus.negotiateNotTerminalStatus()))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsNegotiateFlows)) {
            if (StringUtils.isNotBlank(bizSerial)) {
                final boolean noneMatch = clsNegotiateFlows.stream().noneMatch(clsNegotiateFlow -> clsNegotiateFlow.getBizSerial().equals(bizSerial));
                if (noneMatch) {
                    RespCode.E_999.exception(String.format("借据已协商还款，不能进行处理，借据号：[%s]", billNo));
                }
                return;
            }
            RespCode.E_999.exception(String.format("借据已协商还款，不能进行处理，借据号：[%s]", billNo));
        }
    }

    /**
     * 查询订单协商还款分期计划
     *
     * @param billNo     订单号
     * @param deleteFlag 删除标识
     * @return
     */
    public List<ClsTermNegotiate> queryLoanClsTermNegotiates(String billNo, String deleteFlag) {
        final List<ClsTermNegotiate> clsTermNegotiates = new JPAQueryFactory(em).selectFrom(qClsTermNegotiate)
                .where(qClsTermNegotiate.billNo.eq(billNo), qClsTermNegotiate.delFlag.eq(StringUtils.defaultIfBlank(deleteFlag, Indicator.N.name())))
                .fetch();
        return CollectionUtils.isNotEmpty(clsTermNegotiates) ? clsTermNegotiates : Lists.newArrayList();
    }

    /**
     * 查询订单协商还款分期计划
     *
     * @param uid        用户id
     * @param deleteFlag 删除标识
     * @return
     */
    public List<ClsTermNegotiate> queryUserClsTermNegotiates(String uid, String deleteFlag) {
        final List<ClsTermNegotiate> clsTermNegotiates = new JPAQueryFactory(em).selectFrom(qClsTermNegotiate)
                .where(qClsTermNegotiate.uid.eq(uid), qClsTermNegotiate.delFlag.eq(StringUtils.defaultIfBlank(deleteFlag, Indicator.N.name())))
                .fetch();
        return CollectionUtils.isNotEmpty(clsTermNegotiates) ? clsTermNegotiates : Lists.newArrayList();
    }

    /**
     * 查询订单协商还款分期计划
     *
     * @param bizSerial  业务流水号
     * @param deleteFlag 删除标识
     * @return
     */
    public List<ClsTermNegotiate> queryClsTermNegotiates(String bizSerial, String deleteFlag) {
        final List<ClsTermNegotiate> clsTermNegotiates = new JPAQueryFactory(em).selectFrom(qClsTermNegotiate)
                .where(qClsTermNegotiate.bizSerial.eq(bizSerial), qClsTermNegotiate.delFlag.eq(StringUtils.defaultIfBlank(deleteFlag, Indicator.N.name())))
                .fetch();
        return CollectionUtils.isNotEmpty(clsTermNegotiates) ? clsTermNegotiates : Lists.newArrayList();
    }

    /**
     * 查询订单协商还款分期计划
     * 并按订单分组
     *
     * @param uids       用户id列表
     * @param billNos    订单列表
     * @param deleteFlag 删除标识
     * @return
     */
    public Map<String, List<ClsTermNegotiate>> queryClsTermNegotiateMap(Collection<String> uids, List<String> billNos, String deleteFlag) {
        final List<ClsTermNegotiate> clsTermNegotiates = new JPAQueryFactory(em).selectFrom(qClsTermNegotiate)
                .where(qClsTermNegotiate.uid.in(uids), qClsTermNegotiate.billNo.in(billNos),
                        qClsTermNegotiate.delFlag.eq(StringUtils.defaultIfBlank(deleteFlag, Indicator.N.name())))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsTermNegotiates)) {
            return clsTermNegotiates.stream().collect(Collectors.groupingBy(ClsTermNegotiate::getBillNo));
        }
        return Maps.newHashMap();
    }
    /**
     * 协商还款逾期撤销日切加载数据
     * 1. 未结清
     * 2. 未撤销
     * 3. 逾期
     *
     * @param processDate 业务时间
     * @return
     */
    public JPAQuery<String> queryOverdueClsTermNegotiate(Date processDate) {
        return new JPAQueryFactory(em)
                .select(qClsTermNegotiate.billNo).distinct()
                .from(qClsTermNegotiate)
                .where(qClsTermNegotiate.termStatus.in(Lists.newArrayList(TermStatus.U, TermStatus.X)),
                        qClsTermNegotiate.delFlag.eq(Indicator.N.name()),
                        qClsTermNegotiate.graceDate.before(processDate))
                ;
    }

    /**
     * 协商还款逾期撤销日切加载数据(分区)
     * 1. 未结清
     * 2. 未撤销
     * 3. 逾期
     *
     * @param processDate   业务时间
     * @param limit         每次处理条数
     * @param shardingTotal 总分区数
     * @param shardingItem  当前分区
     * @return
     */
    public JPAQuery<String> queryOverdueClsTermNegotiate(Date processDate, Integer limit, Integer shardingTotal, Integer shardingItem) {
        return new JPAQueryFactory(em)
                .select(qClsTermNegotiate.billNo).distinct()
                .from(qClsTermNegotiate)
                .where(qClsTermNegotiate.termStatus.in(Lists.newArrayList(TermStatus.U, TermStatus.X)),
                        qClsTermNegotiate.delFlag.eq(Indicator.N.name()),
                        qClsTermNegotiate.graceDate.before(processDate),
                        qClsTermNegotiate.id.mod(shardingTotal.longValue()).eq(shardingItem.longValue()))
                .limit(limit)
                ;
    }

    /**
     * 获取并转换协商还款分期计划
     *
     * @param billNo           订单号
     * @param termNegotiateMap 协商还款分期计划
     * @return
     */
    public List<LoanTermNegotiateItem> fetchLoanTermNegotiateItem(String billNo, Map<String, List<ClsTermNegotiate>> termNegotiateMap) {
        return MapUtil.getOptional(billNo, termNegotiateMap)
                .map(clsTermNegotiates -> clsTermNegotiates.stream().map(clsTermNegotiate -> {
                    LoanTermNegotiateItem termNegotiateItem = new LoanTermNegotiateItem();
                    termNegotiateItem.setTermNo(clsTermNegotiate.getTermNo());
                    termNegotiateItem.setTermStatus(clsTermNegotiate.getTermStatus().toString());
                    termNegotiateItem.setPmtDueDate(clsTermNegotiate.getPmtDueDate());
                    termNegotiateItem.setSchdTotalAmt(clsTermNegotiate.getSchdTotalAmt());
                    termNegotiateItem.setPaidAmt(clsTermNegotiate.getPaidAmt());
                    termNegotiateItem.setUnPaidAmt(clsTermNegotiate.getUnpaidAmt());
                    termNegotiateItem.setPaidOutTime(clsTermNegotiate.getPaidOutTime());
                    return termNegotiateItem;
                }).collect(Collectors.toList()))
                .orElse(null);
    }

    public List<ClsNegotiateFlow> queryNegotiateRecordList(String bizSerial,String uid,String orderNo,Integer pageSize,Integer pageNo){
        BooleanBuilder exp = new BooleanBuilder();
        if(StringUtils.isNotBlank(bizSerial)){
            exp.and(qClsNegotiateFlow.bizSerial.eq(bizSerial));
        }
        if(StringUtils.isNotBlank(uid)){
            exp.and(qClsNegotiateFlow.uid.eq(uid));
        }
        if(StringUtils.isNotBlank(orderNo)){
            exp.and(qClsNegotiateFlow.billNo.eq(orderNo));
        }
        final List<ClsNegotiateFlow> clsNegotiateFlows = new JPAQueryFactory(em).selectFrom(qClsNegotiateFlow)
                .where(exp)
                .orderBy(qClsNegotiateFlow.id.desc())
                .offset((long) (pageNo - 1) * pageSize)
                .limit(pageSize)
                .fetch();
        return CollectionUtils.isNotEmpty(clsNegotiateFlows) ? clsNegotiateFlows : Lists.newArrayList();
    }

    public Map<String, List<ClsTermNegotiate>> queryClsTermNegotiateMapByBizSerials(List<String> bizSerials) {
        final List<ClsTermNegotiate> clsTermNegotiates = new JPAQueryFactory(em).selectFrom(qClsTermNegotiate)
                .where(qClsTermNegotiate.bizSerial.in(bizSerials))
                .fetch();
        if (CollectionUtils.isNotEmpty(clsTermNegotiates)) {
            return clsTermNegotiates.stream().collect(Collectors.groupingBy(ClsTermNegotiate::getBizSerial));
        }
        return Maps.newHashMap();
    }

    /**
     * 获取协商还款分期计划
     * @param billNo 订单号
     * @param termNegotiateMap 协商还款分期计划
     * @param termResList 分期计划
     * @return 协商还款分期计划
     */
    public List<LoanTermNegotiateItem> getNegotiateStagePlanList(String billNo, Map<String, List<ClsTermNegotiate>> termNegotiateMap, List<LoanTermNewItem> termResList) {
        final List<LoanTermNegotiateItem> loanTermNegotiateItems = fetchLoanTermNegotiateItem(billNo, termNegotiateMap);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(loanTermNegotiateItems)) {
            // 还款中状态兼容
            final boolean thirdPaying = termResList.stream().anyMatch(term -> Indicator.Y.name().equals(term.getPayFlag()));
            if (thirdPaying) {
                loanTermNegotiateItems.forEach(termNegotiate -> termNegotiate.setPayFlag(Indicator.Y.name()));
            }
        }
        return loanTermNegotiateItems;
    }

    /**
     * 获取协商还款分期计划
     * @param key key
     * @param termNegotiateMap 协商还款分期计划
     * @param termResList 分期计划
     * @return 协商还款分期计划
     */
    public List<LoanTermNegotiateItem> getNegotiateStagePlanList2(String key, Map<String, List<ClsTermNegotiate>> termNegotiateMap, List<ClsTerm> termResList) {
        final List<LoanTermNegotiateItem> loanTermNegotiateItems = fetchLoanTermNegotiateItem(key, termNegotiateMap);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(loanTermNegotiateItems)) {
            // 还款中状态兼容
            final boolean thirdPaying = termResList.stream().anyMatch(term -> Indicator.Y.name().equals(term.getPayFlag()));
            if (thirdPaying) {
                loanTermNegotiateItems.forEach(termNegotiate -> termNegotiate.setPayFlag(Indicator.Y.name()));
            }
        }
        return loanTermNegotiateItems;
    }

}
