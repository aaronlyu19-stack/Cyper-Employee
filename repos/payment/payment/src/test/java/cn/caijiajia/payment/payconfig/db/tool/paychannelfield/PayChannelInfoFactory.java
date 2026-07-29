package cn.caijiajia.payment.payconfig.db.tool.paychannelfield;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.PayInnerCode;
import cn.caijiajia.payment.payconfig.db.bo.S3PathInit;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
public class PayChannelInfoFactory {

    private PayChannelFieldFactory payChannelFieldFactory;
    private PayChannelInfo payChannelInfo;

    private PayChannelInfoFactory() {
    }

    public static PayChannelInfoFactory create(PayChannelEnum payChannel, S3PathInit s3PathInit) {
        PayChannelInfoFactory factory = new PayChannelInfoFactory();
        factory.payChannelInfo = createPayChannelInfo(payChannel);
        factory.payChannelFieldFactory = PayChannelFieldFactory.create(s3PathInit);
        return factory;
    }

    private static PayChannelInfo createPayChannelInfo(PayChannelEnum payChannel) {
        PayChannelInfo payChannelInfo = new PayChannelInfo();
        payChannelInfo.setCreatedBy(PayInnerCode.PAYMENT);
        payChannelInfo.setUpdatedBy(PayInnerCode.PAYMENT);
        payChannelInfo.setPayChannel(payChannel);
        payChannelInfo.setPayChannelName(payChannel.getCaption());
        payChannelInfo.setCommonArgs(Maps.newHashMap());
        payChannelInfo.setCustomizedArgs(Maps.newHashMap());
        return payChannelInfo;
    }

    public PayChannelInfo build() {
        return payChannelInfo;
    }

    public PayChannelInfoFactory addCommonFile(String field, String name, String hint, String value) {
        FileField fileField = payChannelFieldFactory.buildForFile(name, hint);
        fileField.getModule().setEdition(0);
        fileField.setValue(value);
        common().put(field, fileField);
        return this;
    }

    public PayChannelInfoFactory addCustomizedFile(String field, String name, String hint) {
        customized().put(field, payChannelFieldFactory.buildForFile(name, hint));
        return this;
    }

    public PayChannelInfoFactory addCustomizedFileNoDownload(String field, String name, String hint) {
        customized().put(field, payChannelFieldFactory.buildForFileNoDownload(name, hint));
        return this;
    }

    public PayChannelInfoFactory addCustomizedText(String field, String name, String hint) {
        customized().put(field, payChannelFieldFactory.buildForText(name, hint));
        return this;
    }

    private Map<String, PayChannelField> common() {
        return payChannelInfo.getCommonArgs();
    }

    private Map<String, PayChannelField> customized() {
        return payChannelInfo.getCustomizedArgs();
    }

}
