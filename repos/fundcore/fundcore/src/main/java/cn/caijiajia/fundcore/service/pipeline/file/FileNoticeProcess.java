package cn.caijiajia.fundcore.service.pipeline.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.collectfile.FileNoticeService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

public class FileNoticeProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FileNoticeService fileNoticeService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.FILE_NOTICE, lendTransBo);
        JSONObject dataJson = lendTransBo.getDataJson();
        Map<String, List<ObtainDateExpressionBo>> obtainDataBySelfConfig = configs.getObtainDataBySelfConfig();
        List <ObtainDateExpressionBo> obtainDateExpressionBos = obtainDataBySelfConfig.get(lendTransBo.getBank() + "/" + ObtainTypeEnum.FILE_NOTICE);
        if(CollectionUtils.isNotEmpty(obtainDateExpressionBos)){
            //如果确实必须的数据则将其设置为授信失败并且处理并且记录失败结果
            for (ObtainDateExpressionBo obtainDateExpressionBo : obtainDateExpressionBos) {
                if(Boolean.TRUE.equals(obtainDateExpressionBo.getExist())){
                    if(!jsonObject.containsKey(obtainDateExpressionBo.getOutputKey())||jsonObject.get(obtainDateExpressionBo.getOutputKey())==null){
                        return doFail(obtainDateExpressionBo,lendTransBo,processContext);
                    }
                }
            }
        }


        try {
            lendTransBo.setDataJson(jsonObject);
            if(StringUtils.isBlank(lendTransBo.getCollectionFilePath())){
                return next();
            }
            jsonObject.put("orderNo", lendTransBo.getLendProcess().getCreditResult().getApplyNo());
            CommonResult notice = fileNoticeService.notice(lendTransBo);
            if (notice.getStatus().equals(StatusEnum.SUCCESS)) {
                return next();
            } else {
                return pause();
            }
        } finally {
            lendTransBo.setDataJson(dataJson);
        }
    }

    private ProcessResult doFail(ObtainDateExpressionBo obtainDateExpressionBo, LendTransBo lendTransBo, ProcessContext<LendTransBo> processContext) {
        lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                .uid(lendTransBo.getLendForm().getUid()).bank(lendTransBo.getLendForm().getBank())
                .applyNo(null).status(StatusEnum.FAIL)
                .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                .retMsg(obtainDateExpressionBo.getOutputKey()+"数据不存在,无法获取设置为放款失败")
                .build());
        processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
        return next();
    }
}
