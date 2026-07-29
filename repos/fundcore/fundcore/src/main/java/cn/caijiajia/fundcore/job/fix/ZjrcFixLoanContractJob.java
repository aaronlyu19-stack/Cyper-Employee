package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2022-08-05.
 */
@Slf4j
@JobInfo
public class ZjrcFixLoanContractJob extends FundcoreJobExecutor {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private StageOrderMapper stageOrderMapper;

    private static final List<String> GREATER_27_DAY = Lists.newArrayList("28日", "29日", "30日", "31日");


    @Override
    protected void executeInternal(String externalData) {
        String[] splitResult = externalData.split("\\|");
        String handleType = splitResult[0];
        if ("BYDAY".equals(handleType)) {
            // 外部参数: BYDAY|yyyyMMdd-yyyyMMdd|0.038
            String[] splitDate = splitResult[1].split("-");
            String lprRate = splitResult[2];
            Date beginDate = DateUtils.stringToDate(splitDate[0].trim(), DateStyle.YYYYMMDD);
            Date endDate = DateUtils.stringToDate(splitDate[1].trim(), DateStyle.YYYYMMDD);
            if (beginDate != null && endDate != null && DateTimeComparator.getInstance().compare(beginDate, endDate) <= 0) {
                DateTime begin = new DateTime(beginDate);
                DateTime end = new DateTime(endDate);
                log.info("开始同步日期从{}到{}", beginDate, endDate);
                while (end.isAfter(begin)) {
                    handleTaskByDate(begin.withTimeAtStartOfDay().toDate(), lprRate);
                    begin = begin.plusDays(1);
                }
            }
        }

        if ("BYORDERNO".equals(handleType)) {
            // 外部参数: BYORDERNO|订单号,订单号|0.038
            List<EsignMsg> esignMsgs = new ArrayList<>();
            List<String> orderNos = Splitter.on(",").splitToList(splitResult[1]);
            String lprRate = splitResult[2];
            for (String orderNo : orderNos) {
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                esignMsgs.add(buildZjrcEsignMsg(order, lprRate));
            }
            updateContractState(orderNos);
            eSignProducer.sendESignMessage(esignMsgs);
        }

        if ("BYID".equals(handleType)) {
            // 外部参数: BYID|id,id|0.038
            List<EsignMsg> esignMsgs = new ArrayList<>();
            List<String> idLists = Splitter.on(",").splitToList(splitResult[1]);
            String lprRate = splitResult[2];

            List<Integer> ids = IntStream.range(Integer.valueOf(idLists.get(0)), Integer.valueOf(idLists.get(1)) + 1)
                    .boxed().collect(toList());
            StageOrderExample stageOrderExample = new StageOrderExample();
            stageOrderExample.createCriteria().andIdIn(ids).andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                    StageOrderStatus.PAY_OFF.toString())).andAssetIdEqualTo("ZJRCBANK_ZSPH");
            List<StageOrder> orderNos = stageOrderMapper.selectByExample(stageOrderExample);
            for (StageOrder order : orderNos) {
                esignMsgs.add(buildZjrcEsignMsg(order, lprRate));
            }
            updateContractState(Lists.transform(esignMsgs, EsignMsg::getBizSerial));
            eSignProducer.sendESignMessage(esignMsgs);
        }
    }

    private void handleTaskByDate(Date day, String lprRate) {
        List<StageOrder> ordersByHbStatusAndBizDate = stageOrderService.getOrdersByHbStatusAndBizDateAndAssetId(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), day, "ZJRCBANK_ZSPH");
        List<EsignMsg> esignMsgs = new ArrayList<>();
        log.info("紫金日期:{},开始重新生成协议数量:{}", DateUtils.dateToString(day, DateStyle.YYYYMMDD), ordersByHbStatusAndBizDate.size());
        for (StageOrder stageOrder : ordersByHbStatusAndBizDate) {
            esignMsgs.add(buildZjrcEsignMsg(stageOrder, lprRate));
        }

        if (CollectionUtils.isNotEmpty(esignMsgs)) {
            List<String> orderNoList = Lists.transform(esignMsgs, EsignMsg::getBizSerial);
            updateContractState(orderNoList);
            log.info("紫金重新发送借款协议消息:{}", esignMsgs.size());
            eSignProducer.sendESignMessage(esignMsgs);
        }
    }

    private void updateContractState(List<String> collect) {
        ContractLog contractLog = new ContractLog();
        contractLog.setState(ESignStateEnum.INIT.name());
        contractLogService.updateLogBySerialListAndName(collect, "zjnsyh_grjkxy", contractLog);


        ContractSignLog signLog = new ContractSignLog();
        signLog.setContractStatus(ESignStateEnum.INIT.name());
        contractSignLogService.updateSignLogByOrderListAndType(collect, "zjnsyh_grjkxy", signLog);
    }

    private EsignMsg buildZjrcEsignMsg(StageOrder order, String baseRate) {
        //List<String> assetZhxList = Lists.newArrayList("ZJRCBANK", "ZJRCBANK_ZHX_FDB");
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo deditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());

        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode("zjnsyh_grjkxy").repair("true").build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        String zjrcRate = order.getFundInterestRate().toPlainString();
        log.info("紫金资金成本利率:{}", zjrcRate);

        BigDecimal lprRate = new BigDecimal(zjrcRate).subtract(new BigDecimal(baseRate).multiply(BigDecimal.valueOf(100)));
        Date currentDate = new Date();
        if (order.getBizDate() != null) {
            currentDate = order.getBizDate();
        }

        params.put("contractNoNew", order.getStageOrderNo());
        params.put("signDay", DateUtils.dateToString(currentDate, DateStyle.YYYY_MM_DD_CN));
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("userEmail", userInfo.getEmail());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("principle", amount);
        params.put("stage", order.getTotalStage());
        params.put("loanStartDate", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(currentDate));
        String loanEndDate = new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(new DateTime(currentDate).plusMonths(order.getTotalStage()).toDate());
        String curDay = loanEndDate.substring(loanEndDate.indexOf("月") + 1);
        if (GREATER_27_DAY.contains(curDay)) {
            loanEndDate = loanEndDate.replace(curDay, "27日");
        }
        params.put("loanEndDate", loanEndDate);
        params.put("interestrate", String.valueOf(lprRate));
        params.put("lendCardName", deditCardVo.getBankName());
        params.put("lendCardNo", deditCardVo.getCardNo());
        // 新增货款利率
        params.put("feeRate", zjrcRate);

        if (Objects.equals(order.getAssetId(), "ZJRCBANK") ||
                Objects.equals(order.getAssetId(), "ZJRCBANK_ZHX_FDB")) {
            params.put("guaranteeCpy", "中禾信融资担保（福建）有限公司");
            params.put("guaranteeCpyAbbr", "中禾信担保");
        }
        if (Objects.equals(order.getAssetId(), "ZJRCBANK_ZSPH")) {
            params.put("guaranteeCpy", "中世普惠融资担保（福建）有限公司");
            params.put("guaranteeCpyAbbr", "中世普惠担保");
        }
        if (Objects.equals(order.getAssetId(), "ZJRCBANK_XAHF")) {
            params.put("guaranteeCpy", "西安鸿飞融资担保有限公司");
            params.put("guaranteeCpyAbbr", "西安鸿飞担保");
        }
        eSignMsg.setParam(params);
        return eSignMsg;
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZJRCBANK.name());
        return externalData;
    }


}
