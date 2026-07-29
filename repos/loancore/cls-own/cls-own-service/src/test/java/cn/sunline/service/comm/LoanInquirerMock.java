package cn.sunline.service.comm;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import com.google.common.collect.Lists;
import org.mockito.Mockito;

import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2020/12/24.
 */
public class LoanInquirerMock {

    public static void findTermUnpaid(LoanInquirer loanInquirer, String billNo, int maxTermNo) {
        Mockito.when(loanInquirer.findTermUnpaid(billNo, maxTermNo)).thenAnswer(mock -> {
            ClsTerm clsTerm = new ClsTerm();
            clsTerm.setTermId(UUID.randomUUID().toString());
            clsTerm.setBillNo(billNo);
            return Lists.newArrayList(clsTerm);
        });
    }

    public static void findTermByContrNoAndStmtNo(LoanInquirer loanInquirer, String contrNo, String stmtNo) {
        Mockito.when(loanInquirer.findTermByContrNoAndStmtNo(contrNo, stmtNo)).thenAnswer(mock -> {
            ClsTerm clsTerm = new ClsTerm();
            clsTerm.setTermId(UUID.randomUUID().toString());
            clsTerm.setStmtNo(stmtNo);
            return Lists.newArrayList(clsTerm);
        });
    }
}
