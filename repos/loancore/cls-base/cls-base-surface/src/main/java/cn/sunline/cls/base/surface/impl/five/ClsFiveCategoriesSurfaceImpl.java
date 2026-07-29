package cn.sunline.cls.base.surface.impl.five;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.five.ClsFiveCategoriesSurface;
import cn.sunline.cls.infrastructure.model.bo.BClsFiveCategories;
import cn.sunline.cls.infrastructure.server.repos.RClsFiveCategories;
import cn.sunline.cls.infrastructure.shared.model.ClsFiveCategories;
import cn.sunline.cls.infrastructure.shared.model.QClsFiveCategories;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.KD;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/** 
 * <p>
 * 五级分类配置表 Surface 实现类
 * </p>
 * @version 1.0 2019-07-11 修改内容:初版
 */
@Service
public class ClsFiveCategoriesSurfaceImpl implements ClsFiveCategoriesSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsFiveCategories qClsFiveCategories = QClsFiveCategories.clsFiveCategories;
	@Autowired
	private RClsFiveCategories rClsFiveCategories;
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsFiveCategoriesSurface#queryClsFiveCategoriesList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsFiveCategoriesList(FetchRequest request) throws Exception {
		JPAQuery<ClsFiveCategories> query = new JPAQueryFactory(em).select(qClsFiveCategories).from(qClsFiveCategories);
		if (KC.string.isNotEmpty(request.getParameter(ClsFiveCategories.P_PRODUCT_CD))) {
			String productCd = URLDecoder.decode(request.getParameter(ClsFiveCategories.P_PRODUCT_CD),"UTF-8");
			query.where(qClsFiveCategories.productCd.eq(productCd.trim()));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsFiveCategories).build();
	}
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsFiveCategoriesSurface#findAllClsFiveCategories()
	 */
	@Override
	public List<BClsFiveCategories> findAllClsFiveCategories() throws Exception {
		return ClsFiveCategories.convertToBOList(rClsFiveCategories.findAll());
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsFiveCategoriesSurface#findClsFiveCategoriesById(String id)
	 */
	@Override
	public BClsFiveCategories findClsFiveCategoriesById(Long id) throws Exception {
		ClsFiveCategories clsFiveCategories = rClsFiveCategories.findById(id).orElse(null);
		return clsFiveCategories == null ? null : clsFiveCategories.toBO();
	}
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsFiveCategoriesSurface#addClsFiveCategories(cn.sunline.cls.base.infrastructure.model.bo.BClsFiveCategories)
	 */
	@Override
	public void addClsFiveCategories(BClsFiveCategories bClsFiveCategories) throws Exception {
		if (bClsFiveCategories.getNormal() >=bClsFiveCategories.getFocus()) {
			throw new ProcessException("", "正常类标准不能大于关注类标准");
		}else if (bClsFiveCategories.getFocus() >=bClsFiveCategories.getSecondary()) {
			throw new ProcessException("", "关注类标准不能大于次级类标准");
		}else if (bClsFiveCategories.getSecondary() >=bClsFiveCategories.getSuspicious()) {
			throw new ProcessException("", "次级类标准不能大于可疑类标准");
		}else if (bClsFiveCategories.getSuspicious() >=bClsFiveCategories.getLoss()) {
			throw new ProcessException("", "可疑类标准不能大于损失类标准");
		}
		ClsFiveCategories clsFiveCategories = new ClsFiveCategories();
		clsFiveCategories.updateValueFromBO(bClsFiveCategories);
		rClsFiveCategories.save(clsFiveCategories );
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsFiveCategoriesSurface#updClsFiveCategories(cn.sunline.cls.base.infrastructure.model.bo.BClsFiveCategories)
	 */
	@Override
	@Transactional
	public void updClsFiveCategories(BClsFiveCategories bClsFiveCategories) throws Exception {
		if (bClsFiveCategories.getNormal() >=bClsFiveCategories.getFocus()) {
			throw new ProcessException("", "正常类标准不能大于关注类标准");
		}else if (bClsFiveCategories.getFocus() >=bClsFiveCategories.getSecondary()) {
			throw new ProcessException("", "关注类标准不能大于次级类标准");
		}else if (bClsFiveCategories.getSecondary() >=bClsFiveCategories.getSuspicious()) {
			throw new ProcessException("", "次级类标准不能大于可疑类标准");
		}else if (bClsFiveCategories.getSuspicious() >=bClsFiveCategories.getLoss()) {
			throw new ProcessException("", "可疑类标准不能大于损失类标准");
		}
		ClsFiveCategories clsFiveCategories = rClsFiveCategories.findById(bClsFiveCategories.getId()).orElse(null);
		if (clsFiveCategories == null) {
			throw new ProcessException("kite.web.common.notexist", "该数据不存在[{0}]");
		}
		clsFiveCategories.updateValueFromBO(bClsFiveCategories);
		rClsFiveCategories.save(clsFiveCategories );
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsFiveCategoriesSurface#delClsFiveCategoriesByIds(List<String> ids)
	 */
	@Override
	@Transactional
	public void delClsFiveCategoriesByIds(List<Long> ids) throws Exception {
		for (Long id : ids) {
			rClsFiveCategories.deleteById(id);
		}
	}

	@Override
	public List<String> queryClsFiveCategoriesProductCds(String productCd) {
		List<String> list = new ArrayList<>();
		if(KC.string.isBlank(productCd)){
			list = KD.jpaQueryFactory(em).select(qClsFiveCategories.productCd).from(qClsFiveCategories).fetch();
		}else{
			list = KD.jpaQueryFactory(em).select(qClsFiveCategories.productCd).from(qClsFiveCategories)
					.where(qClsFiveCategories.productCd.notIn(productCd)).fetch();
		}
		return list;
	}
	
}
