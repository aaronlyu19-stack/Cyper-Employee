package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.QAccount;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * 合同类通用查询
 *
 * @author liruilin
 * @see {@link cn.sunline.cls.base.facility.constants.ReadMe}
 */
@Service
public class AccountInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private QAccount qAccount = QAccount.account;


    /**
     * 按uid,account,channel查询账户
     *
     * @param uid 用户uid
	 * @param businessType 业务类型
     * @return 渠道
     */
    public Account findContrByUid(String uid, String businessType, String channel) {
        if (ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET.equals(businessType)) {
            return new JPAQueryFactory(em).selectFrom(qAccount)
                    .where(qAccount.uid.eq(uid),
                            qAccount.businessType.eq(businessType)
                            ,qAccount.channel.eq(channel))
                    .fetchOne();
        } else {
            return new JPAQueryFactory(em).selectFrom(qAccount)
                    .where(qAccount.uid.eq(uid)
                            ,qAccount.businessType.eq(businessType))
                    .fetchOne();
        }
    }

    /**
     * 按uid,account,channel查询账户
     *
     * @param uid 用户uid
     * @param businessType 业务类型
     * @return 渠道
     */
    public Account findAccountByBusinessType(String uid, String businessType) {
        return new JPAQueryFactory(em).selectFrom(qAccount)
                .where(qAccount.uid.eq(uid)
                        ,qAccount.businessType.eq(businessType))
                .fetchOne();
    }
}
