package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.loancore.common.req.LoanReportQueryReq;
import cn.caijiajia.loancore.dal.dao.ILoanReportDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanReportDo;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 上报订单查询
 * @author zfl
 * @date 2025/4/14 15:02
 */
@Service
public class ReportQueryService {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 根据uid查询上报订单
     * @param uid 用户uid
     * @param billNos 订单号
     * @return 上报订单查询
     */
    public List<String> queryReportOrder(String uid,List<String> billNos) {
        List<LoanReportDo> loanReportDoList = daoFactory.getDao(ILoanReportDao.class).findLoanReportDo(uid,billNos);
        if(CollectionUtils.isEmpty(loanReportDoList)){
            return null;
        }
        return loanReportDoList.stream().map(LoanReportDo::getBillNo).collect(Collectors.toList());
    }
}
