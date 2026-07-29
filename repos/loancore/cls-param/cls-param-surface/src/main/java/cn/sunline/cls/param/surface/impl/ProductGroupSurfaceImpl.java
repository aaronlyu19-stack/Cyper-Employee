package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IProductGroupSurface;
import cn.sunline.cls.param.surface.api.protocol.item.ProductGroupItem;
import cn.sunline.cls.param.surface.api.protocol.item.ProductItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 产品组页面接口
 *
 * @author chenpengyu 13526652680
 * 2017年2月27日 上午10:41:33
 */
@Service
@Transactional
public class ProductGroupSurfaceImpl implements IProductGroupSurface {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ParameterFacility parameterFacility;


    /**
     * <p>产品组代码唯一性校验</p>
     * <p>date：2017年7月21日下午9:20:16</p>
     *
     * @param productGroupCd
     * @return
     * @author Zcoup
     */
    @Override
    public Boolean isProductGroupCdOccupied(String productGroupCd) {
        ProductGroup pg = parameterFacility.retrieveParameterObject(productGroupCd, ProductGroup.class);
        logger.debug("产品组代码唯一性校验：productGroupCd={}{}", productGroupCd, null == pg ? "可用" : "不可用");
        return null == pg ? false : true;
    }


    /**
     * 新增产品组数据
     *
     * @param item
     */
    @Override
    public String  save(ProductGroupItem item) {
        logger.debug("新增参数ProductGroup,Cd:[{}]", item.getProductGroupCd());
        ProductGroup group = new ProductGroup();
        group.productGroupCd = item.getProductGroupCd();
        group.productGroupName = item.getProductGroupName();
        group.description = item.getDescription();
        group.productGroupType=item.getProductGroupType();
        return parameterFacility.addNewParameter(group.productGroupCd, group.productGroupName, group);
    }

    /*@Override
    public PageInfo<ProductGroupItem> findProductGroupPaging(ProductGroupQueryReq queryParam,
                                                             PageInfo<ProductGroupItem> pageInfo) {
        List<ProductGroup> productGroupList = new ArrayList<ProductGroup>();
        List<ProductGroupItem> itemList = new ArrayList<ProductGroupItem>();

        if (StringUtils.isNotBlank(queryParam.getProductGroupCd())) {
            ProductGroup group =
                    parameterFacility.retrieveParameterObject(queryParam.getProductGroupCd(), ProductGroup.class);
            if (group != null) {
                productGroupList.add(group);
            }
        } else {
            productGroupList = parameterFacility.retrieveParameterObjectList(ProductGroup.class);
        }

        if (productGroupList != null && productGroupList.size() > 0) {
            for (ProductGroup template : productGroupList) {
                ProductGroupItem item = new ProductGroupItem();

                item.setProductGroupCd(template.productGroupCd);
                item.setProductGroupName(template.productGroupName);
                item.setDescription(template.description);
                item.setProductMap(template.productMap);
                itemList.add(item);
            }
        }
        pageInfo.setData(itemList);
        return pageInfo;
    }*/


    @Override
    public FetchResponse findProductGroupPaging(FetchRequest request, Class<?> clazz) throws Exception {
        List<ProductGroup> productGroupList = new ArrayList<ProductGroup>();
        List<ProductGroupItem> itemList = new ArrayList<ProductGroupItem>();
        if (StringUtils.isNotBlank(request.getParameter("productGroupCd"))) {
            ProductGroup group =
                    parameterFacility.retrieveParameterObject(request.getParameter("productGroupCd"), ProductGroup.class);
            if (group!=null){
                productGroupList.add(group);
            }
        }else {
            productGroupList = parameterFacility.retrieveParameterObjectList(ProductGroup.class);
        }
        if (productGroupList != null && productGroupList.size() > 0){
            for (ProductGroup template : productGroupList) {
                ProductGroupItem item = new ProductGroupItem();
                item.setProductGroupCd(template.productGroupCd);
                item.setProductGroupName(template.productGroupName);
                item.setDescription(template.description);
                item.setProductMap(template.productMap);
                itemList.add(item);
            }
        }
        FetchResponse<ProductGroupItem> productGroupItemFetchResponse = new FetchResponse<>();
        int startRow = (request.getPage() - 1) * request.getPageSize();
        int endRow = startRow + request.getPageSize() - 1;
        endRow = endRow > itemList.size() ? itemList.size() : endRow;
        productGroupItemFetchResponse.setRows(itemList.subList(startRow, endRow));
        productGroupItemFetchResponse.setTotal(itemList.size());
        return productGroupItemFetchResponse;

    }


    @Override
    public ProductGroup get(String productGroupCode) {
        return parameterFacility.retrieveParameterObject(productGroupCode, ProductGroup.class);
    }

    /**
     * @return  返回工单号
     * @exception
     * @author zzq
     * @date 2020/6/22 10:36 上午
     * <p>
     *
     * </p>
     */
    @Override
    public String edit(ProductGroupItem item) {
        logger.debug("更新参数ProductGroup,Cd:[{}]", item.getProductGroupCd());
        ProductGroup group = parameterFacility.retrieveParameterObject(item.getProductGroupCd(), ProductGroup.class);
        group.productGroupName = item.getProductGroupName();
        group.description = item.getDescription();
        return parameterFacility.updateParameterObject(item.getProductGroupCd(), group.productGroupName, group);
    }


    @Override
    public FetchResponse<?> queryProductByGroupCd(FetchRequest request,String productGroupCd) {
        ArrayList<ProductItem> items = new ArrayList<ProductItem>();
        Map<String, String> products = this.get(productGroupCd).productMap;
        if (null != products && products.size() > 0) {
            for (String key : products.keySet()) {
                ProductItem item = new ProductItem();
                item.setProductCd(key);
                item.setProductName(products.get(key));
                items.add(item);
            }
        }
        FetchResponse<ProductItem> fetchResponse = new FetchResponse<>();
        int startRow = (request.getPage() - 1) * request.getPageSize();
        int endRow = startRow + request.getPageSize() - 1;
        endRow = endRow > items.size() ? items.size() : endRow;
        fetchResponse.setRows(items.subList(startRow, endRow));
        fetchResponse.setTotal(items.size());
        return fetchResponse;
    }
}