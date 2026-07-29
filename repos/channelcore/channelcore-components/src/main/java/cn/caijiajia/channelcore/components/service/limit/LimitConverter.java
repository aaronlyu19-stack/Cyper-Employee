package cn.caijiajia.channelcore.components.service.limit;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.AccountBalanceDetailBO;
import cn.caijiajia.channelcore.components.domain.credit.SyncAuditResultBO;
import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.components.domain.limit.LimitInfoBO;
import cn.caijiajia.channelcore.req.AccountAdjustRequest;
import cn.caijiajia.channelcore.req.AdjustCreditLimitsQueryRequest;
import cn.caijiajia.channelcore.req.AdjustCreditLimitsRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.LimitResultResponse;
import cn.caijiajia.riskaccountengine.common.constant.LimitTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.standard.BatchAdjustLimitReq;
import cn.caijiajia.riskaccountengine.common.req.standard.CreateLimitsReq;
import cn.caijiajia.riskaccountengine.common.req.standard.GetLimitsByNodeCodeReq;
import cn.caijiajia.riskaccountengine.common.resp.standard.AdjustNodeResp;
import cn.caijiajia.riskaccountengine.common.resp.standard.GetLimitV2Resp;
import cn.caijiajia.riskaccountengine.sdk.NodeCodeUtil;
import cn.caijiajia.tradengine.apply.common.bo.LoanAccountBo;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 借款服务
 * @Date:Create: in 2024/8/26 09:54
 */
@Service
public class LimitConverter {
    @Autowired
    private NodeCodeUtil nodeCodeUtil;
    public String convertNodeCodeFromProduct(String product) {
        List<String> nodeCodeList = nodeCodeUtil.listNodeCode(Lists.newArrayList(product));
        return CollectionUtils.isNotEmpty(nodeCodeList) ? nodeCodeList.get(0) : "XD_CASH";
    }
    public GetLimitsByNodeCodeReq getGetLimitsByNodeCodeReq(String uid, List<String> nodeList) {
        GetLimitsByNodeCodeReq getLimitsByNodeCodeReq = new GetLimitsByNodeCodeReq();
        getLimitsByNodeCodeReq.setUid(uid);
        getLimitsByNodeCodeReq.setNodeCodes(nodeList);
        return getLimitsByNodeCodeReq;
    }

    public List<CreditLimitBO> convertCreditLimitList(List<GetLimitV2Resp> getLimitV2Resp, Map<String, String> nodeToProductMap) {
        return getLimitV2Resp.stream().map(e -> this.convertCreditLimit(e, nodeToProductMap)).collect(Collectors.toList());
    }

    public List<CreditLimitBO> convertCreditLimitBoList(List<AdjustNodeResp> createNodeRespList, Map<String, String> nodeToProductMap) {
        return createNodeRespList.stream().map(e -> this.convertCreditLimit(e, nodeToProductMap)).collect(Collectors.toList());
    }

    private CreditLimitBO convertCreditLimit(GetLimitV2Resp getLimitV2Resp, Map<String, String> nodeToProductMap) {
        CreditLimitBO creditLimit = new CreditLimitBO();
        creditLimit.setProduct(nodeToProductMap.get(getLimitV2Resp.getNodeCode()));
        creditLimit.setLimit(getLimitV2Resp.getRiskCreditAcl());
        creditLimit.setActiveLimit(getLimitV2Resp.getRiskAvailableAcl());
        creditLimit.setEffectiveDate(getLimitV2Resp.getFixActivatedAt());
        creditLimit.setExpireDate(getLimitV2Resp.getFixExpiredAt());
        return creditLimit;
    }

    private CreditLimitBO convertCreditLimit(AdjustNodeResp adjustNodeResp, Map<String, String> nodeToProductMap) {
        CreditLimitBO creditLimit = new CreditLimitBO();
        creditLimit.setProduct(nodeToProductMap.get(adjustNodeResp.getNodeCode()));
        creditLimit.setLimit(adjustNodeResp.getRiskCreditLimit());
        creditLimit.setActiveLimit(adjustNodeResp.getAvailableLimit());
        return creditLimit;
    }

    public AccountAdjustBO convertReq(AccountAdjustRequest bizRequest) {
        return LimitAdjustApplyMapper.INSTANCE.mapLimitAdjustBo(bizRequest);

    }

    public BaseResp convertRes(AccountAdjustBO bizBo) {
        return new BaseResp();
    }

    public LimitInfoBO convertQueryLimit(AdjustCreditLimitsQueryRequest bizRequest) {
        LimitInfoBO limitInfoBO = new LimitInfoBO();
        limitInfoBO.setUid(bizRequest.getUid());
        limitInfoBO.setProductList(bizRequest.getProductList());
        return limitInfoBO;
    }

