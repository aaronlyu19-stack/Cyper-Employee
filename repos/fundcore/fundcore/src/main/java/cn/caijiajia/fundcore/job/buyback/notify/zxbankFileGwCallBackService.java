package cn.caijiajia.fundcore.job.buyback.notify;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FoundConfigGwCallBackService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author liuhai
 * @Date : 2024/6/5
 */
@Slf4j
@Service
public class zxbankFileGwCallBackService extends FoundConfigGwCallBackService {
    //借据维度
    public final String ZXBANK_BUSINESS_INFO_INTERFACE_ID="u.zxbank.businessInfo.txt.step2";
    //分期维度
    public final String ZXBANK_REPAY_PLAN_INTERFACE_ID="u.zxbank.businessInfo.txt.step2";
    //
    public final String ZXBANK_GUARANTEE_LIST_INTERFACE_ID="u.zxbank.guarantee.list";
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        log.info("振兴文件网关回灌处理：{}", fileGwNotifyReq.getInterfaceId());
        JSONObject dataJson = new JSONObject();
        String name="";
        TransCodeEnum transCodeEnum=TransCodeEnum.UPLOAD_FILE;
        if (ZXBANK_BUSINESS_INFO_INTERFACE_ID.equals(fileGwNotifyReq.getInterfaceId())) {
            name = "BusinessFileInfo";
        } else if (ZXBANK_REPAY_PLAN_INTERFACE_ID.equals(fileGwNotifyReq.getInterfaceId())) {
            name = "RepayPlanFileInfo";
        } else if (ZXBANK_GUARANTEE_LIST_INTERFACE_ID.equals(fileGwNotifyReq.getInterfaceId())) {
            name = "GuaranteeFileInfo";
            transCodeEnum = TransCodeEnum.FILE_NOTICE;
        }
        dataJson.put("applyNo", name + new SimpleDateFormat("yyyyMMdd").format(new Date()));
        dataJson.put("contractNames", "");
        dataJson.put("transType", "5");
        dataJson.put("dstPath", fileGwNotifyReq.getResultPath());
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(BankEnum.ZXBANK.name(), transCodeEnum,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult.getStatus() == StatusEnum.SUCCESS) {
            log.info("振兴文件网关回灌处理处理成功,请求编号为:" + dataJson.get("applyNo"));
        }
        return RespCode.SUCCESS;
    }

    @Override
    public int getOrder() {
        return super.getOrder();
    }

    @Override
    protected String getBank() {
        return BankEnum.ZXBANK.name();
    }
}
