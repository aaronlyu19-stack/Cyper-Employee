package cn.sunline.cls.own.surface.api.trade;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.surface.api.trade.protocol.InitiativeDeductReq;
import cn.sunline.cls.own.surface.api.trade.protocol.InitiativeDeductResp;
import cn.sunline.cls.own.surface.api.trade.protocol.TNTAdvSettleResp;
import cn.sunline.dbs.PageInfo;
/** 
 * <p>主动还款</p>
 * @version 1.0 2017年4月14日 Zcoup 修改内容:初版
 */ 
public interface IInitiativeDeductSurface {

    /** 
     * <p>查询主动划扣首页列表数据</p>
     * <p>date：2017年4月14日下午3:39:49</p>
     * @author Zcoup
     * @param param
     * @param pageInfo
     * @return
     */
    PageInfo<InitiativeDeductResp> queryDeductPaging(InitiativeDeductReq param, PageInfo<InitiativeDeductResp> pageInfo);
    
    /** 
     * <p>划扣历史数据</p>
     * <p>date：2017年5月2日上午11:24:36</p>
     * @author Zcoup
     * @param param
     * @param pageInfo
     * @return
     */
    PageInfo<ClsOrder> queryDeductHisPaging(InitiativeDeductReq param, PageInfo<ClsOrder> pageInfo);
    
    /** 
     * <p>查询一条主动划扣信息，用于携带到划扣页面</p>
     * <p>date：2017年4月14日下午5:41:51</p>
     * @author Zcoup
     * @param BillNo
     * @return
     */
    InitiativeDeductResp queryOne(String billNo);
    
    /** 
     * <p>获取产品code、name的map对象</p>
     * <p>date：2017年4月17日下午3:30:30</p>
     * @author Zcoup
     * @return
     */
    String getProductCodeNameMap();
    
    /** 
     * <p>划扣保存</p>
     * <p>date：2017年4月18日下午4:25:37</p>
     * @author Zcoup
     * @param param
     */
    void save(InitiativeDeductReq param);
    
    /** 
     * <p>查询符合条件的ClsLoanReq</p>
     * <p>date：2017年4月19日下午4:22:05</p>
     * @author Zcoup
     * @param billNo
     * @return
     */
    InitiativeDeductResp queryClsLoanReq(String billNo);
    /** 
     * <p>查询某个合同的总扣款金额和提前结清手续费</p>
     * <p>date：2017年9月27日下午4:22:05</p>
     * @author 黄泽文
     * @param billNo contrNo
     * @return
     */
    TNTAdvSettleResp getAmtByNo(String contrNo,String billNo);
    
}
