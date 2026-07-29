package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2025/4/2
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZHONGANBX)
public class ZhonganbxEsignDownLoadService implements IEsignDownLoadService {
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private IFileTransferService fileTransferService;

    @Autowired
    private FundStandardSpecialNotifyEsignService fundStandardSpecialNotifyEsignService;


    @Autowired
    private Configs configs;


    private static List<String> OrderStatusList = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString());

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        //众安三份需回灌协议
        //1. 华夏银行：《借款协议》、《个人征信及用户信息授权书》，每次放款都要回灌
        //2. 众安保险：《征信授权书》，第一次授信且放款成功后回灌，其余同一笔授信对应的不用回灌
        //3.兴业银行
        //4.众安小贷
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据资方判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> rechargedEsigns = eSignConfigAnalysisService.getRechargeInfo(stageOrder.getFund(), stageOrder.getAssetId());
        if (CollectionUtils.isEmpty(rechargedEsigns)) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
        }
        //根据资方实际返回的放款方获取所需回灌的协议
        fundStandardSpecialNotifyEsignService.filteRechargedEsigns(rechargedEsigns,stageOrder);
        List<StageOrder> orders=stageOrderService.getSuccessStageOrderByUidLimitByIdASC(stageOrder.getUid());
        if (orders != null && !Objects.equals(orders.get(0).getStageOrderNo(), orderNo)) {
            //最早的订单与当前订单不一致的情况下，认定为是循环额度下的其余订单,则众安侧授信授权书无需回灌
            rechargedEsigns = rechargedEsigns.stream()
                    .filter(esign -> !"zhonganbx.zagrzxjiyhxxsqs.recharge".equals(esign.getInterfaceId()))
                    .collect(Collectors.toList());
        }
        //众安循环额度,放款协议
        // 执行文件传输
        rechargedEsigns.stream().forEach(bankEsignInfo -> {
                transfer(bankEsignInfo, stageOrder.getFund(), stageOrder, execDate);
        });
        if (OrderStatusList.contains(stageOrder.getFundStatus())) {
            fundStandardSpecialNotifyEsignService.rechargeEsignDownLoad(orderNo, execDate,type);
        } else {
            log.info("ZxbankEsignDownLoadService订单放款失败无需回灌协议,{}", orderNo);
        }

    }

    /**
     * 执行文件传输
     *
     * @param bankEsignInfo
     * @param bank
     * @param order
     * @return
     */
    protected FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        //如果判读是非联合贷,无需回灌中关村协议
        Map<String, Object> exts = Maps.newHashMap();
        exts.put("lendApplyNo", order.getTransSerial());
        exts.put("creditApplyNo", creditInfo.getRsv1());
        exts.put("bizDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("creditDate", DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        exts.put("lendApplyDate", order.getTransSerial().substring(8,16));
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);
        if(resultBo.getStatus()!= StatusEnum.SUCCESS){
            throw new RuntimeException("众安协议文件拉取失败:"+order.getStageOrderNo()+":"+node.getInterfaceId());
        }
        return resultBo;
    }


}
