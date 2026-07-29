package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ILoanReportDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanReportDo;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 保存上报借据
 *
 * @author zfl
 * @date 2025/4/11 16:28
 */
@Component
public class ZHXLoanReportOrderSync implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 保存上报借据
     *
     * @param dataMigrateDetail 任务明细
     */
    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        String dynamicFields = dataMigrateDetail.getDynamicFields();
        LoanReportDo loanReportDo = transferObj(dynamicFields, LoanReportDo.class);
        ILoanReportDao dao = daoFactory.getDao(ILoanReportDao.class);
        LoanReportDo existDao = dao.findLoanReportDo(loanReportDo.getBillNo());
        if (Objects.isNull(existDao)) {
            dao.save(loanReportDo);
        }

    }
}
