package cn.sunline.five;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import cn.sunline.cls.base.facility.opr.ClsFiveCategoriesVo;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.yer.dictionary.enums.RespCode;
@FeignClient(name="loancoreopr")
public interface FeignFiveCategories {

	
	/** 
	 * <p>
	 * 查询五级分类配置表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value = "/loancoreopr/fiveCategories/list" , method = RequestMethod.POST)
	FetchResponse queryClsFiveCategoriesList(FetchRequest request) throws Exception;
	
	/**
	 * 查询所有产品名称
	 */
	@RequestMapping(value = "/loancoreopr/fiveCategories/productNameList" , method = RequestMethod.POST)
	List<Map<String,String>> queryProductName(@RequestParam("productCd") String productCd);
	

	/** 
	 * <p>
	 * 查询五级分类配置表详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value = "/loancoreopr/fiveCategories/detail" , method = RequestMethod.POST)
	ClsFiveCategoriesVo findClsFiveCategoriesById(@RequestParam("id") Long id) throws Exception;

	/** 
	 * <p>
	 * 新增五级分类配置表
	 * </p>
	 * @param clsFiveCategories
	 * @throws Exception
	 */
	@RequestMapping(value = "/loancoreopr/fiveCategories/add" , method = RequestMethod.POST)
	RespCode addClsFiveCategories(ClsFiveCategoriesVo clsFiveCategories) throws Exception;

	/** 
	 * <p>
	 * 修改五级分类配置表
	 * </p>
	 * @param clsFiveCategories
	 * @throws Exception
	 */
	@RequestMapping(value = "/loancoreopr/fiveCategories/edit" , method = RequestMethod.POST)
	void updClsFiveCategories(ClsFiveCategoriesVo clsFiveCategories) throws Exception;

	/** 
	 * <p>
	 * 根据ids删除五级分类配置表s
	 * </p>
	 * @throws Exception
	 */
	@RequestMapping(value = "/loancoreopr/fiveCategories/del" , method = RequestMethod.POST)
	void delClsFiveCategoriesByIds(@RequestParam("arr") String arr) throws Exception;


	
	
}
