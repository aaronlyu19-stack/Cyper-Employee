package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 合同上传
 *
 * @Author wangjingyuan
 * @Date 2019-07-12 13:57
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.CONTRACTUPLOAD)
public class ContractUploadFenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        return null;
    }

    /**
     * 分页查询放款成功的订单
     *
     * @param bank
     * @param execDt
     * @param startPage
     * @param numPerPage
     * @return
     */
    @Override
    public Tuple<Boolean, List<String>> getGenInfos(String bank, Date execDt, int startPage, int numPerPage) {

        StageOrderExample soExample = new StageOrderExample();
        if (eSignConfigs.getEsignOrderbyHbStatus().contains(bank)) {
            soExample.createCriteria()
                    .andBizDateEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        } else {
            soExample.createCriteria().andHbStatusIn(
                            Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString()))
                    .andBizDateEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        int startNum = numPerPage * (startPage - 1);
        String pageSplit = new StringBuilder().append(" limit ").append(startNum).append(",").append(numPerPage).toString();
        soExample.setOrderByClause("stage_order_no desc " + pageSplit);
        List<StageOrder> orders = stageOrderMapper.selectByExample(soExample);
        if (orders == null || orders.size() == 0) {
            return new Tuple<>(true, null);
        } else {
            if (eSignConfigs.getEsignOrderbyHbStatus().contains(DbKeyThreadlocalStore.getBankThreadLocal())) {
                List<StageOrder> newOrders = orders.stream().filter(stageOrder -> stageOrderByinsideReject(stageOrder.getBizSerial())).collect(toList());
                List<String> orderNos = newOrders.stream().map(StageOrder::getStageOrderNo).collect(toList());
                return new Tuple<>(orderNos.size() != numPerPage, orderNos);
            }
            List<String> orderNos = orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
            return new Tuple<>(orderNos.size() != numPerPage, orderNos);
        }

    }

    /***
     * 判断当前订单是否是内部原因导致失败
     * @param bizSerial
     * @return
     */
    public boolean stageOrderByinsideReject(String bizSerial) {
        TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
        if (transLog != null) {
            String respCode = transLog.getRespCode();
            //内部原因(影像缺失)导致没有发起申请
            if (String.valueOf(ErrorResponse.FILE_GET_ERR_CODE).equals(respCode)) {
                return false;
            }
        }
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(bizSerial,
                BizFlowStatus.SUCCESS);
        LendTransBo lendTrans = JSONObject.parseObject(JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("value"), LendTransBo.class);
        if (lendTrans.getInsideReject()) {
            return false;
        }
        return true;
    }
}
