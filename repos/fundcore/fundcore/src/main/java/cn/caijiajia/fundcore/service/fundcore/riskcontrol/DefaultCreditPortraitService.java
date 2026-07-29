package cn.caijiajia.fundcore.service.fundcore.riskcontrol;

import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.HBAuditStatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.raisecredit.feignclient.RaisecreditFeignclient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class DefaultCreditPortraitService implements ICreditPortraitService {
    @Autowired
    private CreditPortraitService creditPortraitService;

    @Autowired
    private DefaultCreditPortraitStrategy defaultCreditPortraitStrategy;

    @Autowired
    private List<ICreditPortraitStrategy> creditPortraitStrategyList;

    @Autowired
    private Configs configs;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private BizFlowFactory bizFlowFactory;


    @Autowired
    private RaisecreditFeignclient raisecreditFeignclient;

    @Override
    public Object creditPortrait(ApplyCreditPortraitForm params) {
        DbKeyThreadlocalStore.setBankThreadLocal(params.getBank());
        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitWithBlobsByUid(params.getUid());
        //判断是否是存在，不存在就走人行接口
        CreditPortraitStatusEnum creditPortraitStatusEnum = Optional.ofNullable(creditPortrait).map(portrait -> CreditPortraitStatusEnum.valueOf(portrait.getStatus()))
                .orElse(CreditPortraitStatusEnum.UNCREATED);
        Integer number = configs.getSingleCreditEffectiveDay().get(params.getBank());
        if (number != null && (creditPortraitStatusEnum.equals(CreditPortraitStatusEnum.SUCCESS)
                || creditPortraitStatusEnum.equals(CreditPortraitStatusEnum.FAIL))) {
            boolean flag = DateUtils.compareDate(new Date(), DateUtils.addDay(creditPortrait.getUpdatedAt(), number)) >= 0;
            if (flag) {
                creditPortraitStatusEnum = CreditPortraitStatusEnum.UNCREATED;
            }
        }
        ICreditPortraitStrategy service = ServiceSupportUtils.getAnalysisService(creditPortraitStrategyList, BankEnum.valueOf(params.getBank()), defaultCreditPortraitStrategy);
        switch (creditPortraitStatusEnum) {
            case SUCCESS:
                return service.successCreditPortraitStrategy(params, creditPortrait);
            case UNCREATED:
                return service.unexistCreditPortraitStrategy(params, creditPortrait);
            case FAIL:
                return service.failCreditPortraitStrategy(params, creditPortrait);
            default:
                return service.defaultCreditPortraitStrategy(params, creditPortrait);
        }
    }

    /**
     * 联合风控查询
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public UserRegisterResult userCreditPortraitQuery(LendTransBo lendTransBo) {

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.IMAGE, lendTransBo.getImagesFile());
        dataJson.put(GwParamKeyConstant.TOKEN, lendTransBo.getAccessToken());
        dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getDataJson().getString("applyNo"));

        return fundGatewayAdaptor.sendMsg(lendTransBo.getLendForm().getBank(), TransCodeEnum.UNITE_RISK_CONTROL,
                JSONObject.toJSONString(dataJson), UserRegisterResult.class);
    }

    @Override
    public void syncHBAuditStatus(String uid, String bank) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);

        // todo-gzz: 1.查用户风控审核结果 -- 待风控提供feignclient包
        AuditStatusResp auditStatusResp = raisecreditFeignclient.selectAuditStatus(uid);
        if (auditStatusResp == null) {
            log.warn("auditStatusResp = null, bank = {}, uid = {}", bank, uid);
            throw new CjjClientException(ErrorResponse.UNITE_RISK_AUDIT_RESULT_NO_FOUND_CODE, ErrorResponse.UNITE_RISK_AUDIT_RESULT_NO_FOUND_MSG);
        }

        String hbAuditStatus = auditStatusResp.getHeavyAuditStatus();
        // todo-gzz: 2.若审核结果为终态，更新表中hb_audit_status, handled_times+1
        CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
        CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
        creditPortraitWithBLOBs.setHandledTimes(creditPortrait.getHandledTimes() + 1);
        if (HBAuditStatusEnum.ACCEPTED.name().equals(hbAuditStatus)
                || HBAuditStatusEnum.DENIED.name().equals(hbAuditStatus)) {

            creditPortraitWithBLOBs.setHbAuditStatus(hbAuditStatus);
        }
        creditPortraitService.updateSelectPortrait(uid, creditPortraitWithBLOBs);

        // todo-gzz: 3.更新成功后创建业务流
        if (HBAuditStatusEnum.ACCEPTED.name().equals(hbAuditStatus)) {
            // 审核成功后走授信流程
            LendTransBo lendTransBo = buildLendTransBo(uid, bank);
            creditPortraitService.creditPortrait(lendTransBo);
            createCreditProtraitBizFlow(lendTransBo);
        }

    }

    protected void createCreditProtraitBizFlow(LendTransBo lendTransBo) {
        Map<String, String> hbAuditPassCreditBsKey = configs.getHbAuditPassCreditBsKey();
        String bsKey = hbAuditPassCreditBsKey.get(lendTransBo.getBank());
        bizFlowFactory.createBizFlow(bsKey, lendTransBo.getLendForm().getBizSerial(), Maps.newHashMap(), lendTransBo);
    }

    protected LendTransBo buildLendTransBo(String uid, String bank) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(uid);
        lendForm.setBank(BankEnum.valueOf(bank).toString());
        String bizSerial = UUID.randomUUID().toString();
        lendForm.setBizSerial(bizSerial);
        JSONObject dataJson = new JSONObject();
        return LendTransBo.builder().lendForm(lendForm).bank(bank).lendProcess(new LendProcessParam()).bizSupport(BizSupportEnum.CREDIT).dataJson(dataJson).build();
    }

}
