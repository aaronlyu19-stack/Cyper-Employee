package cn.caijiajia.accountingoperation.service.refund;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.common.bo.RefundTrialReq;
import cn.caijiajia.accountingoperation.domain.RefundTrialResult;
import cn.caijiajia.accountingoperation.domain.RefundTrialResultExample;
import cn.caijiajia.accountingoperation.mapper.RefundTrialResultMapper;
import cn.caijiajia.accountingoperation.service.RefundOrderTrialV2Service;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.tradecommon.dataloader.handler.IDataLoaderHandler;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2020-04-27 13:44
 */
@Service
public class RefundTrialHandler implements IDataLoaderHandler<RefundTrialReq> {

    @Autowired
    private RefundOrderTrialV2Service refundOrderTrialV2Service;


    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RefundTrialResultMapper refundTrialResultMapper;

    @Override
    public void handle(List<RefundTrialReq> list) {
        if (CollectionUtils.isEmpty(list)){
            return;
        }
        List<String> orderNoList = list.stream().map(RefundTrialReq::getOrdNo).collect(Collectors.toList());

        RefundTrialResultExample example = new RefundTrialResultExample();
        example.createCriteria().andOrderNoIn(orderNoList);
        refundTrialResultMapper.deleteByExample(example);

        List<RefundTrialBo> refundTrialBos = Lists.newArrayList();
        refundOrderTrialV2Service.buildRefundTrialBos(orderNoList,refundTrialBos);
        if(CollectionUtils.isEmpty(refundTrialBos)){
            return;
        }
        refundTrialResultMapper.batchInsert(refundTrialBos.stream().map(e-> {
            RefundTrialResult refundTrialResult = new RefundTrialResult();
            refundTrialResult.setAssetId(e.getAssetId());
            refundTrialResult.setBank(e.getBank());
            refundTrialResult.setNotThroughInterest(Integer.valueOf(e.getNotThroughInterest()));
            refundTrialResult.setShouldRefundAmount(Integer.valueOf(e.getShouldRefundAmount()));
            refundTrialResult.setThroughInterest(Integer.valueOf(e.getThroughInterest()));
            refundTrialResult.setOrderNo(e.getOrderNo());
            refundTrialResult.setSettleDate(DateUtil.convert2Date(e.getSettleDate(),"yyyy-MM-dd HH:mm:ss"));
            refundTrialResult.setUid(e.getUid());
            return refundTrialResult;
        }).collect(Collectors.toList()));
    }

    @Override
    public ModelMapper getModelMapper() {
        return modelMapper;
    }


}
