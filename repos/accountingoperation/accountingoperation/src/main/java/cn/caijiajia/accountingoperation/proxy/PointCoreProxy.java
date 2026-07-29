package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.point.TradeQueryBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.pointcore.constans.BusinessType;
import cn.caijiajia.pointcore.constans.TransResultStatus;
import cn.caijiajia.pointcore.feignclient.PointAccountFeignClient;
import cn.caijiajia.pointcore.feignclient.PointTradeFeignClient;
import cn.caijiajia.pointcore.req.AddPendingPointTradeReq;
import cn.caijiajia.pointcore.req.AddPointAccountReq;
import cn.caijiajia.pointcore.req.CheckAdjustDownPointReq;
import cn.caijiajia.pointcore.req.PointTradeReq;
import cn.caijiajia.pointcore.resp.PageInfoResp;
import cn.caijiajia.pointcore.resp.PointAccountResp;
import cn.caijiajia.pointcore.resp.PointTradeResp;
import cn.caijiajia.pointcore.resp.TransResultResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @description: 积分服务代理类
 * @author: xiajiyun
 * @createDate: 2022-10-09 6:12 下午
 */
@Service
@Slf4j
public class PointCoreProxy {

    @Autowired
    private PointAccountFeignClient pointAccountFeignClient;
    @Autowired
    private PointTradeFeignClient pointTradeFeignClient;


    /**
     * TCC积分交易
     */
    public TransResultResp pointTradTcc(AddPendingPointTradeReq addPendingPointTradeReq) {
        TransResultResp transResultResp = pointTradeFeignClient.addPointTrade(addPendingPointTradeReq);
        // 交易成功
        if (Objects.nonNull(transResultResp) && TransResultStatus.SUCCESS.equals(transResultResp.getStatus())) {
            return transResultResp;
        }
        // 交易失败, 调用cancel
        String bizSerial = addPendingPointTradeReq.getBizSerial();
        pointTradeFeignClient.cancelAddPointTrade(bizSerial);
        return transResultResp;
    }


    /**
     * 获取账户信息-不存在账户会自动创建
     *
     * @param uid
     * @param businessType
     * @return
     */
    public PointAccountResp addPointAccount(String uid, BusinessType businessType) {
        AddPointAccountReq addPointAccountReq = new AddPointAccountReq();
        addPointAccountReq.setUid(uid);
        addPointAccountReq.setBusinessType(businessType);
        return pointAccountFeignClient.addPointAccount(addPointAccountReq);
    }

    /**
     * 获取账户信息
     *
     * @param uid
     * @param businessType
     * @return
     */
    public PointAccountResp getPointAccount(String uid, BusinessType businessType) {
        return pointAccountFeignClient.getPointAccount(uid, businessType);
    }

    /**
     * 查询交易明细
     *
     * @param pointTradeReq
     * @return
     */
    public PageInfoResp<PointTradeResp> selectPointTrades(PointTradeReq pointTradeReq) {
        return pointTradeFeignClient.selectPointTrades(pointTradeReq);
    }

    /**
     * 查询交易明细
     *
     * @param tradeQueryBo
     * @param uid
     * @return
     */
    public PageInfoResp<PointTradeResp> getPointTrades(TradeQueryBo tradeQueryBo, String uid) {
        PointTradeReq pointTradeReq = new PointTradeReq();
        pointTradeReq.setUid(uid);
        pointTradeReq.setBusinessType(BusinessType.CAMPAIGN);
        pointTradeReq.setPage(tradeQueryBo.getPageNum());
        pointTradeReq.setSize(tradeQueryBo.getPageSize());
        pointTradeReq.setStartDate(tradeQueryBo.getTradeDateStart());
        pointTradeReq.setEndDate(tradeQueryBo.getTradeDateEnd());
        return selectPointTrades(pointTradeReq);
    }


    /**
     * 校验是否支持人工调减
     */
    public TransResultResp checkAdjustDownPoint(PointAdjustWorkDetail pointAdjustWorkDetail) {
        CheckAdjustDownPointReq checkAdjustDownPointReq = new CheckAdjustDownPointReq();
        checkAdjustDownPointReq.setOriginalBizSerial(pointAdjustWorkDetail.getOriginalBizSerial());
        checkAdjustDownPointReq.setUid(pointAdjustWorkDetail.getUid());
        checkAdjustDownPointReq.setPoint(pointAdjustWorkDetail.getPoint());
        checkAdjustDownPointReq.setChannel(Constants.APP);
        return pointTradeFeignClient.checkAdjustDownPoint(checkAdjustDownPointReq);
    }


}
