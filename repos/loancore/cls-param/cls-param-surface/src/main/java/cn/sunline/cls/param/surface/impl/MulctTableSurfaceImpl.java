package cn.sunline.cls.param.surface.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.MulctFeeDef;
import cn.sunline.cls.param.def.loan.fee.MulctTable;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.MulctTableSurface;
import cn.sunline.cls.param.surface.api.protocol.item.MulctFeeDefItem;
import cn.sunline.cls.param.surface.api.protocol.item.MulctTableItem;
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
public class MulctTableSurfaceImpl implements MulctTableSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	// private BMulctTable bMulctTable;

	@Autowired
	private ParameterFacility facility;

	/**
	 * 获取列表
	 */
	@Override
	public FetchResponse getFetchResponst(FetchRequest request, MulctTable mulctTable) throws Exception {
		List<MulctTable> muList = new ArrayList<MulctTable>();
		FetchResponse<MulctTable> fetch = new FetchResponse<>();
		if (KC.string.isNotBlank(mulctTable.mulctTableCd)) {
			MulctTable mulctTable1 = facility.retrieveParameterObject(mulctTable.mulctTableCd, MulctTable.class);
			muList.add(mulctTable1);
		} else {
			muList = facility.retrieveParameterObjectList(MulctTable.class);
		}
		fetch.setRows(muList);
		fetch.setTotal(muList.size());
		return fetch;
	}

	@Override
	public List<MulctTable> findAllMulctTable() throws Exception {
		// return TmPrmObject.convertToBOList(rTmPrmObject.findAll());
		return null;
	}

	@Override
	public MulctTableItem findMulctTableById(String mulctTableCd) throws Exception {
		MulctTable mulctTable = facility.retrieveParameterObject(mulctTableCd, MulctTable.class);
		if (null == mulctTable) {
			logger.debug("查询罚金信息失败，查询参数={}", mulctTableCd);
			throw new ProcessException("查询罚金信息失败，查询参数={}", mulctTableCd);
		}
		// 真实转换返回对象
		MulctTableItem item = conversionToPage(mulctTable);
		return item;
	}

	/**
	 * 新增
	 */
	@Override
	public void addMulctTable(MulctTableItem mulct) throws Exception {
		MulctTable findMulctTable = facility.retrieveParameterObject(mulct.getMulctTableCd(), MulctTable.class);
		if (null != findMulctTable) {
			logger.debug("罚金代码已存在，请修改后再提交！");
			throw new ProcessException("罚金代码已存在，请修改后再提交！");
		}
		// 验证并转化
		MulctTable mulctTable = conversionToDb(mulct);
		// 保存
		try {
			facility.addNewParameter(mulctTable.mulctTableCd, mulctTable.mulctTableName, mulctTable);
		} catch (ProcessException e) {
			logger.debug("新增罚金出错保存！");
			throw new ProcessException("新增罚金出错保存！");
		}
	}

	/**
	 * 修改
	 */
	@Override
	@Transactional
	public void updMulctTable(MulctTableItem mulct) throws Exception {
		try {
			// 验证并转化
			MulctTable mulctTable = conversionToDb(mulct);
			// 更新记录
			facility.updateParameterObject(mulctTable.mulctTableCd, mulctTable.mulctTableName, mulctTable);
		} catch (ProcessException e) {
			logger.debug("修改罚金出错保存！");
			throw new ProcessException("修改罚金出错保存！");
		}
	}

	/**
	 * 删除
	 */
	@Override
	@Transactional
	public void delMulctTableByIds(String[] mulctTableCds) throws Exception {
		if (null != mulctTableCds && mulctTableCds.length > 0) {
			Multimap<String, String> mulcts = ArrayListMultimap.create();
			List<ProductSub> ProductSubs = facility.retrieveParameterObjectList(ProductSub.class);
			for (ProductSub productSub : ProductSubs) {
				mulcts.put(productSub.mulctTableCd, productSub.productSubCd);
			}

			for (String mulctTableCd : mulctTableCds) {
				if (mulcts.containsKey(mulctTableCd)) {
					logger.error("代码为{}的罚金表已被子产品{}引用", mulctTableCd, mulcts.get(mulctTableCd));
					throw new ProcessException(
							"代码为[" + mulctTableCd + "]的罚金表已被子产品" + mulcts.get(mulctTableCd) + "引用，不可删除！");
				}
			}

			for (String mulctTableCd : mulctTableCds) {
				facility.deleteParameterObject(mulctTableCd, MulctTable.class);
			}
		}
	}

	/**
	 * <p>
	 * 私有方法：真实对象转换返回对象
	 * </p>
	 * <p>
	 * date：2017年3月10日下午6:28:26
	 * </p>
	 * 
	 * @author Zcoup
	 * @param mulctTable
	 * @return
	 */
	private MulctTableItem conversionToPage(MulctTable mulctTable) {
		MulctTableItem item = new MulctTableItem();
		try {
			item.setMulctTableCd(mulctTable.mulctTableCd);
			item.setMulctTableName(mulctTable.mulctTableName);
			item.setMulctFeeMethod(mulctTable.mulctFeeMethod);
			item.setMulctFeeRadix(mulctTable.mulctFeeRadix);
			item.setDescription(mulctTable.description);
			// BeanUtils.copyProperties(item, mulctTable);
			item.setMulctFeeDefMap("");
			Map<Integer, MulctFeeDef> map = mulctTable.mulctFeeDefMap;
			Map<String, MulctFeeDef> strKeyMap = new LinkedHashMap<String, MulctFeeDef>();

			if (null != map && map.size() > 0) {
				// 携带符合json格式的MulctFeeDefMap
				Set<Integer> keys = map.keySet();
				for (Integer key : keys) {
					strKeyMap.put(key.toString(), map.get(key));
				}
			}

			item.setRealMulctFeeDefMap(strKeyMap);
		} catch (Exception e) {
			logger.debug("罚金真实对象转化返回对象出错！");
			throw new ProcessException("罚金真实对象转化返回对象出错！");
		}
		return item;
	}

	/**
	 * <p>
	 * 私有方法：传入对象转换真实对象
	 * </p>
	 * <p>
	 * date：2017年3月11日下午4:38:09
	 * </p>
	 * 
	 * @author Zcoup
	 * @param mulctTableItem
	 * @return
	 */
	private MulctTable conversionToDb(MulctTableItem mulctTableItem) {
		if (StringUtils.isBlank(mulctTableItem.getMulctTableCd())) {
			logger.debug("罚金传入对象转换真实对象出错！");
			throw new ProcessException("罚金传入对象转换真实对象出错！");
		}
		// 转换
		MulctTable mulctTable = new MulctTable();
		mulctTable.mulctTableCd = mulctTableItem.getMulctTableCd();
		mulctTable.mulctTableName = mulctTableItem.getMulctTableName();
		mulctTable.description = mulctTableItem.getDescription();
		mulctTable.mulctFeeMethod = mulctTableItem.getMulctFeeMethod();
		mulctTable.mulctFeeRadix = mulctTableItem.getMulctFeeRadix();

		String mulctFeeDefList = mulctTableItem.getMulctFeeDefMap();
		Map<Integer, MulctFeeDef> map = new LinkedHashMap<Integer, MulctFeeDef>();
		if (StringUtils.isNoneBlank(mulctFeeDefList)) {
			List<MulctFeeDefItem> listJson = KC.json.reSerializerNoType(mulctFeeDefList,  new TypeReference<List<MulctFeeDefItem>>() {});
			for (MulctFeeDefItem item : listJson) {
				MulctFeeDef mulctFeeDef = new MulctFeeDef();
				mulctFeeDef.mulctFeeRate = item.getMulctFeeRate();
				mulctFeeDef.mulctFeeVal = item.getMulctFeeVal();
				map.put(Integer.valueOf(item.getOverdueDays()), mulctFeeDef);
			}
		}
		mulctTable.mulctFeeDefMap = map;
		return mulctTable;
	}

	/**
	 * 查询所有的罚金数据，生成map集合
	 * 
	 * @return
	 */
	@Override
	public Map<String, String> getSelectMulctData() {
		List<MulctTable> mulcts = facility.retrieveParameterObjectList(MulctTable.class);
		Map<String, String> map = new LinkedHashMap<>();
		for (MulctTable mulct : mulcts) {
			map.put(mulct.mulctTableCd, mulct.mulctTableCd + "|" + mulct.mulctTableName);
		}
		return map;
	}

}
