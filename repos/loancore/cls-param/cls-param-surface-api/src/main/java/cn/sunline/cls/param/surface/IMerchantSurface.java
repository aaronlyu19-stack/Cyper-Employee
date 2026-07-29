package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.surface.api.protocol.item.MerchantItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

import java.util.Map;

/** 
 * <p>商户管理</p>
 * @version 1.0 2017年6月9日 Zcoup 修改内容:初版
 */ 
public interface IMerchantSurface {
    
    /** 
     * <p>查询罚金列表分页数据</p>
     * <p>date：2019年35月31日下午6:17:13</p>
     * @author Zcoup
     * @param
     * @param
     * @return //查询列表以及条件查询
     */
    FetchResponse<?> queryMerchantPaging(FetchRequest request, Class<?> clazz) throws Exception;
    
    /** 
     * <p>保存商户</p>
     * <p>date：2017年6月9日下午7:16:21</p>
     * @author Zcoup
     * @param merchantItem
     */
    void save(MerchantItem merchantItem);
    
    /** 
     * <p>根据merPartnerCd获取商户数据</p>
     * <p>date：2017年6月10日上午11:23:06</p>
     * @author Zcoup
     * @param merPartnerCd
     * @return
     */
    MerchantItem queryByMerPartnerCd(String merPartnerCd);
    
    /** 
     * <p>修改商户</p>
     * <p>date：2017年6月10日上午11:24:06</p>
     * @author Zcoup
     * @param merchantItem
     */
    void edit(MerchantItem merchantItem);
    
    /** 
     * <p>删除商户</p>
     * <p>date：2017年6月10日下午2:05:24</p>
     * @author Zcoup
     * @param codes
     */
    void del(String[] codes);
    
    /** 
     * <p>检查商户merPartnerCd是否被占用</p>
     * <p>date：2017年6月10日下午3:21:45</p>
     * @author Zcoup
     * @param merPartnerCd
     * @return
     */
    Boolean isOccupied(String merPartnerCd);
    
    /** 
     * <p>获取商户code、name的map</p>
     * <p>date：2017年6月23日下午2:26:59</p>
     * @author Zcoup
     * @return
     */
    Map<String, String> getMerchantCodeAndNameMap();
}
