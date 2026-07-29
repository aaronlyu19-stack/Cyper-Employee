package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcLocalPath;
import static cn.caijiajia.payment.util.FieldHandler.calcText;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class BaoFooPayPropertyProducer implements IPayChannelPropertyProducer<BaoFooPayProperty> {

    /**
     * 历史原因，文件路径用处不大，需要从Proplus中获取，故需要提供文件名
     */
    @Override
    public BaoFooPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        BaoFooPayProperty property = new BaoFooPayProperty();
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        property.setTerminalId(calcText(map.get("terminalId")));
        property.setPriKeyStorePath(calcLocalPath(map.get("priKeyStoreName")));
        property.setPubKeyStorePath(calcLocalPath(map.get("pubKeyStoreName")));
        property.setKeyStorePassWord(calcText(map.get("keyStorePassWord")));
        return property;
    }
}
