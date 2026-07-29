package cn.caijiajia.feecalculator.service.v2.repaytrial;

import cn.caijiajia.feecalculator.common.constant.OrderedItemEnum;
import cn.caijiajia.feecalculator.common.v2.bo.ProductConfigs;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.def.Product;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 查询产品化配置
 * @author zhangxin
 * @date 2020-05-09 11:05
 */
@Service
@Slf4j
public class ProductService {
    @Autowired
    private ProductConfigService productConfigService;

    /**
     * 查询产品化配置中心
     * @param productCd
     * @return
     */
    public ProductConfigs getProductConfig(String productCd){
        Product product = productConfigService.mapProductByCode(productCd);
        List<OrderedItem<ComponentsEnum>> orderedItems = getOrderedItem(product);
        return ProductConfigs.builder().incomeOrder(orderedItems).build();
    }

    /**
     * 默认取第一个，随借随还产品不可用
     * @param product
     * @return
     */
    public List<OrderedItem<ComponentsEnum>> getOrderedItem(Product product){
        Map<String, String> hierarchyTableMap =  product.hierarchyTableMap;
        if(hierarchyTableMap == null){
            return null;
        }
        String hierarchyTableKey = getFirstHierarchyTableKey(hierarchyTableMap);
        if(StringUtils.isBlank(hierarchyTableKey)){
            return null;
        }
        HierarchyTable hierarchyTable = productConfigService.getHierarchyTable(hierarchyTableKey);
        log.info("HierarchyTable -->{}", hierarchyTable);
        if(hierarchyTable == null){
            return null;
        }
        List<String> hierarchyList = hierarchyTable.hierarchyList;
        if(CollectionUtils.isEmpty(hierarchyList)){
            return null;
        }
        return convertOrderedItem(hierarchyList);

    }

    private List<OrderedItem<ComponentsEnum>> convertOrderedItem(List<String> hierarchyList){
        //Map<String, ComponentsEnum> map = new LinkedHashMap<>();
        List<OrderedItem<ComponentsEnum>> orderedItems = new ArrayList<>();
        int cnt = 0;
        for (String item : hierarchyList) {
            OrderedItem<ComponentsEnum> orderedItem = new OrderedItem<>();
            orderedItem.setOrder(cnt);
            orderedItem.setElement(convertComponents(item));
            orderedItems.add(orderedItem);
            cnt++;

        }
        return orderedItems;

    }

    private ComponentsEnum convertComponents(String key){
        if(OrderedItemEnum.PRINCIPAL.getDesc().equals(key)){
            return ComponentsEnum.PRINCIPAL;

        }
        if(OrderedItemEnum.PENALTY.getDesc().equals(key)){
            return ComponentsEnum.INTEREST;

        }
        if(OrderedItemEnum.INTEREST.getDesc().equals(key)){
            return ComponentsEnum.FEE;

        }
        if(OrderedItemEnum.GUARANTEE_FEE.getDesc().equals(key)){
            return ComponentsEnum.WARRANTY_FEE;

        }
        if(OrderedItemEnum.LATE_FEE.getDesc().equals(key)){
            return ComponentsEnum.LATE_FEE;

        }
        if(OrderedItemEnum.ADV_SETTLE_FEE.getDesc().equals(key)){
            return ComponentsEnum.EARLY_SETTLE_FEE;

        }
        return null;
    }

    private String getFirstHierarchyTableKey(Map<String, String> hierarchyTableMap){
        if(hierarchyTableMap == null){
            return null;
        }
        Iterator iter = hierarchyTableMap.values().iterator();
        while (iter.hasNext()) {
              return (String)iter.next();

        }
        return null;

    }



}
