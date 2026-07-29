package cn.caijiajia.paymentengine.service.banlance;

import cn.caijiajia.paymentengine.common.request.BanlanceWithDrawReq;
import cn.caijiajia.paymentengine.common.request.QueryPayTransLogReq;
import cn.caijiajia.paymentengine.common.response.BanlanceWithDrawResp;
import cn.caijiajia.paymentengine.common.vo.PayTransLogVo;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/07 17:38
 */
public interface IBanlanceService {
    /**
     * 溢缴款提现
     * @param banlanceWithDrawReq 请求对象
     * @return 申请结果
     */
    BanlanceWithDrawResp banlanceWithDraw(BanlanceWithDrawReq banlanceWithDrawReq);
    /**
     * 溢缴款提现结果查询
     * @param bizSerial 查询流水号
     * @return 提现结果
     */
    BanlanceWithDrawResp banlanceWithDrawResult(String bizSerial);

    void schedulerQueryResult(String bizSerial);
    /**
     * 分页获取交易记录
     * 支持自定义页数
     * 支持自定义每页条数
     * @param req 请求对象
     * @return 记录
     */
    PagingResult<PayTransLogVo> queryPayTransLog(QueryPayTransLogReq req);
}
