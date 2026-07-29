package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfDeductApplyResponse;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfDeductQueryResponse;
import cn.caijiajia.channelcore.difference.yzf.enums.RepayEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldApplyResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldResultResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfdeductRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.common.CommonService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant.RouteName_Code;

@Service
@Slf4j
public class YzfRepayService {
    @Autowired
    private CommonService commonService;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    /** 代扣申请 **/
    public YzfWithHoldApplyResp withHoldApply(String orderNo,String deductSeqNo){
        YzfdeductRequest yzfdeductRequest=this.withHoldBo(orderNo,deductSeqNo);
        //call第三方
        YzfDeductApplyResponse yzfDeductApplyResponse=commonService.egressPost(RouteName_Code, "withHoldApply", yzfdeductRequest, YzfDeductApplyResponse.class);

        YzfWithHoldApplyResp yzfWithHoldApplyResp=new YzfWithHoldApplyResp();
        yzfWithHoldApplyResp.setOrderNo(orderNo);
        yzfWithHoldApplyResp.setDeductSeqNo(deductSeqNo);
        yzfWithHoldApplyResp.setResult(RespChannelCoreCode.STATUS_F.getCode());
        if(null!=yzfDeductApplyResponse){
            yzfWithHoldApplyResp.setResult(Boolean.parseBoolean(yzfDeductApplyResponse.getSuccess())
                    ?RespChannelCoreCode.STATUS_S.getCode()
                    :RespChannelCoreCode.STATUS_F.getCode());

            yzfWithHoldApplyResp.setReasonCode(yzfDeductApplyResponse.getErrorCode());
            yzfWithHoldApplyResp.setReasonMsg(yzfDeductApplyResponse.getErrorMsg());
        }
        return yzfWithHoldApplyResp;
    }


    /** 代扣结果查询 **/
    public YzfWithHoldResultResp withHoldResult(String orderNo,String deductSeqNo){
        YzfdeductRequest yzfdeductRequest=this.withHoldBo(orderNo,deductSeqNo);
        //call第三方
        YzfDeductQueryResponse yzfDeductQueryResponse=commonService.egressPost(RouteName_Code, "withHoldResult", yzfdeductRequest, YzfDeductQueryResponse.class);

        YzfWithHoldResultResp yzfWithHoldResultResp=new YzfWithHoldResultResp();
        yzfWithHoldResultResp.setOrderNo(orderNo);
        yzfWithHoldResultResp.setDeductSeqNo(deductSeqNo);
        yzfWithHoldResultResp.setResult(RespChannelCoreCode.STATUS_F.getCode());
        if(null!=yzfDeductQueryResponse){
            YzfDeductQueryResponse.Rssult result=yzfDeductQueryResponse.getResult();
            if(null!=result && !StringUtils.isEmpty(result.getMessage())){
                String messageStr=result.getMessage();
                YzfDeductQueryResponse.Message message= JSONObject.parseObject(messageStr,YzfDeductQueryResponse.Message.class);
                if(RepayEnum.COMPLETE.name().equalsIgnoreCase(message.getProcessStatus())){
                    if(RepayEnum.SUCCESS.name().equalsIgnoreCase(message.getStatus())){
                        yzfWithHoldResultResp.setResult(RespChannelCoreCode.STATUS_S.getCode());
                    }else {
                        yzfWithHoldResultResp.setResult(RespChannelCoreCode.STATUS_F.getCode());
                    }
                }else {
                    yzfWithHoldResultResp.setResult(RespChannelCoreCode.STATUS_P.getCode());
                }
                List<YzfWithHoldResultResp.RepayDetail> repayDetails=new ArrayList<>();
                if(!CollectionUtils.isEmpty(message.getRepayDetails())){
                    for(YzfDeductQueryResponse.RepayDetail detail:message.getRepayDetails()){
                        YzfWithHoldResultResp.RepayDetail repayDetail=YzfWithHoldResultResp.RepayDetail.builder()
                                .repayAmount(detail.getAmount())
                                .stageNo(detail.getPeriod())
                                .currentStatus(this.transRepayStatus(detail.getCurrentStatus()))
                                .build();
                        repayDetails.add(repayDetail);
                    }
                    yzfWithHoldResultResp.setRepayDetails(repayDetails);
                }
            }
            yzfWithHoldResultResp.setReasonCode(yzfDeductQueryResponse.getErrorCode());
            yzfWithHoldResultResp.setReasonMsg(yzfDeductQueryResponse.getErrorMsg());
        }
        return yzfWithHoldResultResp;
    }

    private YzfdeductRequest withHoldBo(String orderNo,String deductSeqNo){
        this.validParams(orderNo,deductSeqNo);
        LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(orderNo,RouteName_Code);
        if(lendOrder==null || StringUtils.isEmpty(lendOrder.getSerial())){
            throw new BizException("无第三方订单号 ");
        }
        return YzfdeductRequest.builder()
                .orderNo(lendOrder.getSerial())
                .deductSeqNo(deductSeqNo)
                .build();
    }


    private String transRepayStatus(String status){
        RepayEnum repayEnum=RepayEnum.valueOf(status);
        switch (repayEnum){
            case SUCCESS:
                return RepayOrderStatusEnum.REPAY_SUCCESS.name();
            case FAIL:
                return RepayOrderStatusEnum.REPAY_FAIL.name();
            case APPLYFAIL:
                return RepayOrderStatusEnum.REPAY_FAIL.name();
            case REPAYING:
                return RepayOrderStatusEnum.PROCESSING.name();
            default:
                return RepayOrderStatusEnum.PROCESSING.name();
        }
    }

    private void validParams(String orderNo,String deductSeqNo){
       if(StringUtils.isEmpty(orderNo)){
           throw new BizException("orderNo 不能为空");
       }
        if(StringUtils.isEmpty(deductSeqNo)){
            throw new BizException("deductSeqNo 不能为空");
        }

    }


}
