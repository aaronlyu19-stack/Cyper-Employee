package cn.caijiajia.accountingoperation.service.standingbook;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.standingbook.PledgeHandleStatus;
import cn.caijiajia.accountingoperation.domain.ChargeTransLog;
import cn.caijiajia.accountingoperation.domain.OfflineRepayChargeRelation;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import cn.caijiajia.reconciliation.common.util.DateUtils;
import cn.caijiajia.standingbook.common.req.ChargeUpOffAccountReq;
import cn.caijiajia.standingbook.common.resp.Response;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
/**
 * 溢缴款转收入推送台账
 * create date: 2020/12/21
 * @author yuzhimin
 */
@Service
@Slf4j
public class ChargeTransService {

    @Autowired
    private Configs configs;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private ChargeTransManger chargeTransManger;

    @Autowired
    private StandingBookFeignClient standingBookFeignClient;

    private static final String CONF_REINCOMEDAYS= "reIncomeDays";
    private static final String CONF_FETCHTAGCOUNT= "fetchTagCount";
    private static final String CONF_FETCHPUSHCOUNT= "fetchPushCount";
    private static final String CONF_PARTITIONSIZE= "partitionSize";

    private static final String STANDINGBOOK_SUCESS= "200";
    @Autowired
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;
    /**
     * 超过365天 溢缴款大于0的 打标记，
     * 数据量不大，单job执行即可
     */
    public void addReIncomeTag() {
        LocalDate localDateTime = LocalDate.now().minusDays(configs.getChargeTransCfg().get(CONF_REINCOMEDAYS));

        List<OverFlowPayment> overFlowPayments =  overFlowPaymentMapper.queryNeedOverFlowPayment(configs.getChargeTransCfg().get(CONF_FETCHTAGCOUNT),DateUtils.convertLocalDate2Date(localDateTime));
        if(CollectionUtils.isEmpty(overFlowPayments)){
            return;
        }
        //1.打标
        //2. 保存进交易日志表
        int partitionSize = configs.getChargeTransCfg().get(CONF_PARTITIONSIZE);
        List<List<OverFlowPayment>> partition = Lists.partition(overFlowPayments, partitionSize);
        for (List<OverFlowPayment> targetList : partition) {
            chargeTransManger.dealReIncomeTag(targetList, ChargeTypeEnum.TRANSF_IN);
        }

    }

    /**
     * 推台账job
     */
    public void pushChargeTransToStandingBook(){
        int count = configs.getChargeTransCfg().get(CONF_FETCHPUSHCOUNT);
        List<ChargeTransLog> chargeTransLogs = chargeTransManger.queryNeedHandleLog(count, PledgeHandleStatus.U.name());
        if(CollectionUtils.isEmpty(chargeTransLogs)){
            return;
        }
        JSONObject jsonObject = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        JSONObject shuHe = jsonObject.getJSONObject(Constants.SHUHE_UPPER_CASE);
        chargeTransLogs.forEach(item -> pushStandingBook(item, shuHe));
    }

    private void pushStandingBook(ChargeTransLog chargeTransLog, JSONObject shuHe){
        ChargeUpOffAccountReq accountReq = new ChargeUpOffAccountReq();
        BeanCopyUtil.copy(chargeTransLog, accountReq);
        if(!StringUtils.isEmpty(accountReq.getChannel())) {
            JSONObject channel = shuHe.getJSONObject(accountReq.getChannel());
            String type = channel != null ? channel.getString("TYPE") : null;
            accountReq.setChannelType(type == null ? null : type.equals(RepayTypeEnum.OFFLINE.name()) ? RepayTypeEnum.OFFLINE.name() : RepayTypeEnum.ONLINE.name());
        }
        if (ChargeTypeEnum.CHARGE_OFF.name().equals(chargeTransLog.getChargeType())) {
            String workNo = chargeTransLog.getWorkNo();
            List<OfflineRepayChargeRelation> allByWorkOrder = offlineRepayChargeRelationRepository.findAllByWorkOrder(workNo, null);
            if (!CollectionUtils.isEmpty(allByWorkOrder)) {
                accountReq.setOfflineRepayNotDealFlag(true);
            }
        } else if (ChargeSubTypeEnum.REPAY_REVERSE_WORK.name().equals(chargeTransLog.getChargeSubType())) {
            accountReq.setOfflineRepayNotDealFlag(true);
        }
        Response response = null;
        try {
            response = standingBookFeignClient.receiveChargeUpOffAccount(accountReq);
            if(response != null && STANDINGBOOK_SUCESS.equals(response.getCode())){
                chargeTransLog.setHandleStatus(PledgeHandleStatus.S.name());
                chargeTransManger.updateChargeTransLogHandleStatus(chargeTransLog);
            }
        }catch (Exception e){
            log.error("push standingbook error,{}",e);
        }


    }

}
