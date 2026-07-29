package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.CustomerInfoResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.standard.infoupload.CustomerInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 补传客户信息中原3/4/5
 */
@Slf4j
@JobInfo(jobName = "fundStandardSendCustInfoFixJob")
public class FundStandardSendCustInfoFixJob extends FundcoreJobExecutor {
    @Autowired
    private List<CustomerInfoService> customerInfoServiceList;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            String[] param =externalData.split(",");
            int size =param.length;
            for(int i=0;i<size;i++){
                sendCustInfo(DbKeyThreadlocalStore.getBankThreadLocal(),param[i]);
            }
        }


    }
    /**
     * 客户信息手工推送
     * @param bank
     * @param uid
     */
    private void sendCustInfo(String bank,String uid){
        try {
            String bizSerial = String.join("_", "fundstard_custinfo_fix", String.valueOf(System.currentTimeMillis()));
            LendForm lendForm = new LendForm();
            lendForm.setBank(bank);
            lendForm.setUid(uid);
            lendForm.setBizSerial(bizSerial);
            // 支持的银行卡
            String bankSupport = lendForm.getBank();
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", lendForm.getUid());
            // 如果不用可以不用配置，默认返回一个new JSONObject()
            JSONObject dataJson = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.CUSTOMER_INFO_MAINTAIN, params);
            if (dataJson == null) {
                log.warn("FundStandardSendCustInfoFixJob_客户信息获取失败,{}",uid);
                return ;
            }
            CustomerInfoBo customerInfoBo = CustomerInfoBo.builder()
                    .uid(uid)
                    .bank(bankSupport)
                    .lendForm(lendForm)
                    .dataJson(dataJson)
                    .applyNo(bizSerial)
                    .build();
            List<CustomerInfoService> customerInfoMaintainServiceList = ServiceSupportUtils.getServices(customerInfoServiceList, BankEnum.valueOf(bank));

            CustomerInfoResult result = customerInfoMaintainServiceList.get(0).customerMaintain(customerInfoBo);
            if (result == null) {
                log.warn("FundStandardSendCustInfoFixJob_客户信息推送失败,{}",uid);
                return ;
            }
            log.info("FundStandardSendCustInfoFixJob_CustomerInfoResult=,{}",JSONObject.toJSONString(result));
        }catch (Exception e){
            log.warn("FundStandardSendCustInfoFixJob_is_error,{},{}",uid,e);
        }
    }
}