    public LimitResultResponse convertQueryRes(LimitInfoBO bizBo) {
        return LimitQueryResultMapper.INSTANCE.mapQueryLimitResponseBo(bizBo);
    }

    public AdjustCreditLimitsBO convertAdjustReq(AdjustCreditLimitsRequest bizRequest) {
        return LimitAdjustMapper.INSTANCE.mapLimitAdjustBo(bizRequest);
    }

    public LimitResultResponse convertAdjustRes(AdjustCreditLimitsBO bizBo) {
        return LimitQueryResultMapper.INSTANCE.mapLimitResultResponse(bizBo);
    }

    public BatchAdjustLimitReq getBatchAdjustLimitReq(AdjustCreditLimitsBO adjustCreditLimitsBO, ChannelConfigBo channelConfigBo) {
        BatchAdjustLimitReq batchAdjustLimitReq = new BatchAdjustLimitReq();
        batchAdjustLimitReq.setUid(adjustCreditLimitsBO.getUid());
        batchAdjustLimitReq.setBizSerial(adjustCreditLimitsBO.getBizSerial());
        List<BatchAdjustLimitReq.BatchBatchAdjustDetailReq> batchBatchAdjustDetailReqList = adjustCreditLimitsBO.getAccountBalanceDetailList().stream().map(e -> this.convertBatchBatchAdjustDetailReq(e, channelConfigBo)).collect(Collectors.toList());
        batchAdjustLimitReq.setAdjustDetailReqs(batchBatchAdjustDetailReqList);
        return batchAdjustLimitReq;
    }

    /**
     * 转换账户额度明细
     *
     * @param accountBalanceDetailBO accountBalanceDetailBO
     * @param syncAuditResultBO      syncAuditResultBO
     * @param assetType             assetType
     * @return CreateLimitsReq.NodeInfoReq
     */
    public CreateLimitsReq.NodeInfoReq convertAccountBalanceDetail(AccountBalanceDetailBO accountBalanceDetailBO, SyncAuditResultBO syncAuditResultBO, String assetType) {
        CreateLimitsReq.NodeInfoReq nodeInfoReq = new CreateLimitsReq.NodeInfoReq();
        nodeInfoReq.setNodeCode(convertNodeCodeFromProduct(accountBalanceDetailBO.getProduct()));
        nodeInfoReq.setChannel(syncAuditResultBO.getChannel());
        nodeInfoReq.setAssetType(assetType);
        nodeInfoReq.setLimit(accountBalanceDetailBO.getLimit());
        nodeInfoReq.setUserGroup(accountBalanceDetailBO.getUserGroup());
        nodeInfoReq.setUserLevel(accountBalanceDetailBO.getUserLevel());
        nodeInfoReq.setExpireDate(accountBalanceDetailBO.getExpireDate());
        return nodeInfoReq;

    }

    /**
     * 转换账户额度明细
     * @param accountBalanceDetailBO accountBalanceDetailBO
     * @param channelConfigBo channelConfigBo
     * @return req
     */
    public BatchAdjustLimitReq.BatchBatchAdjustDetailReq convertBatchBatchAdjustDetailReq(AccountBalanceDetailBO accountBalanceDetailBO, ChannelConfigBo channelConfigBo) {
        BatchAdjustLimitReq.BatchBatchAdjustDetailReq batchBatchAdjustDetailReq = new BatchAdjustLimitReq.BatchBatchAdjustDetailReq();
        batchBatchAdjustDetailReq.setNodeCode(convertNodeCodeFromProduct(accountBalanceDetailBO.getProduct()));
        batchBatchAdjustDetailReq.setAssetsType(channelConfigBo.getAssetType());
        batchBatchAdjustDetailReq.setLimitType(LimitTypeEnum.FIX.name());
        batchBatchAdjustDetailReq.setLimit(accountBalanceDetailBO.getLimit());
        batchBatchAdjustDetailReq.setExpireDate(accountBalanceDetailBO.getExpireDate());
        batchBatchAdjustDetailReq.setEffectiveDate(accountBalanceDetailBO.getEffectiveDate());
        return batchBatchAdjustDetailReq;

    }

    public LoanAccountBo convertLoanAccountBos(AccountBalanceDetailBO e, SyncAuditResultBO syncAuditResultBO, String assetId) {
        LoanAccountBo loanAccountBo = new LoanAccountBo();
        loanAccountBo.setProductCd(e.getProduct());
        loanAccountBo.setAssetId(assetId);
        loanAccountBo.setChannel(syncAuditResultBO.getChannel());
        return loanAccountBo;
    }
}
