package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.ClsUserProductTag;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsUserProductTag;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;


@Service
public class UserProductTagInquirer {

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	QClsUserProductTag qCUserProductTag = QClsUserProductTag.clsUserProductTag;


	public ClsUserProductTag findTUserProductTag(String uid,String productGroupCd) {
		
		return  new JPAQueryFactory(em).selectFrom(qCUserProductTag)
				.where(qCUserProductTag.uid.eq(uid),qCUserProductTag.productGroupCd.eq(productGroupCd)).fetchOne();
	}
}
