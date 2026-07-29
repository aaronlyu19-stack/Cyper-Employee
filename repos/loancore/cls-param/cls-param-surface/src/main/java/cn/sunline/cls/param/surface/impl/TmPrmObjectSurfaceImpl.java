package cn.sunline.cls.param.surface.impl;

import java.net.URLDecoder;
import java.util.Date;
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

import cn.sunline.cls.param.infrastructure.model.bo.BPcmPrmObject;
import cn.sunline.cls.param.infrastructure.server.repos.RPcmPrmObject;
import cn.sunline.cls.param.infrastructure.shared.model.PcmPrmObject;
import cn.sunline.cls.param.infrastructure.shared.model.QPcmPrmObject;
import cn.sunline.cls.param.surface.TmPrmObjectSurface;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/**
 * <p>
 * 参数 Surface 实现类
 * </p>
 *
 * @version 1.0 2019-05-14 修改内容:初版
 */
@Service
public class TmPrmObjectSurfaceImpl implements TmPrmObjectSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RPcmPrmObject rTmPrmObject;

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.TmPrmObjectSurface#queryTmPrmObjectList(cn.sunline.comm.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryTmPrmObjectList(FetchRequest request) throws Exception {
		QPcmPrmObject qTmPrmObject = QPcmPrmObject.pcmPrmObject;
		JPAQuery<PcmPrmObject> query = new JPAQueryFactory(em).select(qTmPrmObject).from(qTmPrmObject);
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_ID))) {
			Long id = new Long(request.getParameter(PcmPrmObject.P_ID));
			query.where(qTmPrmObject.id.eq(id));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_ORG))) {
			String org = URLDecoder.decode(request.getParameter(PcmPrmObject.P_ORG), "UTF-8");
			query.where(qTmPrmObject.org.like("%" + org + "%"));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_PARAM_CLASS))) {
			String paramClass = URLDecoder.decode(request.getParameter(PcmPrmObject.P_PARAM_CLASS), "UTF-8");
			query.where(qTmPrmObject.paramClass.like("%" + paramClass + "%"));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_PARAM_KEY))) {
			String paramKey = URLDecoder.decode(request.getParameter(PcmPrmObject.P_PARAM_KEY), "UTF-8");
			query.where(qTmPrmObject.paramKey.like("%" + paramKey + "%"));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_PARAM_NAME))) {
			String paramName = URLDecoder.decode(request.getParameter(PcmPrmObject.P_PARAM_NAME), "UTF-8");
			query.where(qTmPrmObject.paramName.like("%" + paramName + "%"));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_PARAM_OBJECT))) {
			String paramObject = URLDecoder.decode(request.getParameter(PcmPrmObject.P_PARAM_OBJECT), "UTF-8");
			query.where(qTmPrmObject.paramObject.like("%" + paramObject + "%"));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_CREATED_AT))) {
			Date mtnTimestamp = new Date(Long.valueOf(request.getParameter(PcmPrmObject.P_CREATED_AT)));
			query.where(qTmPrmObject.createdAt.eq(mtnTimestamp));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_CREATED_BY))) {
			String mtnUser = URLDecoder.decode(request.getParameter(PcmPrmObject.P_CREATED_BY), "UTF-8");
			query.where(qTmPrmObject.createdBy.like("%" + mtnUser + "%"));
		}
		if (KC.string.isNotEmpty(request.getParameter(PcmPrmObject.P_JPA_VERSION))) {
			Integer jpaVersion = new Integer(request.getParameter(PcmPrmObject.P_JPA_VERSION));
			query.where(qTmPrmObject.jpaVersion.eq(jpaVersion));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qTmPrmObject).build();
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.TmPrmObjectSurface#findAllTmPrmObject()
	 */
	@Override
	public List<BPcmPrmObject> findAllTmPrmObject() throws Exception {
		return PcmPrmObject.convertToBOList(rTmPrmObject.findAll());
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.TmPrmObjectSurface#findTmPrmObjectById(Integer id)
	 */
	@Override
	public BPcmPrmObject findTmPrmObjectById(Integer id) throws Exception {
		PcmPrmObject tmPrmObject = rTmPrmObject.findById(Long.valueOf(id)).orElse(null);
		return tmPrmObject == null ? null : tmPrmObject.toBO();
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.TmPrmObjectSurface#addTmPrmObject(cn.sunline.cls.param.infrastructure.model.bo.BTmPrmObject)
	 */
	@Override
	public void addTmPrmObject(BPcmPrmObject bTmPrmObject) throws Exception {
		PcmPrmObject tmPrmObject = new PcmPrmObject();
		tmPrmObject.updateValueFromBO(bTmPrmObject);
		rTmPrmObject.save(tmPrmObject);
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.TmPrmObjectSurface#updTmPrmObject(cn.sunline.cls.param.infrastructure.model.bo.BTmPrmObject)
	 */
	@Override
	@Transactional
	public void updTmPrmObject(BPcmPrmObject bTmPrmObject) throws Exception {
		PcmPrmObject tmPrmObject = rTmPrmObject.findById(bTmPrmObject.getId()).orElse(null);
		if (tmPrmObject == null) {
			throw new ProcessException("kite.web.common.notexist", "该数据不存在[{0}]");
		}
		tmPrmObject.updateValueFromBO(bTmPrmObject);
		rTmPrmObject.save(tmPrmObject);
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.TmPrmObjectSurface#delTmPrmObjectByIds(List<Integer> ids)
	 */
	@Override
	@Transactional
	public void delTmPrmObjectByIds(List<Integer> ids) throws Exception {
		for (Integer id : ids) {
			rTmPrmObject.deleteById(Long.valueOf(id));
		}
	}
}
