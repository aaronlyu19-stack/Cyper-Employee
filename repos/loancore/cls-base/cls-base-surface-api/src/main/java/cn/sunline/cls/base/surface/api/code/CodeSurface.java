package cn.sunline.cls.base.surface.api.code;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.infrastructure.model.bo.BKwCode;
import cn.sunline.web.infrastructure.model.bo.BKwCodeType;

import java.io.UnsupportedEncodingException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 
 * <p>
 * 字典接口
 * </p>
 * @version 1.0 2017年11月3日 Zcoup 修改内容:初版
 */ 
public interface CodeSurface {

	/**
	 * <p>
	 * 根据编码类型查询字典
	 * </p>
	 * 
	 * @param codeType
	 * @return
	 */
	List<BKwCode> getCodes(String codeType);

	/**
	 * <p>
	 * 获取数据字典
	 * </p>
	 * 
	 * @param showLabel
	 * @param codeTypes
	 * @return
	 */
	Map<String, LinkedHashMap<String, String>> getCodesAsMap(boolean showLabel, String... codeTypes);

	/**
	 * <p>
	 * 获取数据字典
	 * </p>
	 * 
	 * @param codeTypes
	 * @return
	 */
	Map<String, List<BKwCode>> getCodeListAsMap(String... codeTypes);

	/**
	 * <p>
	 * 根据机构和编码类型获取数据字典
	 * </p>
	 * 
	 * @param org
	 * @param codeTypes
	 * @return
	 */
	Map<String, List<BKwCode>> getCodeListAsMap(String org, String... codeTypes);

	/**
	 * <p>
	 * 查询字典集合
	 * </p>
	 * 
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@SuppressWarnings("rawtypes")
	public FetchResponse fetchCodeList(FetchRequest request) throws Exception;

	/**
	 * <p>
	 * 报错数据字典
	 * </p>
	 * 
	 * @throws Exception
	 */
	public BKwCode saveCode(BKwCode bKwCode) throws Exception;

	/**
	 * <p>
	 * 删除数据字典
	 * </p>
	 * 
	 * @param ids
	 * @throws Exception
	 */
	public void deleteCode(List<String> ids) throws Exception;

	/**
	 * <p>
	 * 根据机构号查询字典类型
	 * </p>
	 * 
	 * @param org
	 * @return
	 * @throws Exception
	 */
	public List<BKwCodeType> findByOrg(String org) throws Exception;

	/**
	 * <p>
	 * 根据id查询数据字典
	 * </p>
	 * 
	 * @param id
	 * @return
	 * @throws Exception
	 */
	public BKwCode findById(String id) throws Exception;

	/**
	 * <p>
	 * 修改数据字典
	 * </p>
	 * 
	 * @param kwCode
	 * @throws Exception
	 */
	public void updateCode(BKwCode kwCode) throws Exception;

	/**
	 * <p>
	 * 根据字典类型查询数据字典
	 * </p>
	 * 
	 * @param codeType
	 * @return
	 * @throws Exception
	 */
	public List<BKwCode> findByCodeType(String codeType) throws Exception;

	/**
	 * <p>
	 * 查询数据字典
	 * </p>
	 * 
	 * @param request
	 * @return
	 * @throws Exception
	 */
	public FetchResponse<BKwCode> getValuesAsCriteria(FetchRequest request) throws Exception;

	/**
	 * <p>
	 * 查询字典类型
	 * </p>
	 * 
	 * @param request
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	@SuppressWarnings("rawtypes")
	FetchResponse fetchCodeTypeList(FetchRequest request) throws UnsupportedEncodingException;

	/**
	 * <p>
	 * 保存字典类型
	 * </p>
	 * 
	 * @param tmCodeType
	 * @throws Exception
	 */
	BKwCodeType saveCodeType(BKwCodeType tmCodeType) throws Exception;

	/**
	 * <p>
	 * 修改字典类型
	 * </p>
	 * 
	 * @param bKwCodeType
	 * @throws Exception
	 */
	BKwCodeType updateCodeType(BKwCodeType bKwCodeType) throws Exception;

	/**
	 * <p>
	 * 删除字典类型
	 * </p>
	 * 
	 * @param ids
	 * @throws Exception
	 */
	void deleteCodeType(List<String> ids) throws Exception;
	
	/** 
	 * <p>
	 * 根据父类型查找字典类型的ID
	 * </p>
	 * @param parentCode
	 * @return
	 * @throws Exception
	 */
	List<Long> findCodeTypeIdsByParentCode(String parentCode) throws Exception;

	/**
	 * <p>
	 * 根据id查询字典类型
	 * </p>
	 * 
	 * @return
	 * @throws Exception
	 */
	BKwCodeType findTypeCodeById(String id) throws Exception;

	/**
	 * <p>
	 * 根据编码类型和org查询字典
	 * </p>
	 * 
	 * @param codeType
	 * @param org
	 * @return
	 * @throws Exception
	 */
	List<BKwCode> findByCodeType(String codeType, String org) throws Exception;

	/**
	 * <p>
	 * 根据rootorg 和 org 查询字典类型
	 * </p>
	 * 
	 * @param org
	 * @param currOrg
	 * @return
	 * @throws Exception
	 */
	List<BKwCodeType> findByOrgAndCurrOrg(String org, String currOrg) throws Exception;

	/**
	 * <p>
	 * 根据名称和字典类型编码查询
	 * </p>
	 * 
	 * @param codeType
	 * @return
	 * @throws Exception
	 */
	List<BKwCodeType> findCodeType(BKwCodeType codeType) throws Exception;
}