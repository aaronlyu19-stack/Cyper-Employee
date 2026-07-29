package cn.caijiajia.hbloandeal.bo.h5;

import cn.caijiajia.hbloandeal.common.req.h5.H5TryLendReq;
import cn.caijiajia.hbloandeal.lend.h5.H5PbcAgreementResp;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5 借款相关缓存信息
 *
 * @author hh～～
 * @date 2022/2/22 下午3:27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendCacheInfo {

    /**
     * 借款try_lend请求信息
     */
    private H5TryLendReq h5TryLendReq;

    /**
     * h5 借款试算页面信息
     */
    private H5LendTrialPageInfoBo h5LendTrialPageInfoBo;

    /**
     * 借款撮合结果
     */
    private LendMatchV2Resp lendMatchV2Resp;

    /**
     * 借款路由结果信息
     */
    private LendRouteV3Resp lendRouteV3Resp;

    /**
     * 储蓄卡列表信息
     */
    private List<CardInfoVo> cardInfoList;

    /**
     * 借款试算结果信息
     */
    private LendSchemeTrailResp lendSchemeTrailResp;

    /**
     * prelend 前置产品补件项codes
     */
    private List<String> executionItemCodes;

    /**
     * 贷中产品补件项目
     */
    private List<String> lendSubmitExecutionItemCodes;

    /**
     * 是否已经走完产品补件
     */
    private Boolean hadDealBusinessItem;

    /**
     * 是否进行过协议补件
     */
    private Boolean hadPeopleCredit;

    /**
     * 调用confirmlend的请求参数
     */
    private LendConfirmRequest lendConfirmRequest;

    /**
     * 协议信息
     */
    private H5PbcAgreementResp h5PbcAgreementResp;


}
