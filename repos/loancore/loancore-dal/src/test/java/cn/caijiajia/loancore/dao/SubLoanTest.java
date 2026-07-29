package cn.caijiajia.loancore.dao;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.dal.dao.ISubLoanDao;
import cn.caijiajia.loancore.dal.dao.ISubTermDao;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubTermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

/**
 * 测试子借据查询
 * @author zfl
 * @date 2025/5/15 18:25
 */
public class SubLoanTest  extends BaseTest {
    @Autowired
    private DaoFactory daoFactory;

    @Test
    public void testSubLoan() {
        ISubLoanDao dao = daoFactory.getDao(ISubLoanDao.class);
        List<SubLoanDO> subLoanDOS = dao.findLoanListByUid(UUID.randomUUID().toString());
        System.out.println(JSONObject.toJSONString(subLoanDOS));
    }

    @Test
    public void testSubTerm() {
        ISubTermDao dao = daoFactory.getDao(ISubTermDao.class);
        List<SubTermDO> subTermList = dao.findSubTermList(UUID.randomUUID().toString());
        System.out.println(JSONObject.toJSONString(subTermList));
    }


}
