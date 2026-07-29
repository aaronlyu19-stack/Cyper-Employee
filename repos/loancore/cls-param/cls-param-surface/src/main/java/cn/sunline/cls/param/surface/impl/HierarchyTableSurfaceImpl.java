package cn.sunline.cls.param.surface.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.HierarchyTableSurface;
import cn.sunline.cls.param.surface.api.protocol.item.HierarchyTableItem;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * 参数 Surface 实现类
 * </p>
 *
 * @version 1.0 2019-05-14 修改内容:初版
 */
@Service
public class HierarchyTableSurfaceImpl implements HierarchyTableSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	
	@Autowired
	private ParameterFacility facility;
	

	@Override
	public FetchResponse<?> getFetchResponst(FetchRequest request, Class<?> clazz) throws Exception {
		List<HierarchyTable> hierarchyList = facility.retrieveParameterObjectList(HierarchyTable.class);
		List<HierarchyTableItem> hierarchyTable = new ArrayList<>();
		if(null !=hierarchyList && hierarchyList.size()>0){
			for(HierarchyTable hierarchy : hierarchyList){
				if(StringUtils.isNotBlank(request.getParameter("hierarchyTableCd")) && !hierarchy.hierarchyTableCd.contains(request.getParameter("hierarchyTableCd").trim()))
				continue;
				HierarchyTableItem item = new HierarchyTableItem();
				item.setHierarchyTableCd(hierarchy.hierarchyTableCd);
				item.setHierarchyTableName(hierarchy.hierarchyTableName);
				item.setDescription(hierarchy.description);
				item.setProductCdInput(hierarchy.productCd);
				hierarchyTable.add(item);
			}
		}
		FetchResponse<HierarchyTableItem> fetch = new FetchResponse<>();
		fetch.setRows(hierarchyTable);
		fetch.setTotal(hierarchyTable.size());
		return fetch;
	}

	@Override
	public List<HierarchyTableItem> findAllHierarchyTable() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HierarchyTable findHierarchyTableById(String hierarchyTableCd) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void addHierarchyTable(HierarchyTableItem item) throws Exception {
		HierarchyTable table = new HierarchyTable();
		table = this.setValues(table, item, true);
		facility.addNewParameter(table.hierarchyTableCd, table.hierarchyTableName, table);
	}

	@Override
	public void updHierarchyTable(HierarchyTableItem item) throws Exception {
		HierarchyTable table = facility.retrieveParameterObject(item.getHierarchyTableCd(),
				HierarchyTable.class);
		table = this.setValues(table, item, false);
		facility.updateParameterObject(table.hierarchyTableCd, table.hierarchyTableName, table);
	}

	@Override
	public void delByIds(List<String> hierarchyTableCd) {
		if (hierarchyTableCd != null && hierarchyTableCd.size() > 0) {
			for (String key : hierarchyTableCd) {
				logger.debug("删除还款冲销参数:[{}]", key);
				facility.deleteParameterObject(key, HierarchyTable.class);
			}
		}
	}

	@Override
	public Map<String, String> ajaxProductGroupSelect() {
		Map<String, String> res = new HashMap<String, String>();
		List<ProductGroup> pdList = facility.retrieveParameterObjectList(ProductGroup.class);

		if (pdList != null && pdList.size() > 0) {
			for (ProductGroup productGroup : pdList) {
				res.put(productGroup.productGroupCd, productGroup.productGroupName);
			}
		}
		return res;
	}

	@Override
	public Map<String,HierarchyTable> queryProductHierarchListData(String productCd) {
		return facility.startWithRetrieveParameterAll(HierarchyTable.class);
	}
	
	@Override
	public Map<String, String> ajaxProductSelect(String productGroupCd) {
		Map<String, String> res = new HashMap<String, String>();
		if (productGroupCd != null && productGroupCd != "") {
			ProductGroup pd = facility.retrieveParameterObject(productGroupCd, ProductGroup.class);
			if (pd != null && pd.productMap != null) {
				res = pd.productMap;
			}
		}
		return res;
	}

	@Override
	public Map<String, String> ajaxBnps(String productCd) {
		Map<String, String> res = new LinkedHashMap<String, String>();
		//关联产品自定义余额成分
		if (productCd != null && productCd != "") {
			Product product = facility.retrieveParameterObject(productCd, Product.class);
			if (product != null && product.serviceFeeDeclare != null) {
				for (Entry<String, String> entry : product.serviceFeeDeclare.entrySet()) {
					res.put(entry.getKey(), entry.getValue());
				}
			}
		}
		//固定余额成分列表
		for(String key:BucketConstants.productBnps){
			res.put(key, BucketConstants.productBnpNameMap.get(key));
		}
		return res;
	}

	
	
	// 赋值
		private HierarchyTable setValues(HierarchyTable table, HierarchyTableItem item, Boolean isAdd) {

			if (isAdd) {
				table.hierarchyTableCd = item.getHierarchyTableCd();
				table.productCd = item.getProductCdInput();
			}

			table.hierarchyTableName = item.getHierarchyTableName() == null ? null : item.getHierarchyTableName();
			table.description = item.getDescription() == null ? null : item.getDescription();

			List<String> bnpList = new ArrayList<String>(); // 优先BNP 赋值
			table.bnpList = bnpList; // 先清空值

			if (item.getBnpListData()!=null && !item.getBnpListData().isEmpty()) {
				String[] bnps = item.getBnpListData().split(",");
				for (int i = 0; i < bnps.length; i++) {
					bnpList.add(bnps[i]);
				}
				table.bnpList = bnpList; // 再重新赋值
			}

			List<String> hierarchyList = new ArrayList<String>(); // BNP List 赋值
			table.hierarchyList = hierarchyList; // 先清空值

			String[] hierarchys = item.getHierarchyListData().split(",");
			for (int i = 0; i < hierarchys.length; i++) {
				hierarchyList.add(hierarchys[i]);
			}
			table.hierarchyList = hierarchyList; // 再重新赋值

			return table;
		}
		
		@Override
		public HierarchyTable get(String hierarchyTableCd) {
			return facility.retrieveParameterObject(hierarchyTableCd, HierarchyTable.class);
		}
		/**
		 * 处理还款冲销相关数据
		 * @param hierarchyTableCd
		 * @return
		 */
		@Override
		public HierarchyTableItem getHierarchyTableEditForm(String hierarchyTableCd) {
			HierarchyTable table = this.get(hierarchyTableCd);
			List<String> preBnp = table.bnpList;
			List<String> preHier = table.hierarchyList;
			
			HierarchyTableItem item = new HierarchyTableItem();
			item.setHierarchyTableCd(table.hierarchyTableCd);
			item.setHierarchyTableName(table.hierarchyTableName);
			item.setProductCdInput(table.productCd == null ? null : table.productCd);
			item.setDescription(table.description == null ? null : table.description);
			
			Map<String, String> productMap = facility.retrieveParameterObject(table.productCd, Product.class).serviceFeeDeclare;
			
			Map<String, String> bnpMap = new LinkedHashMap<String, String>();
			if(preBnp != null && preBnp.size() > 0 && !preBnp.get(0).equals("")) {
				for (String Bnp : preBnp) {
					if( productMap != null && productMap.containsKey(Bnp)){
						bnpMap.put(Bnp, Bnp+ Constants.PRODUCT_CD_SPLIT +productMap.get(Bnp));
					}else{
						bnpMap.put(Bnp, Bnp+ Constants.PRODUCT_CD_SPLIT +BucketConstants.bnpNameMap.get(Bnp));
					}
				}
			}
			item.setBnpMap(KC.json.serializerNoType(bnpMap));

			Map<String, String> hierarchyMap = new LinkedHashMap<String, String>();
			if(preHier != null && preHier.size() > 0 ) {
				for (String hier : preHier) {
					if( productMap != null && productMap.containsKey(hier)){
						hierarchyMap.put(hier, hier+ Constants.PRODUCT_CD_SPLIT +productMap.get(hier));
					}else{
						hierarchyMap.put(hier, hier+"|"+BucketConstants.bnpNameMap.get(hier));
					}
				}
			}
			item.setHierarchyMap(KC.json.serializerNoType(hierarchyMap));
			
			return item;
		}

		@Override
		public void delAllHierarchyByProductCd(String productCd) {
			logger.debug("删除产品关联还款冲销参数:[{}]",productCd);
			if(StringUtils.isBlank(productCd)){
				throw new ProcessException("删除失败，传入产品ID参数为空");
			}
			Map<String,HierarchyTable> map = facility.startWithRetrieveParameter(productCd+"|", HierarchyTable.class);
			//删除操作
			for(String key:map.keySet()){
				facility.deleteParameterObject(key, HierarchyTable.class);
			}
			
		}
}
