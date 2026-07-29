package cn.sunline.cls.param.surface;

import java.util.List;
import java.util.Map;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.surface.api.protocol.item.HierarchyTableItem;

/** 
 * <p>
 * 参数 Surface 接口
 * </p>
 * @version 1.0 2019-05-14 修改内容:初版
 */ 
public interface HierarchyTableSurface {

	/** 
	 * <p>
	 * 查询参数列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	
	/**
	 * 查询参数列表
	 * @param request
	 * @param clazz
	 * @return
	 * @throws Exception
	 */
	FetchResponse getFetchResponst(FetchRequest request, Class<?> clazz) throws Exception;
	/** 
	 * <p>
	 * 查询所有参数
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<HierarchyTableItem> findAllHierarchyTable() throws Exception;

	/** 
	 * <p>
	 * 查询参数详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	HierarchyTable findHierarchyTableById(String hierarchyTableCd) throws Exception;

	/** 
	 * <p>
	 * 新增参数
	 * </p>
	 * @throws Exception
	 */
	void addHierarchyTable(HierarchyTableItem item) throws Exception;

	/** 
	 * <p>
	 * 修改参数
	 * </p>
	 * @throws Exception
	 */
	void updHierarchyTable(HierarchyTableItem item) throws Exception;

	/**
	 * 删除还款冲销参数
	 */
	void delByIds(List<String> hierarchyTableCd);
	/*
	 * 页面提交				js提取两个List的数据
	 * 
	 * document.ready		1. ajax加载产品组填充下拉框的值
	 *						2. ajax加载 BNPList 所有BNP并展示
	 * 
	 * 优先BNP添加按钮		点一下多一行，下拉框的值用ajax获取 如果填了产品还需要带上产品的自定义余额值，填充 select
	 * 
	 * 优先BNPList			js判断选值时不能和已选值重复 上下挪动 右边删除键js删除一行
	 * 
	 * BNP List				js实现上下挪动
	 * 
	 * 产品组				js省市级联 点击产品组后ajax加载产品 
	 * 
	 * 产品 点击				1. js清空优先BNP 和 BNP List
	 * 						2. ajax传产品值 加载BNP List
	 */
	
	Map<String, String> ajaxProductGroupSelect();
	
	Map<String, String> ajaxProductSelect(String productGroupCd);
	
	Map<String, String> ajaxBnps(String productCd);//产品可以为空
	
	Map<String,HierarchyTable> queryProductHierarchListData(String productCd);
	/**
	 * 处理还款冲销相关数据
	 * @param hierarchyTableCd
	 * @return
	 */
	HierarchyTableItem getHierarchyTableEditForm(String hierarchyTableCd);
	HierarchyTable get(String hierarchyTableCd);
	
	/**
	 *  删除某产品下所有还款冲销参数
	 * @param productCd
	 */
	void delAllHierarchyByProductCd(String productCd);

}
