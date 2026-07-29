package cn.caijiajia.fundcore.service.pipeline.v2.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.DistrictCodeService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.division.ObtainDivisionService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import cn.caijiajia.personas.common.resp.ParseAddressInfoResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 授信体系取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 16:42
 * @Version 1.0
 **/
@Slf4j
@Service
public class CreditObtainDataV2Process extends AutoNameProcess<LendTransBo> {

    @Resource(name = "commonCreditApplyService")
    private ICreditApplyService creditApplyService;
    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;
    @Autowired
    private ObtainDivisionService obtainDivisionService;

    private static final String PROVINCE_CODE = "provinceCode";
    private static final String CITY_CODE = "cityCode";

    /**
     * 授信体系化取数
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            lendTransBo.setBiz_key(context.getBizKey());
            JSONObject dataJson = creditApplyService.obtainData(lendTransBo);
            if (dataJson == null) {
                return createPausedProcessResult("授信体系化取数失败");
            }
            if (lendTransBo.getDataJson() != null) {
                lendTransBo.getDataJson().putAll(dataJson);
            } else {
                lendTransBo.setDataJson(dataJson);
            }

            if (lendTransBo.getLendProcess() == null) {
                lendTransBo.setLendProcess(new LendProcessParam());
            }
            if (dataJson.containsKey("name")) {
                lendTransBo.getLendProcess().setCustName(dataJson.getString("name"));
            }
            if (dataJson.containsKey("idCard")) {
                lendTransBo.getLendProcess().setIdCard(dataJson.getString("idCard"));
            }

            fundStandardContractObtainDataService.setLprResult(lendTransBo);

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("{}授信体系化取数失败", lendTransBo.getBank(), e);
            return createPausedProcessResult("授信体系化取数失败");
        }
    }

}
