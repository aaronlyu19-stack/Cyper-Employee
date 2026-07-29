package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.PropertyPlaceholderHelper;
import org.springframework.util.SystemPropertyUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

@Slf4j
public abstract class AbstractSubFileTransferReqBuilder implements ISubFileTransferReqBuilder {

    private static final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper(SystemPropertyUtils.PLACEHOLDER_PREFIX,
            SystemPropertyUtils.PLACEHOLDER_SUFFIX);

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;

    private static final ThreadLocal<Properties> LOCAL_PROPERTIES = ThreadLocal.withInitial(() -> new Properties());

    @Override
    public List<SubFileTransferReq> buildSubFileTransferReq(LendTransBo lendTransBo, Map<String, Object> facts) {
        try {
            getProperties(lendTransBo);
            return buildSubFileTransferReqInternal(lendTransBo, facts);
        } finally {
            LOCAL_PROPERTIES.remove();
        }
    }

    /**
     * 解析字符串
     *
     * @param rawString
     * @return
     */
    protected String resolveValue(String rawString) {
        return helper.replacePlaceholders(rawString, LOCAL_PROPERTIES.get());
    }

    protected void setProperty(String key, String value) {
        if (StringUtils.isBlank(value)) {
            return;
        }
        Properties properties = LOCAL_PROPERTIES.get();
        properties.setProperty(key, value);
    }
    /**
     * 补充对应解析值
     *
     * @param lendTransBo
     * @return
     */
    protected Properties getProperties(LendTransBo lendTransBo) {
        Properties properties = LOCAL_PROPERTIES.get();
        properties.clear();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        String creditApplyNo = Optional.ofNullable(lendTransBo).map(LendTransBo::getCreditApplyNo).orElse(null);
        if (creditInfo != null && StringUtils.isBlank(creditApplyNo)) {
            creditApplyNo = (creditInfo.getCreditNo() != null ? creditInfo.getCreditNo() : creditInfo.getRsv1());
        }
        if (!Strings.isNullOrEmpty(creditApplyNo)) {
            properties.setProperty("creditApplyNo", creditApplyNo);
        }
        if (!Strings.isNullOrEmpty(creditApplyNo) && BankEnum.NYCFC.name().equals(lendTransBo.getBank()) && BizSupportEnum.ID_CARD_CHANGE_NOTIFY==lendTransBo.getBizSupport()) {
            properties.setProperty("creditApplyNo", lendTransBo.getLendApplyNo());
        }
        //兼容哈银独立人行逻辑
        if (BankEnum.HRBBCF.name().equals(lendTransBo.getBank())) {
            if (BizSupportEnum.CREDIT_PORTRAIT.equals(lendTransBo.getBizSupport())) {
                properties.setProperty("hrbbcfApplyNo", lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO));
            } else if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
                properties.setProperty("hrbbcfApplyNo", creditApplyNo);
            } else {
                properties.setProperty("hrbbcfApplyNo", lendTransBo.getLendProcess().getApplyNo());
            }
        }

        //添加creditApplyId
        if (creditInfo != null){
            if (!Strings.isNullOrEmpty(creditInfo.getCreditNo())) {
                properties.setProperty("creditApplyId", creditInfo.getCreditNo());
            }
            Optional.ofNullable(creditInfo.getBankAccountNo()).ifPresent(bankAccountNo -> properties.setProperty("creditAccountNo", bankAccountNo));
        }
        Optional<String> lendApplyNo = Optional.ofNullable(lendTransBo).map(LendTransBo::getLendApplyNo);
        if (lendApplyNo.isPresent()) {
            String applyNo = lendApplyNo.get();
            properties.setProperty("lendApplyNo", applyNo);
        }
        Optional<String> stageOrderNo = Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getStageOrderNo);
        if (stageOrderNo.isPresent()) {
            properties.setProperty("stageOrderNo", stageOrderNo.get());
            //新海尔消金特殊
            if (BankEnum.HECFC.name().equals(lendTransBo.getBank()) && stageOrderNo.isPresent()) {
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo.get());
                if (stageOrder != null && StringUtils.isNotBlank(stageOrder.getRespInfo())) {
                        String fundLendApplyNo = Optional.ofNullable(JSONObject.parseObject(stageOrder.getRespInfo()))
                                .map(json -> json.getString("fundLendApplyNo"))
                                .orElse(null);
                        if (fundLendApplyNo != null) {
                            properties.setProperty("fundLendApplyNo", fundLendApplyNo);
                        }}}}
        Optional<String> idNo = Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getIdNo);
        if (idNo.isPresent()) {
            properties.setProperty("idNo", idNo.get());
        }
        Optional<String> creditNo = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getCreditResult).map(CreditApplyResult::getCreditNo);
        if (creditNo.isPresent()) {
            properties.setProperty("creditNo", creditNo.get());
        }else if(!Strings.isNullOrEmpty(properties.getProperty("creditApplyId"))){
            properties.setProperty("creditNo", properties.getProperty("creditApplyId"));
        }
        Optional<String> loanNo = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getLoanNo);
        if (loanNo.isPresent()) {
            properties.setProperty("loanNo", loanNo.get());
        }
        Optional<String> registerNo = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getRegisterNo);
        if (registerNo.isPresent()) {
            properties.setProperty("registerNo", registerNo.get());
        }
//        log.info("getProperties值解析,{},{},{}", lendTransBo.getStageOrderNo(),lendTransBo.getCreditApplyNo(),JSONObject.toJSONString(properties));
        return properties;
    }

    /**
     * 获取每个阶段文件key
     *
     * @param facts
     * @return
     */
    public String getFileConfigKey(Map<String, Object> facts) {
        return MapUtils.getString(facts, BizFlowFactsConstants.ACTION_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE +
                MapUtils.getString(facts, BizFlowFactsConstants.TIME_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE
                + BizFlowFactsConstants.UPLOAD_INFO;
    }

    /**
     * 封装内容
     *
     * @param imageBucket
     * @param fileId
     * @param detFileName
     * @return
     */
    protected SubFileTransferReq subFileTransferReq(String imageBucket, String fileId, String detFileName, String srcFileExt) {
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(fileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }

    /**
     * 处理传输子类
     *
     * @param lendTransBo
     * @param facts
     * @return
     */
    protected abstract List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, Map<String, Object> facts);

}
