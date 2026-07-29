package cn.sunline.cls.param.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.common.exception.ProcessException;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.mapper.MapperWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.caijiajia.metrics.client.util.Constant;
import cn.sunline.cls.param.api.UnifiedParameterService;
import cn.sunline.cls.param.def.UnifiedParameter;
import cn.sunline.cls.param.infrastructure.model.bo.BPcmPrmObject;
import cn.sunline.cls.param.infrastructure.server.repos.RPcmPrmAudit;
import cn.sunline.cls.param.infrastructure.server.repos.RPcmPrmObject;
import cn.sunline.cls.param.infrastructure.shared.enums.ParamOperationDef;
import cn.sunline.cls.param.infrastructure.shared.model.PcmPrmAudit;
import cn.sunline.cls.param.infrastructure.shared.model.PcmPrmObject;
import cn.sunline.cls.param.infrastructure.shared.model.QPcmPrmObject;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.shared.query.FetchRequest;
import org.springframework.transaction.annotation.Transactional;

/**
 * 参数基础设置，包含了参数的增删改查
 *
 * @author fengliming
 */
@Service
public class UnifiedParameterServiceImpl implements UnifiedParameterService {

    /**
     * xstream对象. xstream是线程安全的
     */
    private XStream xstream = new XStream(new DomDriver()) {
        // 目的是为了忽略不存在的字段，这种情况在参数结构变动经常发生
        @Override
        protected MapperWrapper wrapMapper(MapperWrapper next) {
            return new MapperWrapper(next) {
                @Override
                public boolean shouldSerializeMember(@SuppressWarnings("rawtypes") Class definedIn, String fieldName) {
                    return definedIn != Object.class ? super.shouldSerializeMember(definedIn, fieldName) : false;
                }

            };
        }
    };

    @Value("#{'${caijiajia.bpm.checkParams}'.split(',')}")
    private  List<String> checkParams;

	@Autowired
	private ParamConfplusProcessor paramConfplusProcessor;
	
	@Autowired
	private ParameterConfplusPusher confPlusPusher;
	
	@Value("${confplus.flag:false} ")
	private Boolean confplusEnable;
	

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RPcmPrmObject rPrmObject;

	@Autowired
	private RPcmPrmAudit rPrmAudit;

	private Logger logger = LoggerFactory.getLogger(getClass());

	public static final String GLOBAL_KEY = "*";

	public static final String APPROVAL_STATUS  ="approvalStatus";
	
	@Override
	public UnifiedParameter retrieveParameter(String key, String paramClazz, Boolean... flag) {
        Boolean b = true;
        if(flag.length > 0){
            b = flag[0];
        }
		String org = KC.threadLocal.getCurrentOrg();
		if (key == null) {
            key = GLOBAL_KEY;
        }
		if (org == null) {
			logger.warn("没有指定ORG");
			return null;
		}
		if (logger.isDebugEnabled()) {
            logger.debug("取参数[{}], org为[{}], key 为[{}]", paramClazz, org, key);
        }
		PcmPrmObject obj = rPrmObject.findByOrgAndParamKeyAndParamClass(org, key,paramClazz);
		if (obj == null) {
            return null;
        }
		UnifiedParameter result = new UnifiedParameter();
		result.setParameterXML(obj.getParamObject());
		result.setVersion(obj.getJpaVersion());

		if (logger.isDebugEnabled()) {
            logger.debug("取回参数版本：{}", result.getVersion());
        }

		if (checkParams.contains(paramClazz) ) {
		    if (!this.paramEffect(result)&& b) {
		        logger.info("参数key[{}],paramClazz[{}]正在审批中或者是审批失败,不能给予业务系统使用",key,paramClazz);
		        return null;
            }
        }

		return result;
	}

	/**
	 * @return 
	 * @exception 
	 * @author zzq
	 * @date 2020/7/5 12:11 下午
	 * <p>
	 *     给定一个参数，判断是否生效 
	 * </p>
	 */ 
	private Boolean paramEffect(UnifiedParameter parameter) {
        String xml = parameter.getParameterXML();
        Object o = xstream.fromXML(xml);
        String s = KC.json.serializerNoType(o);
        Map map = KC.json.reSerializerNoType(s, Map.class);
        String str = (String)map.get(APPROVAL_STATUS);
        if (str != null) {
            ApprovalStatus approvalStatus = ApprovalStatus.valueOf(str);
            if (ApprovalStatus.I.equals(approvalStatus) || ApprovalStatus.F.equals(approvalStatus)) {
                return false;
            }
        }
        return true;
    }

