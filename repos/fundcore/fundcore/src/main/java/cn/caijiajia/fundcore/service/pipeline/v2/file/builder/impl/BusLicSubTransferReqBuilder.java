package cn.caijiajia.fundcore.service.pipeline.v2.file.builder.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.fundcore.service.pipeline.v2.file.builder.AbstractFileGwSubTransferReqBuilder;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 营业执照文件获取
 **/
@Slf4j
@Service
@Deprecated
@SupportFileCollect(support = DecisionInputConstant.BUSINESS_LICENCE_TO_UPLOAD)
public class BusLicSubTransferReqBuilder extends AbstractFileGwSubTransferReqBuilder {

    private static final String BQDBANK = "BQDBANK";
    //assertId
    private static final String BQDBANK_BL_ZHX = "BQDBANK_BL_ZHX";

    private static final String BQDBANK_BL_ZHX_FDB = "BQDBANK_BL_ZHX_FDB";

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, JSONObject jsonObject) {
        LendForm lendForm = lendTransBo.getLendForm();
        log.info("upload business licence,bank = {},bizType = {},assertId = {}", lendForm.getBank(), lendForm.getBizType(), lendForm.getAssetId());

        boolean isBqdBankBusinessLoan = BQDBANK_BL_ZHX.equalsIgnoreCase(lendForm.getAssetId()) || BQDBANK_BL_ZHX_FDB.equalsIgnoreCase(lendForm.getAssetId());
        //如果是青岛银行经营贷，则上传营业执照
        if (isBqdBankBusinessLoan) {
            try {
                JSONObject json = (JSONObject) obtainData(FeatureKeyConstant.BUSI_LICENSE_IMAGE, lendForm);
                SubFileTransferReq subFileTransferReq = subFileTransferReq(noAllowNull("bucketName", json),
                        noAllowNull("path", json) + "/" + noAllowNull("fileName", json),
                        resolveValue(jsonObject.getString("bqdbank_business_licence")), "bqdbank_business_licence");
                return Lists.newArrayList(subFileTransferReq);
            } catch (Exception e) {
                log.warn("uid={},用户获取营业执照：{}异常：", lendForm.getUid(), FeatureKeyConstant.BUSI_LICENSE_IMAGE, e);
            }
        }
        return null;
    }

    //魔方取数
    private Object obtainData(String tmplId, LendForm lendForm) {
        Map<String, Object> map = Maps.newHashMap();
        map.put("uid", lendForm.getUid());

        JSONObject dataInfo = (JSONObject) obtainDataAdaptor.obtainData(tmplId, map);
        if (dataInfo != null && dataInfo.containsKey(tmplId)) {
            return dataInfo.getJSONObject(tmplId);
        } else {
            return null;
        }
    }

    public String noAllowNull(String key, JSONObject object) {
        String string = object.getString(key);
        if (StringUtils.isBlank(string)) {
            throw new IllegalStateException(key + "不存在或者值为空");
        }
        return string;
    }
}
