package cn.sunline.cls.own.batch.datamigrate.arch;

import cn.sunline.cls.infrastructure.server.repos.RLoanArchUser;
import cn.sunline.cls.infrastructure.shared.model.LoanArchUser;
import cn.sunline.cls.infrastructure.shared.model.QLoanArchUser;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * <pre>
 * 归档用户相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/13
 */
@Service
public class LoanArchUserService {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RLoanArchUser rLoanArchUser;

    private QLoanArchUser qLoanArchUser = QLoanArchUser.loanArchUser;

    /**
     * 保存归档用户
     *
     * @param loanArchUser
     * @return
     */
    public boolean saveLoanArchUser(LoanArchUser loanArchUser) {
        LoanArchUser archUser = rLoanArchUser.save(loanArchUser);
        return archUser.getId() != null;
    }

    /**
     * 根据uid查询归档用户
     *
     * @param uid
     * @return
     */
    public LoanArchUser queryLoanArchUser(String uid) {
        return new JPAQueryFactory(clsEm)
                .select(qLoanArchUser).from(qLoanArchUser)
                .where(qLoanArchUser.uid.eq(uid))
                .fetchOne();
    }
}
