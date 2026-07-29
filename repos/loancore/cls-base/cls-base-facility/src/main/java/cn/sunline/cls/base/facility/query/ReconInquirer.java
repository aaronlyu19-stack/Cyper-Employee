package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.server.repos.RClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsFileInfo;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/04/09 13:55
 */
@Service
public class ReconInquirer {
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private RClsFileInfo rClsFileInfo;

    private QClsFileInfo qClsFileInfo = QClsFileInfo.clsFileInfo;

    public ClsFileInfo findFileInfoByBizDateAndInterfaceId(Date bizDate, String interfaseId){
        return new JPAQueryFactory(em).
                selectFrom(qClsFileInfo).where(qClsFileInfo.bizDate.eq(bizDate),qClsFileInfo.interfaseId.eq(interfaseId))
                .fetchFirst();
    }

    public void saveFileInfo(ClsFileInfo clsFileInfo){
        rClsFileInfo.save(clsFileInfo);
    }
}