	@Override
	public Map<String, UnifiedParameter> retrieveParameter(String paramClazz,Boolean... flag) {
        Boolean b = true;
        if(flag.length > 0){
            b = flag[0];
        }
		String org = KC.threadLocal.getCurrentOrg();
		if(null == org){
			org = Constants.ORG;
		}
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;

		Map<String, UnifiedParameter> result = new HashMap<String, UnifiedParameter>();
		for (PcmPrmObject prm : rPrmObject.findAll(qPrmObject.org.eq(org).and(qPrmObject.paramClass.eq(paramClazz)))) {
			UnifiedParameter up = new UnifiedParameter();
			up.setParameterXML(prm.getParamObject());
			up.setVersion(prm.getJpaVersion());

            if (checkParams.contains(paramClazz)) {
                if (!this.paramEffect(up) && b) {
                    logger.info("参数[{}],正在审批中或者是审批失败,不能给予业务系统使用",up);
                } else {
                    result.put(prm.getParamKey(), up);
                }
            } else {
                result.put(prm.getParamKey(), up);
            }
		}
		return result;
	}

	@Override
    public List<UnifiedParameter> retrieveParameterList(String paramClazz, Boolean... flag) {
        Boolean b = true;
        if(flag.length > 0){
            b = flag[0];
        }
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
		JPAQuery<PcmPrmObject> query = new JPAQuery<PcmPrmObject>(em);
		query.from(qPrmObject);
		query.where(qPrmObject.paramClass.eq(paramClazz));
		Iterable<PcmPrmObject> result = query.fetch();
		Iterator<PcmPrmObject> iter = result.iterator();
		List<UnifiedParameter> list = new ArrayList<UnifiedParameter>();
		while (iter.hasNext()) {
			PcmPrmObject object = iter.next();
			UnifiedParameter param = new UnifiedParameter();
			param.setParameterXML(object.getParamObject());
			param.setVersion(object.getJpaVersion());

            if (checkParams.contains(paramClazz)) {
                if (!this.paramEffect(param) && b) {
                    logger.info("参数[{}],正在审批中或者是审批失败,不能给予业务系统使用",param);
                }else {
                    list.add(param);
                }
            }
		}
		return list;
	}

	@Override
	public Iterable<UnifiedParameter> retrieveParameter(int page, int pageSize, String paramClazz, Boolean... flag) {
        Boolean b = true;
        if(flag.length > 0){
            b = flag[0];
        }
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
		JPAQuery<PcmPrmObject> query = new JPAQuery<PcmPrmObject>(em);
		query.from(qPrmObject);
		query.offset((page - 1) * pageSize);
		query.limit(pageSize);
		query.where(qPrmObject.paramClass.eq(paramClazz).and(qPrmObject.org.eq(KC.threadLocal.getCurrentOrg())));
		Iterable<PcmPrmObject> iter = query.fetch();

		List<UnifiedParameter> list = new ArrayList<UnifiedParameter>();
		while (iter.iterator().hasNext()) {
			PcmPrmObject object = iter.iterator().next();
			UnifiedParameter param = new UnifiedParameter();
			param.setParameterXML(object.getParamObject());
			param.setVersion(object.getJpaVersion());

            if (checkParams.contains(paramClazz)) {
                if (!this.paramEffect(param) && b) {
                    logger.info("参数[{}],正在审批中或者是审批失败,不能给予业务系统使用",param);
                }else {
                    list.add(param);
                }
            }
		}
		return list;
	}

