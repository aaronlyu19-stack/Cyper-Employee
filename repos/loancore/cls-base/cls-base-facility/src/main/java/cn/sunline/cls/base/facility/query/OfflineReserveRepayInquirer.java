package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineRepayReserveDetailItem;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineRepayReserveInfoItem;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryResp.ReserveRepayDetail;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.sunline.cls.infrastructure.shared.model.QOfflineRepayReserveDetail.offlineRepayReserveDetail;

/**
 * <pre>
 * 预约线下还款类通用查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@Service
public class OfflineReserveRepayInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QOfflineRepayReserveInfo qOfflineRepayReserveInfo = QOfflineRepayReserveInfo.offlineRepayReserveInfo;
    QOfflineRepayReserveDetail qOfflineRepayReserveDetail = offlineRepayReserveDetail;

    /**
     * 根据查询条件查询预约信息
     *
     * @param expression
     * @return
     */
    public List<OfflineRepayReserveInfo> queryReserveInfos(BooleanBuilder expression) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveInfo)
                .where(expression)
                .orderBy(qOfflineRepayReserveInfo.reserveDate.desc())
                .fetch();
    }

    /**
     * 根据查询条件查询预约信息
     *
     * @param expression
     * @return
     */
    public List<OfflineRepayReserveInfo> queryPageReserveInfos(BooleanBuilder expression, int pageNo, int pageSize) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveInfo)
                .where(expression)
                .orderBy(qOfflineRepayReserveInfo.reserveDate.desc())
                .offset((pageNo - 1) * pageSize)
                .limit(pageSize)
                .fetch();
    }

    /**
     * 根据查询条件查询预约信息条数
     *
     * @param expression
     * @return
     */
    public long queryPageReserveInfosCount(BooleanBuilder expression) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveInfo)
                .where(expression)
                .fetchCount();
    }

    /**
     * 映射返回结果
     *
     * @param offlineRepayReserveInfos
     * @return
     */
    public List<ReserveRepayDetail> convertRepayDetails(List<OfflineRepayReserveInfo> offlineRepayReserveInfos) {
        List<ReserveRepayDetail> repayDetails = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(offlineRepayReserveInfos)) {

            List<String> reserveNos = offlineRepayReserveInfos.stream().map(OfflineRepayReserveInfo::getReserveNo).collect(Collectors.toList());
            List<OfflineRepayReserveDetail> repayReserveDetails = this.queryReserveDetails(reserveNos);
            Map<String, List<OfflineRepayReserveDetail>> reserveDetailMap = null;
            if (CollectionUtils.isNotEmpty(repayReserveDetails)) {
                reserveDetailMap = repayReserveDetails.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetail::getReserveNo));
            }

            for (OfflineRepayReserveInfo reserveInfo : offlineRepayReserveInfos) {
                ReserveRepayDetail reserveRepayDetail = new ReserveRepayDetail();

                OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = new OfflineRepayReserveInfoItem();
                BeanUtils.copyProperties(reserveInfo, offlineRepayReserveInfoItem);
                offlineRepayReserveInfoItem.setCreatorId(reserveInfo.getCreatedId());
                reserveRepayDetail.setOfflineRepayReserveInfoItem(offlineRepayReserveInfoItem);

                String reserveNo = reserveInfo.getReserveNo();
                reserveRepayDetail.setReserveNo(reserveNo);
                if (reserveDetailMap != null && reserveDetailMap.containsKey(reserveNo)) {
                    List<OfflineRepayReserveDetail> reserveDetails = reserveDetailMap.get(reserveNo);
                    List<OfflineRepayReserveDetailItem> repayReserveDetailItems = Lists.newArrayList();
                    reserveDetails.forEach(repayDetail -> {
                        OfflineRepayReserveDetailItem reserveDetailItem = new OfflineRepayReserveDetailItem();
                        BeanUtils.copyProperties(repayDetail, reserveDetailItem);
                        reserveDetailItem.setOrderNo(repayDetail.getBillNo());
                        reserveDetailItem.setStagePlanNo(repayDetail.getTermId());
                        reserveDetailItem.setStageNo(repayDetail.getTermNo());
                        repayReserveDetailItems.add(reserveDetailItem);
                    });
                    reserveRepayDetail.setOfflineRepayReserveDetailItems(repayReserveDetailItems);
                }
                repayDetails.add(reserveRepayDetail);
            }
        }
        return repayDetails;
    }

    /**
     * 根据查询条件查询预约信息
     *
     * @param expression
     * @return
     */
    public List<OfflineRepayReserveInfo> queryReserveInfos(BooleanExpression expression) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveInfo)
                .where(expression).fetch();
    }

    /**
     * 根据查询条件查询预约信息
     *
     * @param expression
     * @return
     */
    public OfflineRepayReserveInfo queryReserveInfo(BooleanExpression expression) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveInfo)
                .where(expression).fetchOne();
    }

    /**
     * 根据预约号查询预约信息
     *
     * @param reserveNo
     * @return
     */
    public OfflineRepayReserveInfo queryReserveInfoByNo(String reserveNo) {
        BooleanExpression expression = qOfflineRepayReserveInfo.reserveNo.eq(reserveNo);
        return queryReserveInfo(expression);
    }

    /**
     * 根据预约号查询预约信息
     *
     * @param reserveNo
     * @return
     */
    public OfflineRepayReserveInfo queryReserveInfoByNoAndStatus(String reserveNo, String reserveStatus) {
        BooleanExpression expression = qOfflineRepayReserveInfo.reserveNo.eq(reserveNo)
                .and(qOfflineRepayReserveInfo.reserveStatus.eq(reserveStatus));
        return queryReserveInfo(expression);
    }

    /**
     * 根据预约号查询预约信息
     *
     * @param reserveNos
     * @return
     */
    public List<OfflineRepayReserveInfo> queryReserveInfoByNoAndStatus(List<String> reserveNos, String reserveStatus) {
        BooleanExpression expression = qOfflineRepayReserveInfo.reserveNo.in(reserveNos)
                .and(qOfflineRepayReserveInfo.reserveStatus.eq(reserveStatus));
        return queryReserveInfos(expression);
    }

    /**
     * 根据预约号查询预约信息
     *
     * @param reserveNos
     * @return
     */
    public List<OfflineRepayReserveInfo> queryReserveInfoByNo(List<String> reserveNos) {
        BooleanExpression expression = qOfflineRepayReserveInfo.reserveNo.in(reserveNos);
        return queryReserveInfos(expression);
    }

    /**
     * 根据预约号查询预约信息
     *
     * @param reserveNos
     * @return
     */
    public List<OfflineRepayReserveInfo> queryReserveInfoByNoAndStatus(List<String> reserveNos, List<String> reserveStatus) {
        BooleanExpression expression = qOfflineRepayReserveInfo.reserveNo.in(reserveNos)
                .and(qOfflineRepayReserveInfo.reserveStatus.in(reserveStatus));
        return queryReserveInfos(expression);
    }

    /**
     * 根据查询条件查询预约明细
     *
     * @param expression
     * @return
     */
    public OfflineRepayReserveDetail queryReserveDetail(BooleanExpression expression) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveDetail)
                .where(expression).fetchOne();
    }

    /**
     * 根据查询条件查询预约明细
     *
     * @param expression
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetails(BooleanExpression expression) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveDetail)
                .where(expression).fetch();
    }

    /**
     * 根据查询条件查询预约明细
     *
     * @param reserveNos
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetails(List<String> reserveNos) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveDetail)
                .where(qOfflineRepayReserveDetail.reserveNo.in(reserveNos)).fetch();
    }

    /**
     * 根据查询条件查询预约明细
     *
     * @param billNo
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetails(String billNo) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveDetail)
                .where(qOfflineRepayReserveDetail.billNo.eq(billNo)).fetch();
    }

    /**
     * 根据查询条件查询预约明细
     *
     * @param reserveNo
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetailsByReserveNo(String reserveNo) {
        return new JPAQueryFactory(em).selectFrom(qOfflineRepayReserveDetail)
                .where(qOfflineRepayReserveDetail.reserveNo.eq(reserveNo)).fetch();
    }

    /**
     * 根据分期号查询预约号
     *
     * @param termId
     * @return
     */
    public String queryReserveNo(String termId) {
        BooleanExpression expression = qOfflineRepayReserveDetail.termId.eq(termId);
        OfflineRepayReserveDetail offlineRepayReserveDetail = queryReserveDetail(expression);
        return Optional.ofNullable(offlineRepayReserveDetail)
                .map(OfflineRepayReserveDetail::getReserveNo)
                .orElse(null);
    }

    /**
     * 根据分期号查询预约号
     *
     * @param termIds
     * @return
     */
    public List<String> queryReserveNos(List<String> termIds) {
        BooleanExpression expression = qOfflineRepayReserveDetail.termId.in(termIds);
        List<OfflineRepayReserveDetail> offlineRepayReserveDetails = queryReserveDetails(expression);
        if (CollectionUtils.isNotEmpty(offlineRepayReserveDetails)) {
            return offlineRepayReserveDetails.stream()
                    .map(OfflineRepayReserveDetail::getReserveNo)
                    .collect(Collectors.toList());
        }
        return null;
    }


}
