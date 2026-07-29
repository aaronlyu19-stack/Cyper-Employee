package cn.sunline.cls.base.surface.impl;

import cn.sunline.cls.base.surface.api.code.CodeSurface;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.enums.Status;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
import cn.sunline.web.infrastructure.model.bo.BKwCode;
import cn.sunline.web.infrastructure.model.bo.BKwCodeType;
import cn.sunline.web.infrastructure.server.repos.RKwCode;
import cn.sunline.web.infrastructure.server.repos.RKwCodeType;
import cn.sunline.web.infrastructure.shared.model.KwCode;
import cn.sunline.web.infrastructure.shared.model.KwCodeType;
import cn.sunline.web.infrastructure.shared.model.QKwCode;
import cn.sunline.web.infrastructure.shared.model.QKwCodeType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;

/** 
 * <p>
 * 字典实现类
 * </p>
 * @version 1.0 2017年11月3日 Zcoup 修改内容:初版
 */
@Service
@Transactional
public class CodeSurfaceImpl implements CodeSurface {

	@Autowired
	private RKwCode rKwCode;

	@Autowired
	private RKwCodeType rKwCodeType;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QKwCode qKwCode = QKwCode.kwCode;
	
	QKwCodeType qKwCodeType = QKwCodeType.kwCodeType;

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeSurface#getCodes(java.lang.String)
	 */
	@Override
	public List<BKwCode> getCodes(String codeType) {
//		// 查询本机构下的字典类型，如果存在，则直接取本机构下的字典类型下的所有数据
//		KwCodeType KwCodeType = rKwCodeType.findOne(qKwCodeType.typeCode.eq(codeType)).get();
//		if (KwCodeType != null) {
//			JPAQuery<KwCode> q = new JPAQuery<KwCode>(em);
//			q.select(qKwCode);
//			q.from(qKwCode).where(qKwCode.typeCode.eq(codeType).and(qKwCode.org.eq(KC.threadLocal.getCurrentOrg()))
//					.and(qKwCode.status.eq(Status.N))).orderBy(qKwCode.codeIndex.asc());// 0:正常
//			List<KwCode> KwCodeList = q.fetch();
//			return KwCode.convertToBOList(KwCodeList);
//		} else {
//			// 该字典类型属于系统字典类型，取该类型下的系统字典和本机构下的字典
//			// 获取root机构下的字典数据
//			JPAQuery<KwCode> query = new JPAQuery<KwCode>(em);
//			query.select(qKwCode);
//			query.from(qKwCode)
//					.where(qKwCode.typeCode.eq(codeType).and(qKwCode.org.eq("root")).and(qKwCode.status.eq(Status.N)))
//					.orderBy(qKwCode.codeIndex.asc());// 0:正常
//			List<KwCode> kwCodes = query.fetch();
//			// 获取本机构下的字典数据
//			JPAQuery<KwCode> query2 = new JPAQuery<KwCode>(em);
//			query2.select(qKwCode);
//			query2.from(qKwCode).where(qKwCode.typeCode.eq(codeType).and(qKwCode.org.eq(KC.threadLocal.getCurrentOrg()))
//					.and(qKwCode.status.eq(Status.N))).orderBy(qKwCode.codeIndex.asc());// 0:正常
//			List<KwCode> KwCodes2 = query2.fetch();
//			kwCodes.addAll(KwCodes2);
//			return KwCode.convertToBOList(kwCodes);
//		}
		List<KwCode> list = new JPAQueryFactory(em).selectFrom(qKwCode).where(qKwCode.typeCode.eq(codeType), qKwCode.org.eq(KC.threadLocal.getCurrentOrg()), qKwCode.status.eq(Status.N)).fetch();
		return KwCode.convertToBOList(list);
	}
	


	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeSurface#getCodesAsMap(boolean, java.lang.String)
	 */
	@Override
	@Deprecated
	public Map<String, LinkedHashMap<String, String>> getCodesAsMap(boolean showLabel, String... codeTypes) {
		Map<String, LinkedHashMap<String, String>> codeTypeMap = new HashMap<String, LinkedHashMap<String, String>>();
		Iterable<KwCode> codeList;
		if (codeTypes != null && codeTypes.length > 0) {
			codeList = rKwCode.findAll(qKwCode.typeCode.in(codeTypes).and(qKwCode.org.eq(KC.threadLocal.getCurrentOrg())));
		} else {
			codeList = rKwCode.findAll(qKwCode.org.eq(KC.threadLocal.getCurrentOrg()));
		}

		if (codeList != null) {
			for (KwCode code : codeList) {
				String codeType = code.getTypeCode();
				String key = code.getCode();
				String value = showLabel ? (key + " - " + code.getNameCn()) : code.getNameCn();
				if (codeTypeMap.containsKey(codeType)) {
					codeTypeMap.get(codeType).put(key, value);
				} else {
					LinkedHashMap<String, String> codeMap = new LinkedHashMap<String, String>();
					codeMap.put(key, value);
					codeTypeMap.put(codeType, codeMap);
				}
			}
		}
		return codeTypeMap;
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeSurface#getCodeListAsMap(java.lang.String)
	 */
	@Override
	public Map<String, List<BKwCode>> getCodeListAsMap(String... codeTypes) {
		if (KC.threadLocal.getCurrentOrg() == null) {
			throw new ProcessException("kite.web.controler.currentOrgEmpty", "当前机构为空");
		}
//		Map<String, List<BKwCode>> codeTypeMap = new HashMap<String, List<BKwCode>>();
//		Map<String, List<BKwCode>> rootCodeListMap = getCodeListAsMap("root", codeTypes);
//		// 先查询root机构的字典
//		codeTypeMap.putAll(rootCodeListMap);
//		if (!"root".equals(KC.threadLocal.getCurrentOrg())) {
//			// 再查询当前机构的字典覆盖root机构相同字典类型
//			Map<String, List<BKwCode>> currentCodeListMap = getCodeListAsMap(KC.threadLocal.getCurrentOrg(), codeTypes);
//			codeTypeMap.putAll(currentCodeListMap);
//		}
//		return codeTypeMap;
		return getCodeListAsMap(KC.threadLocal.getCurrentOrg(), codeTypes);
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeSurface#getCodeListAsMap(java.lang.String, java.lang.String)
	 */
	@Override
	public Map<String, List<BKwCode>> getCodeListAsMap(String org, String... codeTypes) {
		Map<String, List<BKwCode>> codeTypeMap = new HashMap<String, List<BKwCode>>();
		List<KwCode> codeList;
		JPAQuery<KwCode> query = new JPAQuery<KwCode>(em);
		BooleanExpression exp = qKwCode.status.eq(Status.N).and(qKwCode.org.eq(org));
		if (codeTypes != null && codeTypes.length > 0) {
			exp = exp.and(qKwCode.typeCode.in(codeTypes));
		}
		query.select(qKwCode);
		query.from(qKwCode).where(exp).orderBy(qKwCode.codeIndex.asc());// 0:正常
		codeList = query.fetch();
		if (codeList != null) {
			for (KwCode code : codeList) {
				String codeType = code.getTypeCode();
				if (codeTypeMap.containsKey(codeType)) {
					codeTypeMap.get(codeType).add(code.toBO());
				} else {
					List<BKwCode> list = new ArrayList<BKwCode>();
					list.add(code.toBO());
					codeTypeMap.put(codeType, list);
				}
			}
		}
		return codeTypeMap;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#fetchCodeList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@SuppressWarnings({"rawtypes"})
	@Override
	public FetchResponse fetchCodeList(FetchRequest request) throws Exception {
		// 表达式构建
		BooleanBuilder exp = new BooleanBuilder();
		String tmp = null;
		if (request.getParameter(KwCode.P_TYPE_CODE) != null) {
			tmp = request.getParameter(KwCode.P_TYPE_CODE).toString();
			if (StringUtils.isNotBlank(tmp)) {
				String typeCode = URLDecoder.decode(tmp,"UTF-8");
				exp = exp.and(qKwCode.typeCode.eq(typeCode));
			}
		}
		if (request.getParameter(KwCode.P_CODE) != null) {
			tmp = request.getParameter(KwCode.P_CODE).toString();
			if (StringUtils.isNotBlank(tmp)) {
				String code = URLDecoder.decode(tmp,"UTF-8");
				exp = exp.and(qKwCode.code.likeIgnoreCase("%" + code + "%"));
			}
		}
		if (request.getParameter(KwCode.P_NAME_CN) != null) {
			tmp = request.getParameter(KwCode.P_NAME_CN).toString();
			if (StringUtils.isNotBlank(tmp)) {
				String nameCn = URLDecoder.decode(tmp,"UTF-8");
				exp = exp.and(qKwCode.nameCn.likeIgnoreCase("%" + nameCn + "%"));
			}
		}
		if (request.getParameter(KwCode.P_NAME) != null) {
			tmp = request.getParameter(KwCode.P_NAME).toString();
			if (StringUtils.isNotBlank(tmp)) {
				String name = URLDecoder.decode(tmp,"UTF-8");
				exp = exp.and(qKwCode.name.likeIgnoreCase("%" + name + "%"));
			}
		}
		
		JPAQuery<KwCode> query = new JPAQuery<KwCode>(em).select(qKwCode).from(qKwCode)
				.where(exp, qKwCode.org.eq(KC.threadLocal.getCurrentOrg()))/*.orderBy(qKwCode.codeIndex.asc())*/;
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qKwCode).build();
		
//		if (KiteWebConstant.ORG_ROOT.equals(KC.threadLocal.getCurrentOrg())) {
//			// 当前就是root
//			JPAQuery<KwCode> query = new JPAQuery<KwCode>(em).select(qKwCode).from(qKwCode)
//					.where(exp, qKwCode.org.eq(KiteWebConstant.ORG_ROOT));
//			return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qKwCode).build();
//		} else {
//			// 当前不是root机构
//			JPAQuery<KwCode> query = new JPAQuery<KwCode>(em).select(qKwCode).from(qKwCode)
//					.where(exp, qKwCode.org.in(KC.threadLocal.getCurrentOrg(), KiteWebConstant.ORG_ROOT));
//			
//			// 获取分页信息，并重置为全量查询
////			Integer page = request.getPage();
////			Integer pageSize = request.getPageSize();
//			request.setPage(1);
//			request.setPageSize(null);
//			
//			FetchResponse<KwCode> resp = new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qKwCode).build();
//			List<KwCode> all = resp.getRows();
//			
//			// 获取重复的code
//			List<String> repeatCodes = new JPAQueryFactory(em).select(qKwCode.code).from(qKwCode)
//					.where(qKwCode.org.eq(KC.threadLocal.getCurrentOrg())
//							.and(qKwCode.code.in(JPAExpressions.select(qKwCode.code).from(qKwCode)
//									.where(qKwCode.org.eq(KiteWebConstant.ORG_ROOT)))))
//					.fetch();
//			
//			for (int i=0; i<all.size(); i++) {
//				KwCode code = new KwCode();
//				code.updateFromMap((Map<String, Serializable>)all.get(i));
//				// 去除重复root的
//				if (repeatCodes.contains(code.getCode()) && KiteWebConstant.ORG_ROOT.equals(code.getOrg())) {
//					all.remove(i);
//					i --;
//				}
//				// 去除root逻辑删除的
//				if (null != code.getDelFlag() && code.getDelFlag() == DelFlag.D) {
//					all.remove(i);
//					i --;
//				}
//			}
//			
////			// 新构建分页
////			Integer start = (page - 1) * pageSize;
////			Integer end = start + pageSize < all.size() ? start + pageSize : all.size();
////			List<KwCode> newList = all.subList(start, end);
////			resp.setRows(newList);
//			resp.setRows(all);
//			resp.setTotal(all.size());
//			return resp;
//		}
	}

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#saveCode(cn.sunline.web.infrastructure.model.bo.BKwCode)
	 */
	@Override
	@Transactional
	public BKwCode saveCode(BKwCode bKwCode) throws Exception {
//		KwCode find = rKwCode.findByCodeAndTypeCodeAndOrg(bKwCode.getCode(), bKwCode.getTypeCode(), KC.threadLocal.getCurrentOrg());
//		KwCode newCode = new KwCode();
//		if (null == find) {
//			// 查无记录，直接过
//		} else if (null != find.getDelFlag() && find.getDelFlag() != DelFlag.D) {
//			// 存在记录，但记录被逻辑删除了，所以就在这条记录上更新数据
//			find.setDelFlag(DelFlag.N);
//			newCode = find;
//		} else {
//			// 存在记录，逻辑删除状态正常，报错
//			throw new ProcessException("kite.web.controler.codeRepeatWithSystemCode", "字典编码与系统字典重复");
//		}
//		newCode.updateValueFromBO(bKwCode);
//		newCode.setOrg(KC.threadLocal.getCurrentOrg());
//		newCode.setUpdateTime(new Date());
//		newCode.setUpdateUser(KC.threadLocal.getUserId());
//		newCode.setCreateTime(new Date());
//		newCode.setCreateUser(KC.threadLocal.getUserId());
//		return rKwCode.save(newCode).toBO();
		
		KwCode find = rKwCode.findByCodeAndTypeCodeAndOrg(bKwCode.getCode(), bKwCode.getTypeCode(), KC.threadLocal.getCurrentOrg());
		if (null != find) {
			throw new ProcessException("kite.web.controler.codeRepeatWithSystemCode", "字典编码与系统字典重复");
		}
		find = new KwCode();
		find.updateValueFromBO(bKwCode);
		find.setOrg(KC.threadLocal.getCurrentOrg());
		find.setUpdatedAt(new Date());
		find.setUpdatedBy(KC.threadLocal.getUserId());
		find.setCreatedAt(new Date());
		find.setCreatedBy(KC.threadLocal.getUserId());
		return rKwCode.save(find).toBO();
	}

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#deleteCode(java.lang.String)
	 */
	@Override
	@Transactional
	public void deleteCode(List<String> ids) throws Exception {
//		for (String id : ids) {
//			KwCode find = rKwCode.getOne(id);
//			if (find.getOrg().equals(KiteWebConstant.ORG_ROOT) && !KC.threadLocal.getCurrentOrg().equals(KiteWebConstant.ORG_ROOT)) {
//				// 当前不是根机构：删除根机构下的=在当前机构下新建一条字典并标记为逻辑删除
//				KwCode currOrgDelCode = new KwCode();
//				KC.bean.copyProperties(find, currOrgDelCode);
//				currOrgDelCode.setDelFlag(DelFlag.D);
//				this.saveCode(currOrgDelCode.toBO());
//			} else {
//				rKwCode.deleteById(id);
//			}
//		}
		for (String id : ids) {
			rKwCode.deleteById(Long.valueOf(id));
		}
	}

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#findByOrg(java.lang.String)
	 */
	@Override
	public List<BKwCodeType> findByOrg(String org) throws Exception {
		JPAQuery<QKwCodeType> jpa = new JPAQuery<QKwCodeType>(em);
		return KwCodeType.convertToBOList(jpa.select(qKwCodeType).from(qKwCodeType).where(qKwCodeType.org.eq(org)).orderBy(qKwCodeType.typeIndex.asc()).fetch());

	}

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#findById(java.lang.String)
	 */
	@Override
	public BKwCode findById(String id) throws Exception {
		KwCode kwCode = rKwCode.findById(Long.valueOf(id)).orElse(null);
		return kwCode == null ? null : kwCode.toBO();
	}


	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#updateCode(cn.sunline.web.infrastructure.model.bo.BKwCode)
	 */
	@Override
	@Transactional
	public void updateCode(BKwCode bKwCode) throws Exception {
//		KwCode kwCode = rKwCode.getOne(bKwCode.getId());
//		if (KiteWebConstant.ORG_ROOT.equals(kwCode.getOrg()) && !KiteWebConstant.ORG_ROOT.equals(KC.threadLocal.getCurrentOrg())) {
//			// 当前不是根机构：修改的是root机构的 则 新增一条本机构数据
//			bKwCode.setId(null);
//			bKwCode.setTypeCode(kwCode.getTypeCode());
//			this.saveCode(bKwCode);
//		} else {
//			kwCode.updateValueFromBO(bKwCode);
//			kwCode.setCode(bKwCode.getCode());
//			kwCode.setName(bKwCode.getName());
//			kwCode.setNameCn(bKwCode.getNameCn());
//			kwCode.setCodeIndex(bKwCode.getCodeIndex());
//			kwCode.setStatus(bKwCode.getStatus());
//			kwCode.setCodeMapping(bKwCode.getCodeMapping());
//			kwCode.setUpdateUser(KC.threadLocal.getUserId());
//			kwCode.setUpdateTime(new Date());
//			rKwCode.save(kwCode);
//		}

		KwCode kwCode = rKwCode.findById(bKwCode.getId()).orElse(null);
		kwCode.updateValueFromBO(bKwCode);
		kwCode.setCode(bKwCode.getCode());
		kwCode.setName(bKwCode.getName());
		kwCode.setNameCn(bKwCode.getNameCn());
		kwCode.setCodeIndex(bKwCode.getCodeIndex());
		kwCode.setStatus(bKwCode.getStatus());
		kwCode.setCodeMapping(bKwCode.getCodeMapping());
		kwCode.setUpdatedBy(KC.threadLocal.getUserId());
		kwCode.setUpdatedAt(new Date());
		rKwCode.save(kwCode);
		
	}

	@Override
	public List<BKwCode> findByCodeType(String codeType) throws Exception {
		return KwCode.convertToBOList(rKwCode.findAll(qKwCode.typeCode.eq(codeType)));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	public FetchResponse getValuesAsCriteria(FetchRequest request) throws Exception {

		JPAQuery<KwCode> query = new JPAQuery<KwCode>(em);
		query.from(qKwCode);
		
		if ("all".equals(request.getParameter(KwCode.P_TYPE_CODE))) {
			return new FetchResponse<KwCode>();
		}

		BooleanExpression currOrg = codeCondition(KC.threadLocal.getCurrentOrg(), request, qKwCode);

		BooleanExpression rootOrg = codeCondition("root", request, qKwCode);

		query.where(currOrg.or(rootOrg)).distinct();
		// List<KwCode> fetch = query.where(currOrg.or(rootOrg)).fetch();

		FetchResponse<KwCode> build = new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qKwCode).build();
		List<KwCode> rows = build.getRows();
		List<KwCode> rows1 = build.getRows();
		for (int i = 0; i < rows.size(); i++) {
			for (int j = 0; j < rows1.size(); j++) {
				KwCode kwCode = new KwCode();
				kwCode.updateFromMap((Map<String, Serializable>)rows.get(i));
				KwCode kwCode1 = new KwCode();
				kwCode1.updateFromMap((Map<String, Serializable>)rows1.get(j));
				if (!kwCode.getOrg().equals(kwCode1.getOrg()) && kwCode.getCode().equals(kwCode1.getCode())) {
					rows.remove(i);
					i--;
					break;
				}
			}
		}
		build.setRows(rows);
		return build;
//		BooleanExpression expression = null;
//		if(request.getParameter(KwCode.P_TypeCode) != null){
//			String codeType = request.getParameter(KwCode.P_TypeCode).toString();
//				expression = qKwCode.typeCode.eq(codeType).and(qKwCode.org.eq((KC.threadLocal.getCurrentOrg())));
//		}
//		expression= condition(request, expression, qKwCode);
//		//本机构下的数据字典 //TODO
//		List<KwCode> currCode = query.where(expression).fetch();
//		//root机构下的的数据字典
//		List<KwCode> rootCode = findOrgEqRoot(request);
//		
//		List<KwCode> codes = new ArrayList<KwCode>();
//		Set<String> repeat = new HashSet<String>();
//		for(KwCode code : currCode){
//			codes.add(code);
//			repeat.add(code.getCode());
//		}
//		for(KwCode rcode : rootCode){
//			if(!repeat.contains(rcode.getCode())){
//				codes.add(rcode);
//				repeat.add(rcode.getCode());
//			}
//		}
//		int startRow = (request.getPage()-1)*request.getPageSize();
//		int endRow = startRow + request.getPageSize() -1;
//		endRow = endRow > codes.size() ? codes.size() : endRow;
//		
//		FetchResponse<KwCode> fetch=new FetchResponse<>();
//		fetch.setRows(codes.subList(startRow, endRow));
//		fetch.setTotal(codes.size());
//		return fetch;

	}

	/**
	 * <p>
	 * 字典的查询条件
	 * </p>
	 * 
	 * @return
	 * @throws Exception
	 */
	private BooleanExpression codeCondition(String org, FetchRequest request, QKwCode qKwCode) throws Exception {
		BooleanExpression expression = null;
		if (request.getParameter(KwCode.P_TYPE_CODE) != null) {
			String codeType = request.getParameter(KwCode.P_TYPE_CODE).toString();
			expression = qKwCode.typeCode.eq(codeType).and(qKwCode.org.eq(org));
		}
		return condition(request, expression, qKwCode);
	}

	/**
	 * <p>
	 * 条件
	 * </p>
	 * 
	 * @param request
	 * @param expression
	 * @param qKwCode
	 * @return
	 * @throws Exception
	 */
	private BooleanExpression condition(FetchRequest request, BooleanExpression expression, QKwCode qKwCode)
			throws Exception {

		if (request.getParameter(KwCode.P_CODE) != null) {
			expression = expression.and(qKwCode.code.like("%" + request.getParameter(KwCode.P_CODE).toString() + "%"));
		}
		if (request.getParameter(KwCode.P_NAME) != null) {
			expression = expression.and(qKwCode.name.like("%" + request.getParameter(KwCode.P_NAME).toString() + "%"));
		}
		if (request.getParameter(KwCode.P_NAME_CN) != null) {
			String nameCn = URLDecoder.decode(request.getParameter(KwCode.P_NAME_CN).toString(), "UTF-8");
			expression = expression.and(qKwCode.nameCn.like("%" + nameCn + "%"));
		}
		return expression;
	}

	/**
	 * <p>
	 * 查询机构为root的数据字典
	 * </p>
	 * 
	 * @param request
	 * @return
	 * @throws Exception
	 */
//	private List<KwCode> findOrgEqRoot(FetchRequest request) throws Exception{
//		QKwCode qKwCode = QKwCode.kwCode;
//		JPAQuery<KwCode> query = new JPAQuery<KwCode>(em);
//		query.from(qKwCode);
//		BooleanExpression expression=null;
//		if(request.getParameter(KwCode.P_TypeCode) != null){
//			String codeType = request.getParameter(KwCode.P_TypeCode).toString();
//			expression = qKwCode.typeCode.eq(codeType).and(qKwCode.org.eq("root"));
//		}
//
//		expression=condition(request, expression, qKwCode);
//		return  query.where(expression).fetch();
//	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeTypeSurface#fetchCodeTypeList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	@SuppressWarnings({"rawtypes"})
	public FetchResponse fetchCodeTypeList(FetchRequest request) throws UnsupportedEncodingException {
		JPAQuery<KwCodeType> q = new JPAQueryFactory(em).select(qKwCodeType);
		q.from(qKwCodeType);
		BooleanExpression expr = qKwCodeType.id.eq(qKwCodeType.id);
		// qKwCodeType.org.eq(KC.threadLocal.getCurrentOrg());
		if (request.getParameter("typeCode") != null) {
			expr = expr.and(qKwCodeType.typeCode.like("%" + request.getParameter("typeCode").toString() + "%"));
		}
		if (request.getParameter("typeNameCn") != null) {
			String typeNameCn = new String(request.getParameter("typeNameCn").toString().getBytes(), "UTF-8");
			typeNameCn = URLDecoder.decode(typeNameCn, "UTF-8");
			expr = expr.and(qKwCodeType.typeNameCn.like("%" + typeNameCn + "%"));
		}
		if (request.getParameter("typeName") != null) {
			expr = expr.and(qKwCodeType.typeName.like("%" + request.getParameter("typeName").toString() + "%"));
		}

		q.where(expr);
		return new JPAQueryFetchResponseBuilder(request, q).addFieldMapping(KwCodeType.P_ID, qKwCodeType.id)
				.addFieldMapping(KwCodeType.P_TYPE_CODE, qKwCodeType.typeCode)
				.addFieldMapping(KwCodeType.P_TYPE_NAME, qKwCodeType.typeName)
				.addFieldMapping(KwCodeType.P_TYPE_NAME_CN, qKwCodeType.typeNameCn)
				.addFieldMapping(KwCodeType.P_TYPE_INDEX, qKwCodeType.typeIndex)
				.addFieldMapping(KwCodeType.P_PARENT_CODE, qKwCodeType.parentCode)
				.addFieldMapping(KwCodeType.P_REMARK, qKwCodeType.remark).build();
	}

	/*
	 * (non-Javadoc)
	 * @see
	 * cn.sunline.web.surfaceImpl.CodeTypeSurface#saveCodeType(cn.sunline.web.infrastructure.shared.model.KwCodeType)
	 */
	@Override
	@Transactional
	public BKwCodeType saveCodeType(BKwCodeType tmCodeType) throws Exception {
		String parentCode = tmCodeType.getParentCode();
		if (parentCode != null) {
			String[] s = parentCode.split("-");
			if (s.length == 1) {
				parentCode = s[0];
			} else {
				parentCode = s[1];
			}
		}
		tmCodeType.setOrg(KC.threadLocal.getCurrentOrg());
		tmCodeType.setParentCode(parentCode);
		tmCodeType.setAllowDel(null == tmCodeType.getAllowDel() ? Indicator.N : tmCodeType.getAllowDel());
		return rKwCodeType.save(new KwCodeType(tmCodeType)).toBO();
	}

	/*
	 * (non-Javadoc)
	 * @see
	 * cn.sunline.web.surfaceImpl.CodeTypeSurface#updateCodeType(cn.sunline.web.infrastructure.shared.model.KwCodeType)
	 */
	@Override
	@Transactional
	public BKwCodeType updateCodeType(BKwCodeType tmCodeType) throws Exception {
		KwCodeType find = rKwCodeType.getOne(tmCodeType.getId());
		find.setTypeName(tmCodeType.getTypeName());
		find.setTypeNameCn(tmCodeType.getTypeNameCn());
		find.setTypeIndex(tmCodeType.getTypeIndex());
		find.setParentCode(tmCodeType.getParentCode());
		find.setRemark(tmCodeType.getRemark());
		find.setAllowDel(tmCodeType.getAllowDel());

		return rKwCodeType.save(find).toBO();
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeTypeSurface#deleteCodeType(java.lang.Integer)
	 */
	@Override
	@Transactional
	public void deleteCodeType(List<String> ids) throws Exception {
		for(String id : ids) {
			BKwCodeType codeType = this.findTypeCodeById(id);
			if (Indicator.N.equals(codeType.getAllowDel())) {
				// 不允许删除，抛出错误
				throw new ProcessException("codeType.allowDel.deny", "字典类型[{0}]未被允许删除", codeType.getTypeCode());
			} else {
				// 删除字典和字典类型
//				new JPAQueryFactory(em).delete(qKwCode).where(qKwCode.typeCode.eq(codeType.getTypeCode()), qKwCode.org.eq(KC.threadLocal.getCurrentOrg())).execute();
				rKwCode.deleteAll(rKwCode.findAll(qKwCode.typeCode.eq(codeType.getTypeCode()).and(qKwCode.org.eq(KC.threadLocal.getCurrentOrg()))));
				rKwCodeType.deleteById(codeType.getId());
			}
//			BKwCodeType codeType = this.findTypeCodeById(id);
//			// 查找该类型下的字典类型一起删除
//			List<String> underThisIds = this.findCodeTypeIdsByParentCode(codeType.getTypeCode());
//			if (null != underThisIds && underThisIds.size() > 0) {
//				this.deleteCodeType(underThisIds);
//			}
//			// 删除类型下的字典
//			List<String> codeStrs = new JPAQueryFactory(em).select(qKwCode.id).from(qKwCode).where(qKwCode.typeCode
//					.in(JPAExpressions.select(qKwCodeType.typeCode).from(qKwCodeType).where(qKwCodeType.id.eq(id)))).fetch();
//			if (null != codeStrs && codeStrs.size() > 0) {
//				throw new ProcessException("kwCodeType.codeUnderTypeCode", "该类型下存在字典不允许删除");
//			}
//			this.deleteCode(codeStrs);
//			// 删除类型
//			rKwCodeType.deleteById(id);
		}
	}

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#findCodeTypeByParentCode(java.lang.String)
	 */
	@Override
	public List<Long> findCodeTypeIdsByParentCode(String parentCode) throws Exception {
		List<Long> list = new JPAQueryFactory(em).select(qKwCodeType.id).from(qKwCodeType).where(qKwCodeType.parentCode.eq(parentCode)).fetch();
		return list;
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeTypeSurface#findById(java.lang.Integer)
	 */
	@Override
	public BKwCodeType findTypeCodeById(String id) throws Exception {
		KwCodeType kwCodeType = rKwCodeType.findById(Long.valueOf(id)).orElse(null);
		return kwCodeType == null ? null : kwCodeType.toBO();
	}

	@Override
	public List<BKwCode> findByCodeType(String codeType, String org) throws Exception {
		return null;
	}

	@Override
	public List<BKwCodeType> findByOrgAndCurrOrg(String org, String currOrg) throws Exception {
		return null;
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeTypeSurface#findByCodeType(java.lang.String, java.lang.String)
	 */
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.web.surfaceImpl.CodeTypeSurface#findByOrgAndCurrOrg(java.lang.String, java.lang.String)
	 */

	/* (non-Javadoc)
	 * @see cn.sunline.web.surface.CodeSurface#findCodeType(cn.sunline.web.infrastructure.model.bo.BKwCodeType)
	 */
	@Override
	public List<BKwCodeType> findCodeType(BKwCodeType codeType) throws Exception {
		JPAQuery<KwCodeType> query = new JPAQuery<KwCodeType>(em).select(qKwCodeType).from(qKwCodeType).where(qKwCodeType.org.eq(KC.threadLocal.getCurrentOrg()));
		
		BooleanBuilder expr = new BooleanBuilder();
		if (StringUtils.isNotBlank(codeType.getTypeCode())) {
			expr = expr.and(qKwCodeType.typeCode.likeIgnoreCase("%" + codeType.getTypeCode().toString() + "%"));
		}
		if (StringUtils.isNotBlank(codeType.getTypeNameCn())) {
			String typeNameCn = new String(codeType.getTypeNameCn().toString().getBytes(), "UTF-8");
			typeNameCn = URLDecoder.decode(typeNameCn, "UTF-8");
			expr = expr.and(qKwCodeType.typeNameCn.likeIgnoreCase("%" + typeNameCn + "%"));
		}
		if (StringUtils.isNotBlank(codeType.getTypeName())) {
			expr = expr.and(qKwCodeType.typeName.likeIgnoreCase("%" + codeType.getTypeName() + "%"));
		}
		
		List<KwCodeType> list = query.where(expr).fetch();
		return KwCodeType.convertToBOList(list);
	}

}