	@Override
	public void persistParameter(String paramClazz, String key, String paramName, UnifiedParameter param) {
		//PcmPrmObject object = rPrmObject.findByOrgAndParamClassAndParamKey(KC.threadLocal.getCurrentOrg(), paramClazz, key);
        /*
        QPcmPrmObject qPrmObject = QPcmPrmObject.PcmPrmObject;
		PcmPrmObject object = rPrmObject.findOne(qPrmObject.org.eq(KC.threadLocal.getCurrentOrg())
				.and(qPrmObject.paramKey.eq(key)).and(qPrmObject.paramClass.eq(paramClazz)));
        * */
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
		Optional<PcmPrmObject> one = rPrmObject.findOne(qPrmObject.org.eq(KC.threadLocal.getCurrentOrg()).and(qPrmObject.paramKey.eq(key)).and(qPrmObject.paramClass.eq(paramClazz)));
		PcmPrmObject object = one.get();
		PcmPrmAudit prmAudit = new PcmPrmAudit();
		prmAudit.setCreatedAt(new Date());
		prmAudit.setCreatedBy(KC.threadLocal.getUserId());
		prmAudit.setUpdatedAt(new Date());
		prmAudit.setUpdatedBy(KC.threadLocal.getUserId());
		prmAudit.setNewObject(param.getParameterXML());
		prmAudit.setOldObject(object.getParamObject());
		prmAudit.setOrg(object.getOrg());
		prmAudit.setParamClass(paramClazz);
		prmAudit.setParamOperation(ParamOperationDef.UPDATE);

		object.setParamObject(param.getParameterXML());
		object.setParamName(paramName);
		rPrmObject.save(object);
//		rPrmAudit.save(prmAudit); // 暂时没用，注释掉

	}

	@Override
	public void addParameter(String paramClazz, String key, String paramName, UnifiedParameter param) {

		PcmPrmObject object = new PcmPrmObject();
		object.setJpaVersion(0);
		object.setCreatedAt(new Date());
		object.setCreatedBy(KC.threadLocal.getUserId());
		object.setUpdatedAt(new Date());
		object.setUpdatedBy(KC.threadLocal.getUserId());
		object.setOrg(KC.threadLocal.getCurrentOrg());
		object.setParamClass(paramClazz);
		object.setParamKey(key);
		object.setParamName(paramName);
		object.setParamObject(param.getParameterXML());

		PcmPrmAudit prmAudit = new PcmPrmAudit();
		prmAudit.setCreatedAt(new Date());
		prmAudit.setCreatedBy(KC.threadLocal.getUserId());
		prmAudit.setUpdatedAt(new Date());
		prmAudit.setUpdatedBy(KC.threadLocal.getUserId());
		prmAudit.setNewObject(param.getParameterXML());
		prmAudit.setOrg(object.getOrg());
		prmAudit.setParamClass(paramClazz);
		prmAudit.setParamOperation(ParamOperationDef.INSERT);

		object.setParamObject(param.getParameterXML());
		rPrmObject.save(object);
//		rPrmAudit.save(prmAudit); // 数禾不使用
	}

