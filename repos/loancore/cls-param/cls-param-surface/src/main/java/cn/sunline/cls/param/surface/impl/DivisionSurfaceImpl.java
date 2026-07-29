/** 
 * Project Name:cls-surface <br/>
 * File Name:DivisionSurface.java <br/>
 * Package Name:cn.sunline.cls.own.surface.param <br/> 
 * Date:2017年6月13日下午5:15:46 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.param.surface.IDivisionSurface;
import cn.sunline.common.address.AddressHelperFacility;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;


/** 
 * <p>行政区划</p>
 * @version 1.0 2017年6月13日 Zcoup 修改内容:初版
 */
@Service
public class DivisionSurfaceImpl implements IDivisionSurface {
    
    private Logger logger = LoggerFactory.getLogger(getClass());
    
    @Autowired
    private AddressHelperFacility addressHelperFacility;
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.own.surface.api.param.IDivisionSurface#getChinaProvince()
     */
    public Map<String, String> getChinaProvince() {
        logger.debug("查询中国顶级行政区划");
        Map<String, String> map = addressHelperFacility.loadChineseAddress();
        Map<String, String> provinces = new HashMap<String, String>();
        for (String key : map.keySet()) {
            if (key.substring(key.length()-4, key.length()).equals("0000")) {
                provinces.put(key, map.get(key));
            }
        }
        return provinces;
    }
    
    /* (non-Javadoc)
     * @see cn.sunline.cls.own.surface.api.param.IDivisionSurface#getChild(java.lang.String)
     */
    public Map<String, String> getChild(String parentCode) {
        logger.debug("查询子级行政区划，父级code={}", parentCode);
        Map<String, String> child = new HashMap<String, String>();
        if (StringUtils.isNotBlank(parentCode)) {
            Map<String, String> map = addressHelperFacility.loadChineseAddress();
            if (parentCode.substring(2, parentCode.length()).equals("0000")) {
                // 根据省获取市
                for (String key : map.keySet()) {
                    if (key.substring(0, 2).equals(parentCode.substring(0, 2))  && key.substring(4, 6).equals("00") && !key.equals(parentCode))
                        child.put(key, map.get(key));
                }
            } else if (!parentCode.substring(2, parentCode.length()).equals("0000") && parentCode.substring(4, parentCode.length()).equals("00")) {
                // 根据市获取区县
                for (String key : map.keySet()) {
                    if (key.substring(0, 4).equals(parentCode.substring(0, 4)) && !key.substring(4, key.length() - 1).equals("00") && !key.equals(parentCode))
                        child.put(key, map.get(key));
                }
            }
        }
        return child;
    }

}
