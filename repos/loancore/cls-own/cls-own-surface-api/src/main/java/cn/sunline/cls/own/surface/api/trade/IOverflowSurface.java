package cn.sunline.cls.own.surface.api.trade;

import com.querydsl.core.Tuple;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.surface.api.trade.protocol.OverflowQueryReq;
import cn.sunline.cls.own.surface.api.trade.protocol.OverflowQueryResp;
import cn.sunline.dbs.PageInfo;

/**
 * <p>
 * TODO 完善类描述：溢缴款转出api
 * </p>
 * 
 * @version 1.0 2017年3月13日 yangwq 修改内容:初版
 */

public interface IOverflowSurface {

    /**
     * 获取溢缴款列表数据
     * 
     * @param req
     * @param pageInfo
     * @return
     */
    PageInfo<OverflowQueryResp> queryOverflowListData(OverflowQueryReq req, PageInfo<OverflowQueryResp> pageInfo);

    /**
     * 获取申请基本信息（申请详细页面）
     * 
     * @param billNo
     * @return
     */
    Tuple getLoanAndCust(String billNo);

    /**
     * 获取溢缴款转出历史数据
     * 
     * @param req
     * @param pageInfo
     * @return
     */
    PageInfo<ClsOrder> queryTransferHisData(String billNo, PageInfo<ClsOrder> pageInfo);
    
    String getCradPackage(String billNo);

    /**
     * 溢缴款转出
     * @param amount 
     * @param billNo 
     * @param contrNo 
     * @param cardNo 
     */
    void transfer(String cardNo, String contrNo, String billNo, String amount);
}
