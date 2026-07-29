package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday;

import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemWriter;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 日切数据保存
 *
 * @author zfl
 * @date 2024/10/29 15:08
 */
@Component
public class CutDayDataItemWriter extends AbstractBatchJobDataItemWriter<CutDayContext, CutDayContext> {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    private final Logger logger = LoggerFactory.getLogger(getClass());


    @Override
    protected void doWrite(List<? extends CutDayContext> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<LoanDO> loanDOCollect = Lists.newArrayList();
        List<LoanExtDO> loanExtDOCollect = Lists.newArrayList();
        List<LoanLogDO> loanLogDOCollect = Lists.newArrayList();
        List<TermLogDO> termLogDOCollect = Lists.newArrayList();
        List<TermExtLogDO> termExtLogDOList = Lists.newArrayList();
        List<TermExtDO> termExtDOCollect = Lists.newArrayList();
        List<TermDO> termDOCollect = Lists.newArrayList();
        List<LoanCodeDO> loanCodeDOCollect = Lists.newArrayList();
        List<LedgerSeqDO> ledgerSeqDOCollect = Lists.newArrayList();
        List<SubLoanDO> subLoanDOCollect = Lists.newArrayList();
        List<SubTermDO> subTermDOCollect = Lists.newArrayList();
        List<SubLoanLogDO> subLoanLogDOCollect = Lists.newArrayList();
        List<SubTermLogDO> subTermLogDOCollect = Lists.newArrayList();
        list.forEach(
                cutDayContext -> {
                    List<LoanLogDO> loanLogDOs = cutDayContext.getLoanLogDOs();
                    // ~ 添加借据log
                    if (CollectionUtils.isNotEmpty(loanLogDOs)) {
                        logger.info("【cut_day】,CutDayDataItemWriter,loanLogDOsSize:{}", loanLogDOs.size());
                        loanLogDOCollect.addAll(loanLogDOs);
                    }
                    LoanDO loanDO = cutDayContext.getLoanDO();
                    ExceptionUtils.checkNotNull(loanDO, "日切订单不能为空");
                    // ~ 添加借据
                    loanDOCollect.add(loanDO);
                    // ~ 添加借据扩展
                    LoanExtDO loanExtDO = cutDayContext.getLoanExtDO();
                    if (loanExtDO != null) {
                        loanExtDOCollect.add(loanExtDO);
                    }
                    // ~ 添加期供扩展
                    List<TermExtDO> termExtDOList = cutDayContext.getTermExtDOList();
                    if (CollectionUtils.isNotEmpty(termExtDOList)) {
                        termExtDOCollect.addAll(termExtDOList);
                    }
                    // ~ 添加期供log
                    List<TermLogDO> termLogDOS = cutDayContext.getTermLogDOS();
                    if (CollectionUtils.isNotEmpty(termLogDOS)) {
                        termLogDOCollect.addAll(termLogDOS);
                    }
                    // ~ 添加期供log
                    List<TermExtLogDO> termExtLogDOS = cutDayContext.getTermExtLogDOList();
                    if (CollectionUtils.isNotEmpty(termExtLogDOS)) {
                        termExtLogDOList.addAll(termExtLogDOS);
                    }
                    // ~ 添加期供
                    List<TermDO> termDOS = cutDayContext.getTermDOList();
                    if (CollectionUtils.isNotEmpty(termDOS)) {
                        termDOCollect.addAll(termDOS);
                    }
                    // ~ 添加交易码(主、子)
                    List<LoanCodeDO> loanCodeDOS = cutDayContext.getLoanCodeDOS();
                    if (CollectionUtils.isNotEmpty(loanCodeDOS)) {
                        loanCodeDOCollect.addAll(loanCodeDOS);
                    }
                    // ~ 添加序列号
                    Map<String, LedgerSeqDO> ledgerSeqMap = cutDayContext.getCurrentLedgerSeqMap();
                    if (MapUtils.isNotEmpty(ledgerSeqMap)) {
                        ledgerSeqMap.forEach((billNo, ledgerSeqDO) -> ledgerSeqDOCollect.add(ledgerSeqDO));
                    }
                    // ~ 添加子订单
                    List<LoanDO> subLoanDos = cutDayContext.getSubLoanDos();
                    if (CollectionUtils.isNotEmpty(subLoanDos)) {
                        List<SubLoanDO> subLoanDOS = LoanMapper.INSTANCE.convertSubLoanDO(subLoanDos, loanDO, cutDayContext.getSubLoanExtDos());
                        subLoanDOCollect.addAll(subLoanDOS);
                    }
                    // ~ 添加子分期
                    Map<String, List<TermDO>> subTemMap = cutDayContext.getSubTemMap();
                    if (MapUtils.isNotEmpty(subTemMap)) {
                        List<SubTermDO> subTermDos = subTemMap.values().stream()
                                .flatMap(subTemList -> TermMapper.INSTANCE.convertSubTermDOList(subTemList, loanDO).stream())
                                .collect(Collectors.toList());
                        subTermDOCollect.addAll(subTermDos);
                    }
                    // ~ 添加子订单log
                    List<SubLoanLogDO> subLoanLogDOS = cutDayContext.getSubLoanLogDOS();
                    if (CollectionUtils.isNotEmpty(subLoanLogDOS)) {
                        subLoanLogDOCollect.addAll(subLoanLogDOS);
                    }
                    // ~ 添加子分期log
                    List<SubTermLogDO> subTermLogDOS = cutDayContext.getSubTermLogDOS();
                    if (CollectionUtils.isNotEmpty(subTermLogDOS)) {
                        subTermLogDOCollect.addAll(subTermLogDOS);
                    }
                }
        );
        // ~ 数据保存
        dailyRepositoryProxy.cutDay(loanDOCollect, loanExtDOCollect, termDOCollect, loanLogDOCollect,
                termLogDOCollect, loanCodeDOCollect, ledgerSeqDOCollect, subLoanDOCollect, subTermDOCollect,
                subLoanLogDOCollect, subTermLogDOCollect, termExtLogDOList, termExtDOCollect);

    }
}
