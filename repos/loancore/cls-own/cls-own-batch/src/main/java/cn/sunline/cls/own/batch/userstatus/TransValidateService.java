package cn.sunline.cls.own.batch.userstatus;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.DataValidateInfoBo;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.daily.SpecialProductProcessCommonService;
import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class TransValidateService {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private LoanCutMsgManager loanCutMsgManager;

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private SpecialProductProcessCommonService specialProductProcessCommonService;

    @Autowired
    private LoanInfoService loanInfoService;
    @Autowired
    private AccountService accountService;

    public DataValidateInfoBo praseParam(String externalData){
        return JSON.parseObject(externalData, new TypeReference<DataValidateInfoBo>() {
        }, new Feature[0]);

    }

    /**
     * 验证逾期消息
     * @param uids
     */
    public void sendCutMsg(List<String> uids){
        if(CollectionUtils.isEmpty(uids)){
            return;
        }
        for (String uid: uids){
            List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
            // ~ 更新账户预期状态，并发送消息
            accountService.updateAccountOverDueStatusAndSendMessage(uid, null,clsLoans);
            accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);
            loanCutMsgManager.sendCutMsg(uid,null, clsLoans);
            loanCutMsgManager.sendApiAssetMsg(uid,clsLoans);
        }



    }

    public void checkFreeCoupon(List<Long> ids){
        if(CollectionUtils.isEmpty(ids)){
            return;
        }
        List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(ids);
        List<Long> billNos = null;
        List<Long> procBillNos = null;
        specialProductProcessCommonService.processFreeCoupon(loanInfos, billNos, procBillNos);
        logger.info("checkFreeCoupon,ids:{},billNos:{},procBillNos:{}",ids, billNos, procBillNos);




    }
}
