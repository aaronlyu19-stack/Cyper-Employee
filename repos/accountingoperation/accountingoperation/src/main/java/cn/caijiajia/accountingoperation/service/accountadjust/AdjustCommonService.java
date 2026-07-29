package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.req.assetlabel.LabelInfoCondition;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-11-09 1:46 下午
 */
@Service
@Slf4j
public class AdjustCommonService {

    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;

    public List<AssetLabelDTO> getAssetLabel(String orderNo, String assetId, Integer stageNo, LabelTypeEnum labelTypeEnum) {
        QueryAssetLabelListReq listReq = new QueryAssetLabelListReq();
        listReq.setOrderNo(orderNo);
        listReq.setAssetId(assetId);
        listReq.setStageNo(stageNo);
        LabelInfoCondition labelInfoCondition = new LabelInfoCondition();
        labelInfoCondition.setLabelType(labelTypeEnum);
        listReq.setLabelInfoConditions(Arrays.asList(labelInfoCondition));
        listReq.setPageSize(Integer.MAX_VALUE);
        PagingResult<AssetLabelDTO> result = assetLabelFeignClient.queryAssetLabelList(listReq);
        List<AssetLabelDTO> assetLabelDTOS = new ArrayList<>();
        if (result != null && CollectionUtils.isNotEmpty(result.getRecords())) {
            assetLabelDTOS = result.getRecords();
        }
        return assetLabelDTOS;
    }

}
