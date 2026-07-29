package cn.caijiajia.loancore.dao;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.dal.dao.ILoanTagDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/7/19.
 */
public class LoanTagDaoTest extends BaseTest {

    @Autowired
    private DaoFactory daoFactory;
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Resource(name = "shardingDataSource1")
    private ShardingDataSource ds;
    @Resource(name = "transactionManager")
    private PlatformTransactionManager dstManager;


    @Test
    public void testSaveLoanReg() {
        final ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
        List<LoanTagDO> loanTagList = loanTagDao.findLoanTagList("uuuuuwwadwada");
        if (CollectionUtils.isNotEmpty(loanTagList)) {
            LoanTagDO loanRegDO = new LoanTagDO();
            loanRegDO.setUid("wwadwada");
            loanRegDO.setBillNo("EP202323203020322");
            loanRegDO.setProcessTagType(TagType.PRE_SOLD);
            loanRegDO.setProcessTagTime(new Date());
            loanRegDO.setProcessTagContent("hahahahahahahahahahahahahahah");
            loanTagDao.save(loanRegDO);
            loanTagList = loanTagDao.findLoanTagList("uuuuuwwadwada");
        }
        System.out.println(loanTagList);
    }

}
