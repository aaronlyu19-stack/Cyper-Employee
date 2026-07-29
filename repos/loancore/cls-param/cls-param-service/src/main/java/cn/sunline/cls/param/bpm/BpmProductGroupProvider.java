package cn.sunline.cls.param.bpm;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.param.bpm.entity.BpmProductGroup;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.facility.JudgeUtil;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.common.KC;

/**
 * @author zzq
 * @date 2020/6/20
 */
@Component
public class BpmProductGroupProvider implements BpmProvider<ProductGroup,BpmProductGroup> {

    @Override
    public Object filterValidFiled(ProductGroup productGroup) throws Exception{
        Map<String, Field> productGroupMap = Arrays.asList(
                ProductGroup.class.getDeclaredFields()
        ).stream().collect(
                Collectors.toMap(Field::getName, filed -> filed)
        );

        BpmProductGroup bpmProductGroup =new  BpmProductGroup();


        List<Field> bpmProductGroupFields = Arrays.asList(
                BpmProductGroup.class.getDeclaredFields()
        );

        for( Field f  : bpmProductGroupFields) {
            Field field = productGroupMap.get(f.getName());
            if (field != null){
            	field.setAccessible(true);
            	f.setAccessible(true);
                f.set(bpmProductGroup,
                        field.get(productGroup)
                        );
            }
        }
        return bpmProductGroup ;
    }

    @Override
    public String translate(BpmProductGroup obj, OptTypeDef optTypeDef)  throws  Exception{
    	if(obj==null) {
    		return "";
    	}
    	Map<String, Object> map = new HashMap<>();
    	if(StringUtils.isNotBlank(obj.getProductGroupCd())) map.put("productGroupCd", obj.getProductGroupCd());
    	if(StringUtils.isNotBlank(obj.getProductGroupName())) map.put("productGroupName", obj.getProductGroupName());
    	if(StringUtils.isNotBlank(obj.getDescription())) map.put("description", obj.getDescription());
    	if(obj.getProductGroupType()!=null) {
    		if(obj.getProductGroupType().equals(ProductGroupType.D)) map.put("productGroupType", "订单制");
    		if(obj.getProductGroupType().equals(ProductGroupType.Z)) map.put("productGroupType", "账单制");
    	}
    	return KC.json.serializerNoType(map);
    }




}
