package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.filegw.common.req.FileUrlReq;
import cn.caijiajia.filegw.common.resp.FileUrlResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class QihuOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private FilegwFeignClient filegwFeignClient;

    @Autowired
    private PsbcOperatorDataBaseService psbcOperatorDataBaseService;

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Autowired
    private Configs configs;

    @Resource
    private RedisSerivce redisSerivce;

    @Autowired
    private FirstLoanTagService firstLoanTagService;


    @Override
    public void doAfterCheckImageFail(ProcessContext context) {
        psbcOperatorDataBaseService.doAfterCheckImageFail(context);
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        if (lendTransBo != null && lendTransBo.getLendForm() != null && StringUtils.isNotBlank(lendTransBo.getLendForm().getUid()) && StringUtils.isNotBlank(lendTransBo.getLendForm().getBank())) {
            LendForm lendForm = lendTransBo.getLendForm();
            String redisKey = lendForm.getUid() + "_" + lendForm.getBank();
            redisSerivce.delete(new String[]{redisKey});

            this.firstLoanTagService.pasteFirstLoanTag(lendForm.getBank(), lendForm.getUid(), lendForm.getStageOrderNo());

        }
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (StatusEnum.SUCCESS.equals(creditResult.getStatus())) {
            JSONObject respJson = creditResult.getRespJson();
            BigDecimal yearRate = null;
            if (null != respJson) {
                yearRate = respJson.getBigDecimal("yearRate");
            }
            CreditInfo creditInfo = this.creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            this.creditInfoService.updateAccountStatusAndFundInterestRateById(creditInfo.getId(), AccountStatusEnum.NORMAL.getCode(),yearRate);
        }
    }

    /**
     * 影像获取url
     *
     * @param uid
     * @return
     */
    public JSONObject genImageUrls(String uid) {
        ImageInfoResp imageInfo = obtainImageInfoService.getImageInfo(uid);
        JSONObject respJson = new JSONObject();
        respJson.put("idCardFrontUrl", Lists.newArrayList(getPhotoUrl(imageInfo.getBucketName(), imageInfo.getIdCardBo().getIdCardFont())));
        respJson.put("idCardBackUrl", Lists.newArrayList(getPhotoUrl(imageInfo.getBucketName(), imageInfo.getIdCardBo().getIdCardBack())));
        respJson.put("livePhotoUrl", getLivePhotoUrl(imageInfo));
        return respJson;
    }

    public List<String> getLivePhotoUrl(ImageInfoResp imageInfoResp) {
        List<String> livePhotoUrl = Lists.newArrayList();
        for (String livePhoto : imageInfoResp.getLivePhotos()) {
            livePhotoUrl.add(getPhotoUrl(imageInfoResp.getBucketName(), livePhoto));
        }
        return livePhotoUrl;
    }

    public String getPhotoUrl(String bucketName, String fileId) {
        FileUrlReq fileUrlReq = new FileUrlReq();
        fileUrlReq.setBucket(bucketName);
        fileUrlReq.setFileId(fileId);
        Integer expirationTime = (Integer) Optional.ofNullable(configs.getBankProperties().get(BankEnum.QHJT.toString())).map(property -> {
            Map<String, Object> map = property;
            return map.getOrDefault("expirationTime", 1);
        }).orElse(1);
        fileUrlReq.setExpirationTime(DateTime.now().plusHours(expirationTime).toDate());
        fileUrlReq.setInstId(BankEnum.QHJT.toString());
        FileUrlResp fileUrlResp = filegwFeignClient.genFileUrl(fileUrlReq);
        return fileUrlResp.getUrl();
    }

    @Override
    public String getBank() {
        return BankEnum.QHJT.toString();
    }
}
