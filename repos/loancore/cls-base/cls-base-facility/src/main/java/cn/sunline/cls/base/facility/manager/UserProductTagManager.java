package cn.sunline.cls.base.facility.manager;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.query.UserProductTagInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsUserProductTag;
import cn.sunline.cls.infrastructure.shared.model.ClsUserProductTag;

@Service
public class UserProductTagManager {
private Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private UserProductTagInquirer tagInquirer;
	
	@Autowired
	private RClsUserProductTag rClsUserProductTag;
	
	public ClsUserProductTag findTag(String uid,String productGroupCd) {
		ClsUserProductTag tag = tagInquirer.findTUserProductTag(uid, productGroupCd);
		return tag;
	}
	
	public void saveTags(List<ClsUserProductTag> list) {
		rClsUserProductTag.saveAll(list);
	}
	
}
