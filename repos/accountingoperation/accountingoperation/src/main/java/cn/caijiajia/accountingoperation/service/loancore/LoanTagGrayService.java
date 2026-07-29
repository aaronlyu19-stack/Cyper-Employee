package cn.caijiajia.accountingoperation.service.loancore;

import cn.caijiajia.accountingoperation.common.constants.AssetTagEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagStatusEnum;
import cn.caijiajia.accountingoperation.common.req.loancore.TNMAssetTaggingReq;
import cn.caijiajia.accountingoperation.common.req.tag.LoanTagBatchDetailReq;
import cn.caijiajia.accountingoperation.common.req.tag.LoanTagBatchReq;
import cn.caijiajia.accountingoperation.common.resp.loancore.TNMAssetTaggingResp;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchDetailResp;
import cn.caijiajia.accountingoperation.common.resp.tag.LoanTagBatchResp;
import cn.caijiajia.accountingoperation.feign.LoanCoreFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan
 * @date 2020/5/14 4:12 PM
 */
@Service
@Slf4j
public class LoanTagGrayService {

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    public LoanTagBatchResp loanTag(LoanTagBatchReq batchReq) {
        LoanTagBatchResp loanTagBatchResp = new LoanTagBatchResp();
        loanTagBatchResp.setBatchNo(batchReq.getBatchNo());
        loanTagBatchResp.setBatchTime(batchReq.getBatchTime());
        loanTagBatchResp.setTagGroup(batchReq.getTagGroup());
        loanTagBatchResp.setDetailResps(Lists.newArrayList());
        // key:orderNo
        Map<String, List<LoanTagBatchDetailReq>> batchDetailReqMap = batchReq.getDetailReqs().stream()
                .collect(Collectors.groupingBy(LoanTagBatchDetailReq::getStageOrderNo));
        List<String> orderNos = batchReq.getDetailReqs().stream().map(LoanTagBatchDetailReq::getStageOrderNo).distinct().collect(Collectors.toList());
        // 组装新核心请求对象
        List<TNMAssetTaggingReq> tnmAssetTaggingReqs = buildLoanCoreLoanTagReq(batchReq.getBatchNo(),batchDetailReqMap, orderNos);
        // 循环调用新核心打标接口
        List<TNMAssetTaggingResp> tnmAssetTaggingResps = Lists.newArrayList();
        tnmAssetTaggingReqs.forEach(tnmAssetTaggingReq -> {
            TNMAssetTaggingResp tnmAssetTaggingResp=null;
            try {
                 tnmAssetTaggingResp = loanCoreFeignClient.assetTagging(tnmAssetTaggingReq);
            } catch (Exception e) {
                log.error("call loancore failed",e);
            }
            if(tnmAssetTaggingResp != null){
                tnmAssetTaggingResp.setBillNo(tnmAssetTaggingReq.getBillNo());
                tnmAssetTaggingResps.add(tnmAssetTaggingResp);
            }
        });
        loanTagBatchResp.getDetailResps().addAll(buildLoanTagResp(batchDetailReqMap, tnmAssetTaggingResps));

        return loanTagBatchResp;
    }

    /**
     * 构建新核心打标接口对象
     * @param grayOrderNos
     * @return
     */
    private List<TNMAssetTaggingReq> buildLoanCoreLoanTagReq(String batchNo,Map<String, List<LoanTagBatchDetailReq>> batchDetailReqMap,List<String> grayOrderNos){
        return grayOrderNos.stream().map(grayOrderNo -> {
            TNMAssetTaggingReq tnmAssetTaggingReq = TNMAssetTaggingReq.builder().billNo(grayOrderNo).batchNo(batchNo).build();
            // 根据orderNo将老核心loanTagBatchDetailReqs转换成新核心的assetTaggings
            List<LoanTagBatchDetailReq> loanTagBatchDetailReqs = batchDetailReqMap.get(grayOrderNo);
            List<TNMAssetTaggingReq.AssetTagging> assetTaggings = loanTagBatchDetailReqs.stream().map(tagBatchDetailReq -> {
                AssetTagEnum tagTypeByEnum = AssetTagEnum.getTagTypeByEnum(tagBatchDetailReq.getTagType().name());
                TNMAssetTaggingReq.AssetTagging assetTagging = new TNMAssetTaggingReq.AssetTagging();
                assetTagging.setTermId(tagBatchDetailReq.getStagePlanNo());
                assetTagging.setTagKind(tagTypeByEnum.getTagKind().getCode());
                assetTagging.setTagType(tagTypeByEnum.getTagType());
                assetTagging.setTagContent(tagBatchDetailReq.getTagContent());
                assetTagging.setTagTime(tagBatchDetailReq.getTagTime());
                return assetTagging;
            }).collect(Collectors.toList());
            tnmAssetTaggingReq.setAssetTaggingList(assetTaggings);
            return tnmAssetTaggingReq;
        }).collect(Collectors.toList());
    }


    /**
     * 构建老核心资产打标resp
     * @param tnmAssetTaggingResps
     * @return
     */
    private List<LoanTagBatchDetailResp> buildLoanTagResp(Map<String, List<LoanTagBatchDetailReq>> batchDetailReqMap, List<TNMAssetTaggingResp> tnmAssetTaggingResps){
        // 构建老核心返回对象
        List<LoanTagBatchDetailResp> finalDetailResps = Lists.newArrayList();
        tnmAssetTaggingResps.forEach(tnmAssetTaggingResp -> {
            List<LoanTagBatchDetailReq> loanTagBatchDetailReqs = batchDetailReqMap.get(tnmAssetTaggingResp.getBillNo());
            if (CollectionUtils.isNotEmpty(loanTagBatchDetailReqs)) {
                List<LoanTagBatchDetailResp> detailResps = loanTagBatchDetailReqs.stream().map(loanTagBatchDetailReq -> {
                    LoanTagBatchDetailResp loanTagBatchDetailResp = new LoanTagBatchDetailResp();
                    loanTagBatchDetailResp.setStageOrderNo(tnmAssetTaggingResp.getBillNo());
                    loanTagBatchDetailResp.setStagePlanNo(loanTagBatchDetailReq.getStagePlanNo());
                    loanTagBatchDetailResp.setTagType(loanTagBatchDetailReq.getTagType());
                    loanTagBatchDetailResp.setTagTime(loanTagBatchDetailReq.getTagTime());
                    loanTagBatchDetailResp.setTagContent(loanTagBatchDetailReq.getTagContent());
                    if (tnmAssetTaggingResp.success()) {
                        loanTagBatchDetailResp.setStatus(TagStatusEnum.SUCCEED);
                    } else {
                        loanTagBatchDetailResp.setStatus(TagStatusEnum.FAILED);
                    }
                    loanTagBatchDetailResp.setMessage(tnmAssetTaggingResp.getRespDesc());
                    return loanTagBatchDetailResp;
                }).collect(Collectors.toList());
                finalDetailResps.addAll(detailResps);
            }
        });
        return finalDetailResps;
    }

}
