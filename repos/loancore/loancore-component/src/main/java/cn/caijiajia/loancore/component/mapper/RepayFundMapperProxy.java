package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeTermDetail;
import cn.caijiajia.loancore.dal.dao.domain.TermFundLogDO;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 资金账-还款入账Mapper
 *
 * @author wangtaotao
 */
@Component
public class RepayFundMapperProxy {

    /**
     * termLog转还款入账明细
     *
     * @param uid          用户id
     * @param termFundLogs 期供日志
     * @return Map<String, List < RepayIncomeLoanDetail>>
     */
    public Map<String, List<RepayIncomeLoanDetail>> convertRepayIncomeLoanMap(String uid, List<TermFundLogDO> termFundLogs) {
        Map<String, Map<String, List<TermFundLogDO>>> repayTermMap = Maps.newHashMap();
        Map<String, List<TermFundLogDO>> termLogMap = termFundLogs.stream().collect(Collectors.groupingBy(TermFundLogDO::getAdjustId));
        termLogMap.forEach((adjustId, termLogList) -> {
            final Map<String, List<TermFundLogDO>> loanTermLogMap = termLogList.stream().collect(Collectors.groupingBy(TermFundLogDO::getBillNo));
            repayTermMap.put(adjustId, loanTermLogMap);
        });

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = Maps.newHashMap();
        repayTermMap.forEach((repayIncomeSerialNo, loanTermLogMap) -> {
            final List<RepayIncomeLoanDetail> incomeLoanDetailList = loanTermLogMap
                    .entrySet().stream().map(entry -> {
                        final List<RepayIncomeTermDetail> incomeTermDetailList = entry.getValue().stream()
                                .map(this::convertRepayIncomeTermDetail).filter(e -> e.getRepayAmount() > 0)
                                .collect(Collectors.toList());
                        return this.convertRepayIncomeLoanDetail(uid, entry.getKey(), incomeTermDetailList);
                    }).collect(Collectors.toList());
            repayIncomeLoanMap.put(repayIncomeSerialNo, incomeLoanDetailList);
        });
        return repayIncomeLoanMap;
    }


    /**
     * 构建订单维度还款明细
     *
     * @param uid                  用户id
     * @param billNo               订单号
     * @param incomeTermDetailList 分期入账明细
     * @return RepayIncomeLoanDetail
     */
    private RepayIncomeLoanDetail convertRepayIncomeLoanDetail(String uid, String billNo, List<RepayIncomeTermDetail> incomeTermDetailList) {
        final RepayIncomeLoanDetail repayIncomeLoanDetail = new RepayIncomeLoanDetail()
                .setUid(uid)
                .setBillNo(billNo)
                .setRepayIncomeTermList(incomeTermDetailList);
        if (CollectionUtils.isNotEmpty(incomeTermDetailList)) {
            incomeTermDetailList.forEach(repayIncomeTermDetail -> RepayMapper.INSTANCE.fillLoanRepayAmount(repayIncomeLoanDetail, repayIncomeTermDetail));
        }
        return repayIncomeLoanDetail;
    }

    /**
     * 构建分期维度还款明细
     *
     * @param termFundLogDO 期供日志
     * @return RepayIncomeTermDetail
     */
    private RepayIncomeTermDetail convertRepayIncomeTermDetail(TermFundLogDO termFundLogDO) {
        return new RepayIncomeTermDetail()
                .setRepayScene(termFundLogDO.getRepayScene())
                .setTermId(termFundLogDO.getTermId())
                .setTermNo(termFundLogDO.getTermNo())
                .setRepayPrincipal(termFundLogDO.getPaidPrinAdjust())
                .setRepayInterest(termFundLogDO.getPaidIntAdjust())
                .setRepayPen(termFundLogDO.getPaidPenAdjust())
                .setRepayAmount(IntegerUtil.sum(termFundLogDO.getPaidPrinAdjust(), termFundLogDO.getPaidIntAdjust(), termFundLogDO.getPaidPenAdjust()));
    }

}
