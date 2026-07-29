package cn.caijiajia.fundcore.service.cutline;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.creditfront.common.enums.ThirdGwEnum;
import cn.caijiajia.creditfront.common.req.FrontReq;
import cn.caijiajia.creditfront.common.resp.FrontResp;
import cn.caijiajia.creditfront.feign.CreditFrontFeignClient;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.CutLineTransFormReq;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.CutLineTransResp;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineResponseCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 断直连交易流程
 * <p>
 * <p>
 * Created by huangshimin on 2023-05-18.
 */
@Slf4j
@Service
public class CutLineTransService {

    @Autowired
    private CreditFrontFeignClient creditFrontFeignClient;


    /**
     * 断直连授信申请
     *
     * @param lendForm
     * @param dataJson
     * @param transCodeEnum
     * @param transSerialNo
     * @return
     */
    public CreditApplyResult cutLineCreditApply(LendForm lendForm, JSONObject dataJson, BizSupportEnum transCodeEnum, String transSerialNo) {
        CreditApplyResult creditApplyResult = new CreditApplyResult();

        try {
            FrontReq frontReq = buildCreditFrontReq(lendForm.getUid(), transSerialNo,
                    buildCutLineTransParam(lendForm, dataJson, transCodeEnum, transSerialNo));

            // 风险资信前置系统放款审核
            FrontResp frontResp = creditFrontFeignClient.fundCredit(frontReq);

            if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode()) && frontResp.getOuts() != null) {
                CutLineTransResp cutLineTransResp = JSON.parseObject(JSON.toJSONString(frontResp.getOuts()), CutLineTransResp.class);

                creditApplyResult.setStatus(StatusEnum.valueOf(cutLineTransResp.getStatus()));
                creditApplyResult.setReason(cutLineTransResp.getMessage());
                creditApplyResult.setApplyNo(cutLineTransResp.getTransSerialNo());
                creditApplyResult.setCreditDate(cutLineTransResp.getTransDate());
                creditApplyResult.setRetCode(cutLineTransResp.getRespCode());

            }
        } catch (Exception e) {
            log.warn("{}调用朴道授信交易申请异常，交易流水号:{}", lendForm.getBank(), transSerialNo);
        }

        return creditApplyResult;
    }


    /**
     * 断直连放款申请
     *
     * @param lendForm
     * @param dataJson
     * @param transCodeEnum
     * @param transSerialNo
     * @return
     */
    public QuotaHandleResult cutLineLendApply(LendForm lendForm, JSONObject dataJson, BizSupportEnum transCodeEnum, String transSerialNo) {
        QuotaHandleResult quotaHandleResult = new QuotaHandleResult();

        try {

            FrontReq frontReq = buildCreditFrontReq(lendForm.getUid(), transSerialNo,
                    buildCutLineTransParam(lendForm, dataJson, transCodeEnum, transSerialNo));

            // 风险资信前置系统放款审核
            FrontResp frontResp = creditFrontFeignClient.fundCredit(frontReq);

            if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode()) && frontResp.getOuts() != null) {
                CutLineTransResp cutLineTransResp = JSON.parseObject(JSON.toJSONString(frontResp.getOuts()), CutLineTransResp.class);

                quotaHandleResult.setStatus(StatusEnum.valueOf(cutLineTransResp.getStatus()));
                quotaHandleResult.setRetMsg(cutLineTransResp.getMessage());
                quotaHandleResult.setApplyNo(cutLineTransResp.getTransSerialNo());
                quotaHandleResult.setRetCode(cutLineTransResp.getRespCode());

            }
        } catch (Exception e) {
            log.warn("{}调用朴道借款交易申请异常，交易流水号:{}", lendForm.getBank(), transSerialNo);
        }

        return quotaHandleResult;
    }

    /**
     * 断直连交易信息提交接口
     *
     * @param lendForm
     * @param dataJson
     * @param transCodeEnum
     * @param transSerialNo
     * @return
     */
    public CutLineTransResp cutLineSubmitInfo(LendForm lendForm, JSONObject dataJson, BizSupportEnum transCodeEnum, String transSerialNo) {
        CutLineTransResp cutLineTransResp = null;

        try {
            FrontReq frontReq = buildCreditFrontReq(lendForm.getUid(), transSerialNo,
                    buildCutLineTransParam(lendForm, dataJson, transCodeEnum, transSerialNo));

            // 风险资信前置系统放款审核
            FrontResp frontResp = creditFrontFeignClient.fundCredit(frontReq);

            if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode()) && frontResp.getOuts() != null) {
                cutLineTransResp = JSON.parseObject(JSON.toJSONString(frontResp.getOuts()), CutLineTransResp.class);


            }
        } catch (Exception e) {
            log.warn("{}调用朴道授信交易申请异常，交易流水号:{}", lendForm.getBank(), transSerialNo);
        }

        return cutLineTransResp;
    }

    /**
     * 断直连调额接口
     *
     * @param lendForm
     * @param dataJson
     * @param transCodeEnum
     * @param transSerialNo
     * @return
     */
    public CreditCommonResult cutLineCreditLimit(LendForm lendForm, JSONObject dataJson, BizSupportEnum transCodeEnum, String transSerialNo) {
        CreditCommonResult creditCommonResult = new CreditCommonResult();

        try {
            FrontReq frontReq = buildCreditFrontReq(lendForm.getUid(), transSerialNo,
                    buildCutLineTransParam(lendForm, dataJson, transCodeEnum, transSerialNo));

            // 风险资信前置系统放款审核
            FrontResp frontResp = creditFrontFeignClient.fundCredit(frontReq);

            if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode()) && frontResp.getOuts() != null) {
                CutLineTransResp cutLineTransResp = JSON.parseObject(JSON.toJSONString(frontResp.getOuts()), CutLineTransResp.class);

                creditCommonResult.setStatus(StatusEnum.valueOf(cutLineTransResp.getStatus()));
                creditCommonResult.setRetMsg(cutLineTransResp.getMessage());
                creditCommonResult.setRetCode(cutLineTransResp.getRespCode());
            }
        } catch (Exception e) {
            log.warn("{}调用朴道提额交易申请异常，交易流水号:{}", lendForm.getBank(), transSerialNo);
        }

        return creditCommonResult;
    }


    private CutLineTransFormReq buildCutLineTransParam(LendForm lendForm, JSONObject dataJson, BizSupportEnum transCodeEnum, String transSerialNo) {
        return CutLineTransFormReq.builder()
                .fund(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .uid(lendForm.getUid())
                .stageOrderNo(lendForm.getStageOrderNo())
                .bizSerial(lendForm.getBizSerial())
                .transType(transCodeEnum.name())
                .transSerialNo(transSerialNo)
                .totalStage(lendForm.getTotalStage())
                .amount(lendForm.getAmount())
                .extField(lendForm.getExtField())
                .obtainData(dataJson)
                .build();
    }


    /**
     * 构建征信前置贷中二审req
     *
     * @param uid         用户id
     * @param bizSerialNo 业务流水号
     * @param object      需要透传的对象
     * @return 构建征信前置贷中二审req
     */
    private FrontReq buildCreditFrontReq(String uid, String bizSerialNo, Object object) {
        FrontReq frontReq = new FrontReq();
        // 业务序列号 订单号
        frontReq.setBizSerialNo(bizSerialNo);
        // 请求序列号
        frontReq.setReqSerialNo(UUID.randomUUID().toString());
        frontReq.setUid(uid);
        // 业务类型 由征信前置提供
        frontReq.setBusinessCode(CutLineConstant.CF_FC004);
        frontReq.setThirdGwCode(ThirdGwEnum.PD);
        // 透传的参数
        frontReq.setFacts(JSONObject.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
        }));
        return frontReq;
    }
}
