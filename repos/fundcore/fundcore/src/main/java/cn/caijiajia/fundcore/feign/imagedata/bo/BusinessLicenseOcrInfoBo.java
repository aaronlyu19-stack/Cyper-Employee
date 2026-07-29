package cn.caijiajia.fundcore.feign.imagedata.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 营业执照OCR信息
 *
 * @author 黄士民
 * @date 2025/11/3 17:50
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BusinessLicenseOcrInfoBo {

    private String creditCode;
    private String entName;
    private String entType;
    private String address;
    private String frName;
    private String regCap;
    private Date esDate;

    private LicenseOcrBO licenseImageInfoBO;

    @Data
    public static class LicenseOcrBO {
        private String bucketName;
        private String path;
        private String fileName;
        private String tag;
    }
}
