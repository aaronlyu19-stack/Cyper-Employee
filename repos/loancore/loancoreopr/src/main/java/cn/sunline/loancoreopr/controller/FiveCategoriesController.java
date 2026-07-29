package cn.sunline.loancoreopr.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.base.facility.opr.ClsFiveCategoriesVo;
import cn.sunline.cls.base.surface.five.ClsFiveCategoriesSurface;
import cn.sunline.cls.infrastructure.model.bo.BClsFiveCategories;
import cn.sunline.cls.infrastructure.server.repos.RClsFiveCategories;
import cn.sunline.cls.infrastructure.shared.model.ClsFiveCategories;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.service.CodeService;
import cn.sunline.yer.dictionary.enums.RespCode;

@RestController
public class FiveCategoriesController {

	private Logger logger = LoggerFactory.getLogger(FiveCategoriesController.class);
	@Autowired
	private ClsFiveCategoriesSurface clsFiveCategoriesSurface;

	@Autowired
	private CodeService codeService;
	
	@Autowired
	private RClsFiveCategories rClsFiveCategories;

	@PostMapping(value = "/fiveCategories/list", produces = "application/json;charset=UTF-8")
	public FetchResponse tnmAssetTaggingGroup(@RequestBody FetchRequest req) throws Exception {
		return clsFiveCategoriesSurface.queryClsFiveCategoriesList(req);
	}

	@PostMapping(value = "/fiveCategories/productNameList")
	public List<Map<String, String>> queryProductName(String productCd) throws Exception {
		List<Map<String, String>> list = new ArrayList<>();
		Map<String, String> map = codeService.getCodeMapByCodeType("productCd");
		for (String key : map.keySet()) {
			Map<String, String> map1 = new HashMap<String, String>();
			map1.put("key", key);
			map1.put("val", map.get(key));
			list.add(map1);
		}
		return list;
	}

	@PostMapping(value = "fiveCategories/add", produces = "application/json;charset=UTF-8")
	public RespCode addClsFiveCategories(@RequestBody ClsFiveCategoriesVo clsFiveCategories) throws Exception {
		try {
			ClsFiveCategories fiveCate = rClsFiveCategories.findByProductCd(clsFiveCategories.getProductCd());
			if(null!=fiveCate){
				return RespCode.E_400;
			}
			BClsFiveCategories clsCate = new BClsFiveCategories();
			clsCate.setProductCd(clsFiveCategories.getProductCd());
			clsCate.setNormal(clsFiveCategories.getNormal());
			clsCate.setFocus(clsFiveCategories.getFocus());
			clsCate.setSecondary(clsFiveCategories.getSecondary());
			clsCate.setSuspicious(clsFiveCategories.getSuspicious());
			clsCate.setLoss(clsFiveCategories.getLoss());
			clsFiveCategoriesSurface.addClsFiveCategories(clsCate);
		} catch (Exception e) {
			logger.error("新增五级分类失败：", e);
			return RespCode.E_400;
		}
		return RespCode.E_200;
	}
	
	@PostMapping(value = "fiveCategories/detail")
	public ClsFiveCategoriesVo findClsFiveCategoriesById(Long id) throws Exception{
		BClsFiveCategories clsCate= clsFiveCategoriesSurface.findClsFiveCategoriesById(id);
		return copyEntity(clsCate);
	}
	
	@PostMapping(value = "fiveCategories/edit", produces = "application/json;charset=UTF-8")
	public void updClsFiveCategories(@RequestBody BClsFiveCategories clsFiveCategories) throws Exception{
		try {
			BClsFiveCategories clsCate = new BClsFiveCategories();
			clsCate.setId(clsFiveCategories.getId());
			clsCate.setProductCd(clsFiveCategories.getProductCd());
			clsCate.setNormal(clsFiveCategories.getNormal());
			clsCate.setFocus(clsFiveCategories.getFocus());
			clsCate.setSecondary(clsFiveCategories.getSecondary());
			clsCate.setSuspicious(clsFiveCategories.getSuspicious());
			clsCate.setLoss(clsFiveCategories.getLoss());
			clsFiveCategoriesSurface.updClsFiveCategories(clsCate);
		} catch (Exception e) {
			logger.error("修改五级分类失败：", e);
		}
	}
	@PostMapping(value = "fiveCategories/del", produces = "application/json;charset=UTF-8")
	public void delClsFiveCategoriesByIds(String arr) throws Exception{
		try {
			String[] id = StringUtils.split(arr, ",");
			List<Long> ids = new ArrayList<>();
			ids = Arrays.stream(id)
			        .map(s ->Long.parseLong(s.trim())).collect(Collectors.toList());
			clsFiveCategoriesSurface.delClsFiveCategoriesByIds(ids);
			} catch (Exception e) {
				logger.error("删除五级分类失败：", e);
		}	
	}
	
	
	private ClsFiveCategoriesVo copyEntity(BClsFiveCategories bo){
		ClsFiveCategoriesVo vo = new ClsFiveCategoriesVo();
		vo.setId(bo.getId());
		vo.setNormal(bo.getNormal());
		vo.setFocus(bo.getFocus());
		vo.setSecondary(bo.getSecondary());
		vo.setSuspicious(bo.getSuspicious());
		vo.setLoss(bo.getLoss());
		vo.setProductCd(bo.getProductCd());
		return vo;
	}
}
