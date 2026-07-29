package cn.sunline.cls.param.sdk;

import java.io.Serializable;
import java.util.*;

import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.mapper.MapperWrapper;

import cn.sunline.cls.param.api.UnifiedParameterService;
import cn.sunline.cls.param.def.OmnibusFee;
import cn.sunline.cls.param.def.OmnibusFeeDetails;
import cn.sunline.cls.param.enums.OmnibusFeeType;

/**
 * 全局统一参数获取服务、本地缓存
 *
 * @author linxch
 */
@Component
public class UnifiedParameterFacility {

	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Value("${confplus.flag:false} ")
	private Boolean confplusEnable;

	@Autowired(required=false)
	private UnifiedParameterService unifiedParameterService;
	
	@Autowired
	private QueryParamConfplusProcessor paramConfplusProcessor;
	
	@Autowired
	private ParameterConfplusPuller confplusPuller;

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

	/**
	 * 取单个参数
	 *
	 * @param key
	 * @param paramClazz
	 * @return
	 */
	public <T extends Serializable> T retrieveParameterObject(String key, Class<T> paramClazz) {
		return retrieveParameterObject(key, paramClazz.getCanonicalName());
	}
	
	@SuppressWarnings({ "unchecked" })
	public <T extends Serializable> T retrieveParameterObject(String key, String paramClazzName) {
		logger.debug("获取参数Key[{}],Class[{}].", key, paramClazzName);
	/*	if(!confplusEnable) {
			UnifiedParameter param = unifiedParameterService.retrieveParameter(key, paramClazzName);
			if (param != null) {
				logger.trace("获取参数为:{}", param.getParameterXML());
				return (T) xstream.fromXML(param.getParameterXML());
			}
		}else {*/
			return (T)confplusPuller.queryProductParam(key, paramClazzName);
		//}
		//return null;
	}

	public <T extends Serializable> Map<String, T> retrieveParameterObject(Class<T> paramClazz) {
		return retrieveParameterObject(paramClazz.getCanonicalName());
	}

	@SuppressWarnings({ "unchecked" })
	public <T extends Serializable> Map<String, T> retrieveParameterObject(String paramClazzName) {
		logger.debug("获取参数集合Class[{}].", paramClazzName);
		Map<String, T> result = new HashMap<String, T>();
		/*if(!confplusEnable) {
			Map<String, UnifiedParameter> params = unifiedParameterService.retrieveParameter(paramClazzName);
			for (Entry<String, UnifiedParameter> entry : params.entrySet()) {
				String content = entry.getValue().getParameterXML();
				logger.trace(content);
				T param = (T) xstream.fromXML(content);
				result.put(entry.getKey(), param);
			}
		}else {*/
			result = confplusPuller.queryProductParamMap(paramClazzName);
		//}
		logger.debug("获取参数共{}条.", result.size());
		return result;
	}


	/**
	 * 从起始位置匹配获取参数集
	 *
	 * @param key
	 * @param paramClazz
	 * @return
	 */
	public <T extends Serializable> Map<String, T> startWithRetrieveParameters(String key, Class<T> paramClazz) {
		return startWithRetrieveParameters(key, paramClazz.getCanonicalName());
	}

	/**
	 * 从起始位置匹配获取参数集
	 *
	 * @param key
	 * @param paramClazzName
	 * @return
	 */
	@SuppressWarnings({ "unchecked" })
	public <T extends Serializable> Map<String, T> startWithRetrieveParameters(String key, String paramClazzName) {
		logger.debug("从起始位置匹配获取参数Key[{}],Class[{}].", key, paramClazzName);
		Map<String, T> result = new LinkedHashMap<String, T>();
		/*if(!confplusEnable) {
			Map<String, UnifiedParameter> paramMap = unifiedParameterService.startWithRetrieveParameters(key, paramClazzName);
			for (Entry<String, UnifiedParameter> param : paramMap.entrySet()) {
				String content = param.getValue().getParameterXML();
				T object = (T) xstream.fromXML(content);
				result.put(param.getKey(), object);
			}
		}else {*/
			result = confplusPuller.queryProductParamMap(key, paramClazzName);
		//}
		logger.debug("获取参数共{}条.", result.size());
		return result;
	}
	
	/**
	 * 根据key值和类型查询单条综合费用详情
	 *
	 * @param key
	 * @param omnibusFeeType
	 * @return
	 */
	public OmnibusFeeDetails retrieveOmnibusFeeDetails(String key, OmnibusFeeType omnibusFeeType) {
		if(omnibusFeeType != null) {
			//查询费用详情
			OmnibusFee omnibusFee = retrieveParameterObject(key, OmnibusFee.class);
			if(omnibusFee == null){
				return null;
			}
			List<OmnibusFeeDetails> omnibusFeeDetailsList = omnibusFee.getOmnibusFeeDetailsList();
			if(CollectionUtils.isEmpty(omnibusFeeDetailsList)){
				return null;
			}
			Map<OmnibusFeeType, List<OmnibusFeeDetails>> omnibusFeeTypeListMap = omnibusFeeDetailsList.stream().collect(Collectors.groupingBy(OmnibusFeeDetails::getOmnibusFeeType));
			List<OmnibusFeeDetails> omnibusFeeDetailTypes = omnibusFeeTypeListMap.get(omnibusFeeType);
			if(CollectionUtils.isEmpty(omnibusFeeDetailTypes)){
				return null;
			}
			omnibusFeeDetailTypes.sort(Comparator.comparing(OmnibusFeeDetails::getStartDate).reversed());
			Date nowDate = new Date();
			for (OmnibusFeeDetails omnibusFeeDetails : omnibusFeeDetailTypes) {
					if (omnibusFeeDetails.getStartDate() == null) {
						logger.error("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						continue;
					} else if (omnibusFeeDetails.getStartDate().compareTo(nowDate)<=0) {
							return omnibusFeeDetails;
					}
			}
			return null;
		} else {
			logger.error("费用类型为空值！");
			return null;
		}
	}

}
