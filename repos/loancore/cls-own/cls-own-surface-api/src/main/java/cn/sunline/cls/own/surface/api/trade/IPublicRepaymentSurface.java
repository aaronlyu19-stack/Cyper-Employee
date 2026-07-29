package cn.sunline.cls.own.surface.api.trade;

import java.util.Map;

import cn.sunline.cls.own.surface.api.trade.protocol.PublicRepaymentReq;
import cn.sunline.cls.own.surface.api.trade.protocol.PublicRepaymentResp;
import cn.sunline.dbs.PageInfo;

/** 
 * <p>对公还款</p>
 * @version 1.0 2017年3月15日 Zcoup 修改内容:初版
 */ 
public interface IPublicRepaymentSurface {

    /** 
     * <p>承诺对公还款登记表分页数据</p>
     * <p>date：2017年3月15日下午3:38:44</p>
     * @author Zcoup
     * @param param
     * @param pageInfo
     * @return
     */
    PageInfo<PublicRepaymentResp> queryPublicRepaymentPaging(PublicRepaymentReq param, PageInfo<PublicRepaymentResp> pageInfo);
    
    /** 
     * <p>还款计划列表分页数据</p>
     * <p>date：2017年3月16日上午10:56:46</p>
     * @author Zcoup
     * @param param
     * @param pageInfo
     * @return
     */
    PageInfo<PublicRepaymentResp> queryLoanPaging(PublicRepaymentReq param, PageInfo<PublicRepaymentResp> pageInfo);
    
    /** 
     * <p>保存还款入账</p>
     * <p>date：2017年3月17日上午10:44:28</p>
     * @author Zcoup
     * @param param
     */
    void save(PublicRepaymentReq param);
    
    /** 
     * <p>获取对公还款页面的携带数据</p>
     * <p>date：2017年3月22日下午4:25:50</p>
     * @author Zcoup
     * @param param
     * @return
     */
    PublicRepaymentResp queryPayInData(PublicRepaymentReq param);
    /** 
     * <p>获取符合要求的ClsLoanReg</p>
     * <p>date：2017年3月22日下午4:25:50</p>
     * @author Zcoup
     * @param param
     * @return
     */
    PublicRepaymentResp queryClsLoanReq(PublicRepaymentReq param);

    /** 
     * <p>获取产品code、name的map</p>
     * <p>date：2017年4月21日下午5:50:35</p>
     * @author Zcoup
     * @return
     */
    Map<String, String> getProductCodeName();

	
}
