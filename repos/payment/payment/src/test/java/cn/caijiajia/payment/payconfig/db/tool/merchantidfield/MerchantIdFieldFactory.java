package cn.caijiajia.payment.payconfig.db.tool.merchantidfield;

import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.field.TextField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.TextModule;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
class MerchantIdFieldFactory {

    MerchantIdFieldFactory() {
    }

    TextField buildForText(String value) {
        TextField textField = new TextField();
        textField.setType(PayChannelFieldType.TEXT);
        textField.setValue(value);
        textField.setModule(new TextModule());
        return textField;
    }

    FileField buildForFile(String value) {
        FileModule fileModule = new FileModule();
        fileModule.setEdition(1);
        FileField fileField = new FileField();
        fileField.setType(PayChannelFieldType.FILE);
        fileField.setValue(value);
        fileField.setModule(fileModule);
        return fileField;
    }
}