	@Transactional
	@Override
	public void deleteParameter(String paramClazz, String key) throws ProcessException {
        try {
			//推送参数修改到confplus
			if(confplusEnable) {
//			paramConfplusProcessor.delParamConf(paramClazz, key);
				confPlusPusher.delProductParam(key, paramClazz);
			}
		} catch (Exception e) {
            e.printStackTrace();
        	throw new ProcessException("删除过程中出现异常！");
		}
		PcmPrmObject object = rPrmObject.findByOrgAndParamKeyAndParamClass(KC.threadLocal.getCurrentOrg(), key, paramClazz);
		rPrmObject.delete(object);
		PcmPrmAudit prmAudit = new PcmPrmAudit();
		prmAudit.setCreatedAt(new Date());
		prmAudit.setCreatedBy(KC.threadLocal.getUserId());
		prmAudit.setUpdatedAt(new Date());
		prmAudit.setUpdatedBy(KC.threadLocal.getUserId());
		prmAudit.setOldObject(object.getParamObject());
		prmAudit.setOrg(object.getOrg());
		prmAudit.setParamClass(paramClazz);
		prmAudit.setParamOperation(ParamOperationDef.DELETE);
//		rPrmAudit.save(prmAudit);
		

	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.param.api.UnifiedParameterService#getParamName(java.lang.String, java.lang.String)
	 */
	@Override
	public String getParamName(String paramClazz, String key) {
		PcmPrmObject object = rPrmObject.findByOrgAndParamKeyAndParamClass(KC.threadLocal.getCurrentOrg(), paramClazz, key);

		if (object != null) {
			return object.getParamName();
		}
		return null;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.param.api.UnifiedParameterService#getParamNameMapping(java.lang.String)
	 */
	@Override
	public Map<String, String> getParamNameMapping(String paramClazz) {
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
		JPAQuery<Tuple> query = new JPAQuery<Tuple>(em);
		query.select(qPrmObject.paramKey, qPrmObject.paramName);
		query.from(qPrmObject);
		query.where(qPrmObject.paramClass.eq(paramClazz).and(qPrmObject.org.eq(KC.threadLocal.getCurrentOrg())));
		List<Tuple> results = query.fetch();
		Map<String, String> mapping = new HashMap<String, String>();
		for (Tuple tupel : results) {
			mapping.put(tupel.get(qPrmObject.paramKey), tupel.get(qPrmObject.paramName));
		}
		return mapping;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.param.api.UnifiedParameterService#startWithRetrieveParameter(java.lang.String, java.lang.String)
	 */
	@Override
	public Map<String, UnifiedParameter> startWithRetrieveParameters(String key, String paramClazz, Boolean... flag) {
        Boolean b = true;
        if(flag.length > 0){
            b = flag[0];
        }
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
		List<PcmPrmObject> result = new JPAQueryFactory(em).selectFrom(qPrmObject)
				.where(qPrmObject.org.eq(KC.threadLocal.getCurrentOrg()),
						qPrmObject.paramClass.eq(paramClazz),
						qPrmObject.paramKey.like(key + "%"))
				.orderBy(qPrmObject.paramKey.asc())
				.fetch();
		Map<String, UnifiedParameter> map = new LinkedHashMap<String, UnifiedParameter>();
		for (PcmPrmObject object : result) {
			UnifiedParameter param = new UnifiedParameter();
			param.setParameterXML(object.getParamObject());
			param.setVersion(object.getJpaVersion());
            if (checkParams.contains(paramClazz) ) {
                if (!this.paramEffect(param)&& b) {
                    logger.info("参数[{}],正在审批中或者是审批失败,不能给予业务系统使用",param);
                }else {
                    map.put(object.getParamKey(), param);
                }
            }
		}
		return map;
	}

    @Override
    public Boolean existName(String name) {
	    if (name == null ) {
            return false ;
        }
	    if (name.trim().length() == 0) {
	        return false ;
        }
		List<String> list = new ArrayList<>();
		list.add(ProductGroup.class.getCanonicalName());
		list.add(Product.class.getCanonicalName());
		list.add(ProductSub.class.getCanonicalName());
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
        long l = new JPAQueryFactory(em).selectFrom(qPrmObject)
                .where(qPrmObject.paramName.eq(name),
						qPrmObject.paramClass.in(list))
                .fetchCount();
        if(l > 0){
            return true;
        }else {
           return false;
        }
    }

	@Override
	public Map<String, UnifiedParameter> startWithRetrieveParametersAll(String paramClazz) {
		QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;
		List<PcmPrmObject> result = new JPAQueryFactory(em).selectFrom(qPrmObject)
				.where(qPrmObject.org.eq(KC.threadLocal.getCurrentOrg()),
						qPrmObject.paramClass.eq(paramClazz))
				.orderBy(qPrmObject.paramKey.asc())
				.fetch();
		Map<String, UnifiedParameter> map = new LinkedHashMap<String, UnifiedParameter>();
		for (PcmPrmObject object : result) {
			UnifiedParameter param = new UnifiedParameter();
			param.setParameterXML(object.getParamObject());
			param.setVersion(object.getJpaVersion());
			map.put(object.getParamKey(), param);
		}
		return map;
	}

    /**
     * 参数查询
     *
     * @param request
     * @return
     */
    @Override
    public Iterable<BPcmPrmObject> getFetchResponse(FetchRequest request, String paramClazz) {
        // TODO 暂时全返回
        QPcmPrmObject qPrmObject = QPcmPrmObject.pcmPrmObject;

//		FetchResponse response = new FetchResponse();
//		List<Serializable[]> data = new ArrayList<Serializable[]>();
//		List<String> fields = request.getFields();
        Iterable<PcmPrmObject> iter = rPrmObject.findAll(qPrmObject.paramClass.eq(paramClazz));
        // .and(qPrmObject.delStatus.ne(DelFlag.D))
        
        return PcmPrmObject.convertToBOList(iter);
    }





}
