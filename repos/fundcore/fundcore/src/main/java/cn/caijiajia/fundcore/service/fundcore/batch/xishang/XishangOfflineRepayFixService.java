package cn.caijiajia.fundcore.service.fundcore.batch.xishang;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.IntStream;

@Slf4j
@Service
public class XishangOfflineRepayFixService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService cardService;
    @Autowired
    private TransLogService transLogService;
    @Resource
    protected StagePlanMapper stagePlanMapper;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String bsKey = "fundcore_xishang_offline_repay";

    private static final String split = "|";

    /**
     * @description 2023.04.06修改,支持同时提交多行（回车符分割）
     * 例：
     * 订单号1|期次号|还款总金额|是否结清:0-非结清，1-结清
     * 订单号2|期次号|还款总金额|是否结清:0-非结清，1-结清
     *
     * @date 2023-04-06
     * @author ducx
     * @param externalData
     */
    public void multiPush(String externalData) {
        // 回车符分割
        String [] lines = externalData.split("\n");
        for (String line : lines) {
            // 处理非空行
            if (StringUtils.isNotBlank(line.trim())) {
                push(line.trim());
            }
        }
    }

    public void push(String line) {
        log.info("锡商线下结清补账任务,line={}", line);
        List<String> context = Lists.newArrayList(Splitter.on(split).split(line));
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .stageOrder(context.get(0)) //订单号
                .stage(String.valueOf(context.get(1))) //期次号
                .totalAmount(new BigDecimal(context.get(2))) //还款总金额
                // 0:非结清 1：结清
                .reconType(context.get(3)) //是否结清
                .originData(line)
                .build();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayReconInfo.getStageOrder());

        //是否结清
        boolean isSettle = StringUtils.equals(StageOrderStatus.PAY_OFF.toString(), order.getHbStatus());
        String bizSerial = UUID.randomUUID().toString();

        //记录translog
        insertTransLog(order, repayReconInfo, bizSerial, isSettle);

        //组装请求参数
        List<RepayReq.StagePlanBo> stagePlanBos = new ArrayList<>();
        if (isSettle) {
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                    .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());
            List<StagePlan> stagePlans = stagePlanMapper.selectByExample(example);
            //升序排列，取最小分期数
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            IntStream.range(stagePlans.get(0).getStageNo(), order.getTotalStage() + 1)
                    .forEach(i -> {
                        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                                .stageOrderNo(order.getStageOrderNo())
                                .stage(i).build();
                        stagePlanBos.add(stagePlanBo);
                    });
        } else {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .stage(Integer.parseInt(repayReconInfo.getStage())).build();
            stagePlanBos.add(stagePlanBo);
        }

        //获取卡号
//        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        String cardNo = order.getLendCardNo();
//        if (StringUtils.isBlank(cardNo)) {
//            CardVo cardVo = cardService.getCardInfoByUid(order.getUid());
//            cardNo = cardVo.getCardNo();
//        }
        RepayReq repayReq = RepayReq.builder()
                .repayTotal(repayReconInfo.getTotalAmount().intValue()) //还款总金额
                .cardNo(cardNo)
                .stagePlans(stagePlanBos)
                .uid(order.getUid())
                .bizSerial(bizSerial)
                .build();
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                .bizSerial(bizSerial)
                .loanNo(order.getLoanReceiptNo())
                .assetId(order.getAssetId())
                .settle(isSettle)
                .uid(order.getUid())
                .repayReq(repayReq)
                .online(false)
                .bank(BankEnum.XISHANG.name())
                .stageNoList(Lists.newArrayList(Integer.valueOf(repayReconInfo.getStage())))
                .orderNo(order.getStageOrderNo())
                .onLineRepay(false)
                .dataJson(new JSONObject()).build();

        bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), bo);
    }

    private void insertTransLog(StageOrder order, RepayReconInfo reconInfo, String bizSerial, boolean isSettle) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(bizSerial); //还款第三方扣款流水号
        transLog.setBizSerial(bizSerial); //业务流水号
        transLog.setUid(order.getUid());
        transLog.setBatchNo(bizSerial);
        transLog.setAmount(reconInfo.getTotalAmount().intValue());
        transLog.setBeginStage(Integer.valueOf(reconInfo.getStage()));
        transLog.setEndStage(isSettle ? order.getTotalStage() : Integer.valueOf(reconInfo.getStage()));
        transLog.setStageOrderNo(order.getStageOrderNo());
        transLog.setTransType(ReconciliationConstant.TYPE_REBATE);
        transLog.setMerchDate(new Date());
//        transLog.setDeductChannel(transLogs.get(0).getDeductChannel());
        transLog.setSubTransType(order.getFund() + "_" + ReconciliationConstant.TYPE_REBATE);
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(order.getFund());
//        transLog.setCardNo(transLogs.get(0).getCardNo());
        transLog.setAssetId(order.getAssetId());
        transLogService.insertSelective(transLog);
    }
}
