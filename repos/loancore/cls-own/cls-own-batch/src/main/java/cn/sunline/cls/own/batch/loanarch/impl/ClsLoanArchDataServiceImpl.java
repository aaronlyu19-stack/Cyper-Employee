package cn.sunline.cls.own.batch.loanarch.impl;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.LoanArchData;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QLoanArchData;
import cn.sunline.cls.own.batch.loanarch.ClsLoanArchDataService;
import cn.sunline.cls.own.batch.loanarch.constant.ArchHandlerFlag;
import cn.sunline.cls.own.batch.loanarch.constant.ArchTermFlag;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 按批次归档先关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsLoanArchDataServiceImpl implements ClsLoanArchDataService {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public List<LoanArchData> queryArchLoanData(String batNo, Integer limit, Integer shardingTotal, Integer shardingItem) {
        QLoanArchData qLoanArchData = QLoanArchData.loanArchData;
        return new JPAQueryFactory(clsEm).select(qLoanArchData).from(qLoanArchData)
                .where(
                        qLoanArchData.batNo.eq(batNo)
                                .and(qLoanArchData.archHandlerFlag.eq(ArchHandlerFlag.N.toString()))
                                .and(qLoanArchData.id.mod(shardingTotal.longValue()).eq(shardingItem.longValue()))
                ).limit(limit).fetch();
    }

    @Override
    public List<LoanArchData> queryArchTermData(String batNo, Integer limit, Integer shardingTotal, Integer shardingItem) {
        QLoanArchData qLoanArchData = QLoanArchData.loanArchData;
        return new JPAQueryFactory(clsEm).select(qLoanArchData).from(qLoanArchData)
                .where(
                        qLoanArchData.batNo.eq(batNo)
                                .and(qLoanArchData.archHandlerFlag.eq(ArchHandlerFlag.Y.toString()))
                                .and(qLoanArchData.archTermFlag.eq(ArchTermFlag.N.toString()))
                                .and(qLoanArchData.id.mod(shardingTotal.longValue()).eq(shardingItem.longValue()))
                ).limit(limit).fetch();
    }

    @Override
    public List<ClsLoan> queryArchedLoanData(List<String> billNos) {
        QClsLoan qClsLoan = QClsLoan.clsLoan;
        return new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
                .where(
                        qClsLoan.billNo.in(billNos)
                                .and(qClsLoan.archTable.isNotNull())
                ).fetch();
    }
}
