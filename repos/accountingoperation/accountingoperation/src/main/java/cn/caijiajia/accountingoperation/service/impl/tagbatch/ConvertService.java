package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.TagBatchStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.TagConstants;
import cn.caijiajia.accountingoperation.domain.TagBatchDetail;
import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * date 2019/12/30
 * time 下午5:26
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class ConvertService {

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    public List<TagBatchDetail> convertToTagBatchDetail(TagDataRecord tagDataRecord) {
        if(generateAllPlan(tagDataRecord)){
            List<String> orderList = new ArrayList();
            orderList.add(tagDataRecord.getOrderNo());
            StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(null,null, orderList, null,true, false);
            OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
            List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
            return planInfoList.stream().map(it->{
                TagBatchDetail tagBatchDetail = convertDetail(tagDataRecord);
                tagBatchDetail.setStagePlanNo(it.getStagePlanNo());
                tagBatchDetail.setStagePlan(it.getStageNo());
                return tagBatchDetail;
            }).collect(Collectors.toList());
        }else{
            return Lists.newArrayList(convertDetail(tagDataRecord));
        }
    }
    public boolean generateAllPlan(TagDataRecord tagDataRecord){
        TagGroupEnum groupEnum = TagGroupEnum.valueOf(tagDataRecord.getTagGroup());
        return TagConstants.orderLevelTagGroup(groupEnum);
    }

    public TagBatchDetail convertDetail(TagDataRecord tagDataRecord){
        TagBatchDetail tagBatchDetail = new TagBatchDetail();
        tagBatchDetail.setBatchNo(tagDataRecord.getBatchNo());
        tagBatchDetail.setBank(tagDataRecord.getBank());
        tagBatchDetail.setLendFund(tagDataRecord.getLendFund());
        tagBatchDetail.setStageOrderNo(tagDataRecord.getOrderNo());
        tagBatchDetail.setStagePlanNo(tagDataRecord.getStagePlanNo());
        tagBatchDetail.setStagePlan(tagDataRecord.getStagePlan());
        tagBatchDetail.setTagType(tagDataRecord.getTagType());
        tagBatchDetail.setAssetId(tagDataRecord.getAssetId());
        tagBatchDetail.setTagContent(tagDataRecord.getTagExtend());
        if (StringUtils.isNotBlank(tagDataRecord.getHandleStatus()) && Constants.TAG_APPLY_FAILURE.equals(tagDataRecord.getHandleStatus())) {
            tagBatchDetail.setStatus(TagBatchDetailStatusEnum.FAILED.name());
            tagBatchDetail.setMessage(tagDataRecord.getHandleDesc());
        } else {
            tagBatchDetail.setStatus(TagBatchStatusEnum.INIT.name());
            tagBatchDetail.setMessage(null);
        }
        tagBatchDetail.setTagDate(new Date());
        return tagBatchDetail;
    }
}
