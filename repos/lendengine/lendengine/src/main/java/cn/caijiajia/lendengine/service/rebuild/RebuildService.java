package cn.caijiajia.lendengine.service.rebuild;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.RebuildOrderReq;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRebuildRepository;
import cn.caijiajia.lendengine.lendapply.repository.util.LendApplyRebuildUtils;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.event.handler.EsignProduceEventHandler;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;


/**
 * Name: cn.caijiajia.lendengine.service.rebuild<br>
 * Date: 2020-03-11<br>
 * Time: 18:32<br>
 *
 * @author zhangzhiwei
 */
@Slf4j
@Service
public class RebuildService {

    private final static String REBUILD_DESC = "超放重建订单";
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private LoanCoreService loanCoreService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private LendApplyRebuildRepository lendApplyRebuildRepository;
    @Autowired
    private EsignProduceEventHandler esignProduceEventHandler;
    @Autowired
    private IEsignService esignService;

    /**
     * 超放重建订单
     *
     * @param req   重建订单请求
     * @return  重建结果
     */
    public LendengineBaseResp rebuildOrder(RebuildOrderReq req) {

        LendengineBaseResp resp = new LendengineBaseResp();
        LendApply lendApply = lendApplyService.getByOrderNo(req.getOldOrderNo(), false);
        if (lendApply == null) {
            setErrorInfo(resp);
            return resp;
        }
        LendApply apply = lendApplyService.getByOrderNo(req.getNewOrderNo(), false);
        if (apply != null) {
            resp.setRespCode(200);
            return resp;
        }
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanCoreService.queryTnqBillV2(CommonOrderQueryInput.builder()
                .uid(req.getUid()).orderNos(Lists.newArrayList(req.getNewOrderNo())).build());
        if (tnqBillRespFeignV2 == null || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            setErrorInfo(resp);
            return resp;
        }
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillRespFeignV2.getLoanList().get(0);

        LendApply lendApplyNew = modelMapper.map(lendApply, LendApply.class);
        lendApplyNew.setCreatedAt(null);
        lendApplyNew.setUpdatedAt(null);
        lendApplyNew.setOrderNo(req.getNewOrderNo());
        lendApplyNew.setCusOrderNo(req.getCusOrderNo());
        lendApplyNew.setApplyStatus(LendApplyStatus.lent);
        lendApplyNew.setStatusDesc(REBUILD_DESC);
        lendApplyNew.setAssetBank(loanInfoNewItemFeignV2.getBank());
        lendApplyNew.setAssetProductId(loanInfoNewItemFeignV2.getAssetId());
        String bizSerial = IDUtils.genId();
        lendApplyNew.setParentBizSerial(bizSerial);
        lendApplyNew.setBizSerial(bizSerial);
        lendApplyNew.setLendApplyNo(IDUtils.genId());
        LendApplyRebuildUtils.extendFiledPutRebuildInfo(lendApplyNew, LendApplyRebuildUtils.REBUILD_LEND_OVER);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid(lendApplyNew.getUid());
        lendRecord.setBizType(lendApplyNew.getBizType());
        lendRecord.setOrderNo(lendApplyNew.getOrderNo());
        lendRecord.setLendCardId(lendApplyNew.getLendCardId());
        lendRecord.setAssetBank(lendApplyNew.getAssetBank());
        lendRecord.setAssetProductId(lendApplyNew.getAssetProductId());
        lendRecord.setBizSerial(lendApplyNew.getBizSerial());
        lendRecord.setLendStatus(LendStatus.lent);
        lendRecord.setStatusDesc(REBUILD_DESC);
        lendRecord.setLendSnapshot(JSONObject.toJSONString(new LendApplyBo()));
        lendApplyRebuildRepository.save(lendApplyNew, lendRecord);
        esignProduceEventHandler.saveEvent(lendApplyNew.getOrderNo(), lendApplyNew.getBizSerial());
        //协议
        esignService.doProductCreditContract(lendApplyNew.getOrderNo());
        resp.setRespCode(200);
        return resp;
    }

    private void setErrorInfo(LendengineBaseResp lendengineBaseResp) {
        lendengineBaseResp.setRespCode(ErrorRspCode.REBUILD_ORDER_NOT_EXITS.getCode());
        lendengineBaseResp.setRespMsg(ErrorRspCode.REBUILD_ORDER_NOT_EXITS.getMsg());
    }

}
