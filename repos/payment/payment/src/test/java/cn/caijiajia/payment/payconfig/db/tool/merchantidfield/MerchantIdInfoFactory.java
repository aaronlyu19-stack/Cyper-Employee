package cn.caijiajia.payment.payconfig.db.tool.merchantidfield;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.PayInnerCode;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
public class MerchantIdInfoFactory {

    private MerchantIdFieldFactory merchantIdFieldFactory = new MerchantIdFieldFactory();
    private MerchantIdInfo merchantIdInfo;

    private MerchantIdInfoFactory() {
    }

    public static MerchantIdInfoFactory create(PayChannelEnum payChannel, String merchantId) {
        MerchantIdInfoFactory factory = new MerchantIdInfoFactory();
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        merchantIdInfo.setPayChannel(payChannel);
        merchantIdInfo.setMerchantId(merchantId);
        merchantIdInfo.setMerchantName(payChannel.getCaption() + "商户号" + StringUtils.right(merchantId, 4));
        merchantIdInfo.setMerchantDesc(payChannel.getCaption() + "详细描述：\n商户号「" + merchantId + "」");
        merchantIdInfo.setFieldMap(Maps.newHashMap());
        merchantIdInfo.setCreatedBy(PayInnerCode.PAYMENT);
        merchantIdInfo.setUpdatedBy(PayInnerCode.PAYMENT);
        factory.merchantIdInfo = merchantIdInfo;
        return factory;
    }

    public MerchantIdInfoFactory addText(String field, String value) {
        field().put(field, merchantIdFieldFactory.buildForText(value));
        return this;
    }

    public MerchantIdInfoFactory addFile(String field, String value) {
        field().put(field, merchantIdFieldFactory.buildForFile(value));
        return this;
    }

    public MerchantIdInfo build() {
        return merchantIdInfo;
    }

    private Map<String, PayChannelField> field() {
        return merchantIdInfo.getFieldMap();
    }

}
