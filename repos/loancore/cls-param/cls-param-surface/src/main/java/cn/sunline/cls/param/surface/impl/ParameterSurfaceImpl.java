package cn.sunline.cls.param.surface.impl;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.sunline.cls.param.infrastructure.server.repos.RPcmPrmObject;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.service.ParameterFetchResponseFacility;
import cn.sunline.cls.param.surface.api.ParameterSurface;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * 参数服务，仅限于参数页面编辑参数使用
 * </p>
 * 
 * @version 1.0 2017年5月27日 linxiaocheng 修改内容:初版
 */
@Service
public class ParameterSurfaceImpl implements ParameterSurface {

	@Autowired
	private ParameterFetchResponseFacility parameterFetchResponseFacility;

	@Autowired
	private ParameterFacility parameterFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RPcmPrmObject rPcmProductData;

	@Autowired
	private RPcmPrmObject rPcmPrmObject;


	@Override
	public <T> T getParameterObject(String key, Class<T> clazz) {
		return parameterFacility.retrieveParameterObject(key, clazz);
	}


	@Override
	public <T extends Serializable> Map<String, T> retrieveParameterObject(Class<T> paramClazz) {
		return parameterFacility.retrieveParameterObject(paramClazz);
	}


	@Override
	public <T> List<T> getParameterObject(Class<T> clazz) {
		return parameterFacility.retrieveParameterObjectList(clazz);
	}


	@Transactional
	@Override
	public <T> String updateParameterObject(String key,String paramName,T obj,Boolean... approval) throws ProcessException {
		return parameterFacility.updateParameterObject(key,paramName,obj,approval);
	}


	@Override
	public <T> void deleteParameterObject(String key, Class<T> clazz) throws ProcessException {
		parameterFacility.deleteParameterObject(key, clazz);
	}


	@Transactional
	@Override
	public void addNewParameter(String key, String paramName , Object param) throws ProcessException {
		parameterFacility.addNewParameter(key,paramName,param);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public FetchResponse getFetchResponse(FetchRequest request, Class<?> clazz) {
		return parameterFetchResponseFacility.getFetchResponse(request, clazz);
	}

	@SuppressWarnings("rawtypes")
	@Override
	public FetchResponse getLoanFetchResponse(FetchRequest request, Class<?> clazz, String loanType) {
		return parameterFetchResponseFacility.getLoanFetchResponse(request, clazz, loanType);
	}

    @Override
    public Boolean existName(String name) {
        return parameterFacility.existName(name);
    }

    @Override
    public Map<String, ProductSub> findProductSubMapByProductCd(String productCd) {
        return parameterFacility.startWithRetrieveParameter(productCd, ProductSub.class);
    }

    @Override
	@Transactional(rollbackFor = RuntimeException.class)
	public <T> void deleteParameterObjectList(List<String> keys, Class<T> clazz) throws ProcessException {
		for (String key : keys) {
			this.deleteParameterObject(key, clazz);
		}
	}


}
