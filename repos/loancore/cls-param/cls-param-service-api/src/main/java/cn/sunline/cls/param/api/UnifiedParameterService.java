package cn.sunline.cls.param.api;

import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.UnifiedParameter;
import cn.sunline.cls.param.infrastructure.model.bo.BPcmPrmObject;
import cn.sunline.common.shared.query.FetchRequest;

/**
 * 参数服务定义
 * 
 * @author fengliming
 */
public interface UnifiedParameterService {
	
	 static final String GLOBAL_KEY = "*";

    Iterable<BPcmPrmObject> getFetchResponse(FetchRequest request, String paramClazz);
        

	UnifiedParameter retrieveParameter(String key, String paramClazz,Boolean... flag);


	Map<String, UnifiedParameter> retrieveParameter(String paramClazz,Boolean... flag);


	Iterable<UnifiedParameter> retrieveParameter(int page,int pageSize, String paramClazz,Boolean... flag);
	
	
	List<UnifiedParameter> retrieveParameterList(String paramClazz,Boolean... flag);


    void persistParameter(String paramClazz, String key, String paramName,UnifiedParameter param);
	

     void addParameter(String paramClazz, String key,String paramName, UnifiedParameter param);


	 void deleteParameter(String paramClazz, String key);
	

	 String getParamName(String paramClazz, String key);
	

	 Map<String, String> getParamNameMapping(String paramClazz);
	
	 Map<String, UnifiedParameter> startWithRetrieveParameters(String paramKey, String paramClazz,Boolean... flag);

	 Map<String, UnifiedParameter> startWithRetrieveParametersAll(String paramClazz);

	 /**
	  * @return
	  * @exception
	  * @author zzq
	  * @date 2020/6/28 4:10 下午
	  * <p>
	  *     判断名字是否在数据库中存在
	  * </p>
	  */
    Boolean existName(String name);
}
