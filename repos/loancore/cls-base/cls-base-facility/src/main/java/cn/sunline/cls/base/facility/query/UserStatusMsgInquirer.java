package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.server.repos.RClsUserStatusMsg;
import cn.sunline.cls.infrastructure.shared.model.ClsUserStatusMsg;
import cn.sunline.cls.infrastructure.shared.model.QClsUserStatusMsg;
import cn.sunline.cls.param.enums.UserExceedStatusDeal;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2020/12/25 14:04
 */

@Service
public class UserStatusMsgInquirer {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsUserStatusMsg qClsUserStatusMsg = QClsUserStatusMsg.clsUserStatusMsg;

    @Autowired
    private RClsUserStatusMsg rClsUserStatusMsg;

    @Transactional(rollbackFor = RuntimeException.class)
    public void batchSave(List<ClsUserStatusMsg> clsUserStatusMsgs){
        rClsUserStatusMsg.saveAll(clsUserStatusMsgs);
    }

    public void save(ClsUserStatusMsg clsUserStatusMsg){
        rClsUserStatusMsg.save(clsUserStatusMsg);
    }

    public List<ClsUserStatusMsg> getUserStatusMsg(Long limitCount){
       return new  JPAQueryFactory(em).select(qClsUserStatusMsg)
                .from(qClsUserStatusMsg)
               .where(qClsUserStatusMsg.adjustStatus.eq(UserExceedStatusDeal.U.name())).orderBy(qClsUserStatusMsg.id.asc()).limit(limitCount).fetch();
    }
}
