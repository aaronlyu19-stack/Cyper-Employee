package cn.caijiajia.payment.payconfig.db.tool.paychannelfield;

import cn.caijiajia.payment.payconfig.db.bo.S3PathInit;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.field.TextField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.TextModule;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;

import java.nio.file.Paths;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
public class PayChannelFieldFactory {

    private S3PathInit s3PathInit;

    private PayChannelFieldFactory() {
    }

    static PayChannelFieldFactory create(S3PathInit s3PathInit) {
        PayChannelFieldFactory payChannelFieldFactory = new PayChannelFieldFactory();
        payChannelFieldFactory.s3PathInit = s3PathInit;

        return payChannelFieldFactory;
    }

    TextField buildForText(String name, String hint) {
        TextField textField = new TextField();
        textField.setModule(new TextModule());
        textField.setName(name);
        textField.setHint(hint);
        textField.setType(PayChannelFieldType.TEXT);
        return textField;
    }

    FileField buildForFile(String name, String hint) {
        FileModule fileModule = new FileModule();
        fileModule.setRemoteType(FileModule.PathType.S3);
        fileModule.setRemoteBucket(s3PathInit.getS3bucket());
        fileModule.setRemotePath(Paths.get(s3PathInit.getRemotePath()).toString());
        fileModule.setLocalPath(Paths.get(s3PathInit.getAbsolutePath(), s3PathInit.getLocalPath()).toString());
        fileModule.setDownload(true);

        FileField textField = new FileField();
        textField.setModule(fileModule);
        textField.setName(name);
        textField.setHint(hint);
        textField.setType(PayChannelFieldType.FILE);
        return textField;
    }

    FileField buildForFileNoDownload(String name, String hint) {
        FileField fileField = buildForFile(name, hint);
        fileField.getModule().setDownload(false);
        return fileField;
    }
}
