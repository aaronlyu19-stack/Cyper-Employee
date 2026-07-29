package cn.caijiajia.payment.domain.bo.manage.s3file;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-06-18
 */
public class S3FileProperty {
    /**
     * 文件版本
     */
    @Getter
    private volatile int edition;

    private S3FileProperty() {
    }

    public static S3FileProperty create(int edition) {
        S3FileProperty property = new S3FileProperty();
        property.edition = edition;
        return property;
    }
}
