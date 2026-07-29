package cn.caijiajia.fundcore.job.esign.zbbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZBBANK)
public class ZbbankEsignDownLoadServiceImpl implements IEsignDownLoadService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    /**
     * 协议回灌文件再在
     * @param orderNo
     * @param execDate
     * @param type
     */
    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        try {
            // 文件转移
            transfer(stageOrder, execDate);
        } catch (Exception e) {
            log.warn("执行文件转移失败：[{}]", e.getMessage());
        }
    }

    /**
     * 执行文件传输 (报文网关做转存)
     *
     * @param order
     * @return
     */
    private void transfer(StageOrder order, Date execDate) {

        JSONObject transBo = new JSONObject();
        transBo.put("stageOrderNo", order.getStageOrderNo());
        transBo.put("applyNo", order.getTransSerial());
        transBo.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        transBo.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        transBo.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        transBo.put("loanNo", order.getLoanReceiptNo());
        transBo.put("transSerial", order.getTransSerial());
        transBo.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        transBo.put("creditApplyNo",order.getCreditApplyNo());

        // 获取用户信息
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(order.getUid());
        transBo.put("userApplyInfoResp", userApplyInfoResp);

        //调3.3.3 贷款进度查询接口 - 查询放款阶段的协议
        ObtainContractIdResp contractQueryResp = fundGatewayAdaptor.sendMsg(order.getFund(),
                TransCodeEnum.CONTRACT_QUERY, JSON.toJSONString(transBo), ObtainContractIdResp.class);

        if (!Objects.equals(contractQueryResp.getStatus(), StatusEnum.SUCCESS)) {
            log.warn("{}协议查询失败,fundgw请求参数：{}", order.getFund(), JSON.toJSONString(transBo));
        }

        if (Objects.nonNull(contractQueryResp.getRespJson())) {
            List<Map<String, Object>> fileList = (List<Map<String, Object>>) contractQueryResp.getRespJson().get("fileList");

            for (Map<String, Object> file : fileList) {
                transBo.put("file_type",file.get("file_type").toString());
                transBo.put("file_id",file.get("file_id").toString());

                //协议下载
                ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(),
                        TransCodeEnum.CONTRACT_DOWN, JSON.toJSONString(transBo), ObtainContractIdResp.class);

                if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS)) {
                    log.warn("{}协议文件下载失败,fundgw请求参数：{}", order.getFund(), JSON.toJSONString(transBo));
                }
            }
        }
    }

}