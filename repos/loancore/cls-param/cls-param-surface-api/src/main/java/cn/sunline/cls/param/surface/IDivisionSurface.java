/** 
 * Project Name:cls-surface-api <br/>
 * File Name:IDivisionSurface.java <br/>
 * Package Name:cn.sunline.cls.own.surface.api.param <br/> 
 * Date:2017年6月13日下午5:10:54 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.surface;

import java.util.Map;

/** 
 * <p>行政区划</p>
 * @version 1.0 2017年6月13日 Zcoup 修改内容:初版
 */

public interface IDivisionSurface {
    
    /** 
     * <p>获取中国省份</p>
     * <p>date：2017年6月19日下午6:00:10</p>
     * @author Zcoup
     * @return
     */
    Map<String, String> getChinaProvince();
    
    /** 
     * <p>根据父级获取子级</p>
     * <p>date：2017年6月19日下午6:00:34</p>
     * @author Zcoup
     * @param parentCode
     * @return
     */
    Map<String, String> getChild(String parentCode);
}
